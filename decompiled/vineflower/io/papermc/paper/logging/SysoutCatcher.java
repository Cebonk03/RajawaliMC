package io.papermc.paper.logging;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.StackWalker.Option;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SysoutCatcher {
   private static final boolean SUPPRESS_NAGS = Boolean.getBoolean("io.papermc.paper.suppress.sout.nags");
   private static final long NAG_TIMEOUT = TimeUnit.MILLISECONDS.toNanos(Long.getLong("io.papermc.paper.sout.nags.timeout", TimeUnit.MINUTES.toMillis(5L)));
   private static final long NAG_INTERVAL = Long.getLong("io.papermc.paper.sout.nags.interval", 200L);
   private final ConcurrentMap<String, SysoutCatcher.PluginNag> nagRecords = new ConcurrentHashMap<>(64);

   public SysoutCatcher() {
      System.setOut(new SysoutCatcher.WrappedOutStream(System.out, Level.INFO, "[STDOUT] "));
      System.setErr(new SysoutCatcher.WrappedOutStream(System.err, Level.SEVERE, "[STDERR] "));
   }

   private static class PluginNag {
      private long lastNagTimestamp = Long.MIN_VALUE;
      private long messagesSinceNag = Long.MIN_VALUE;
   }

   private final class WrappedOutStream extends PrintStream {
      private static final StackWalker STACK_WALKER = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);
      private final Level level;
      private final String prefix;

      public WrappedOutStream(@NotNull final OutputStream out, final Level level, final String prefix) {
         super(out);
         this.level = level;
         this.prefix = prefix;
      }

      @Override
      public void println(@Nullable String line) {
         Class<?> clazz = STACK_WALKER.getCallerClass();

         try {
            JavaPlugin plugin = JavaPlugin.getProvidingPlugin(clazz);
            plugin.getLogger().log(this.level, this.prefix + line);
            if (SysoutCatcher.SUPPRESS_NAGS) {
               return;
            }

            if (SysoutCatcher.NAG_INTERVAL > 0L || SysoutCatcher.NAG_TIMEOUT > 0L) {
               SysoutCatcher.PluginNag nagRecord = SysoutCatcher.this.nagRecords.computeIfAbsent(plugin.getName(), k -> new SysoutCatcher.PluginNag());
               boolean hasTimePassed = SysoutCatcher.NAG_TIMEOUT > 0L
                  && (nagRecord.lastNagTimestamp == Long.MIN_VALUE || nagRecord.lastNagTimestamp + SysoutCatcher.NAG_TIMEOUT <= System.nanoTime());
               boolean hasMessagesPassed = SysoutCatcher.NAG_INTERVAL > 0L
                  && (nagRecord.messagesSinceNag == Long.MIN_VALUE || ++nagRecord.messagesSinceNag >= SysoutCatcher.NAG_INTERVAL);
               if (!hasMessagesPassed && !hasTimePassed) {
                  return;
               }

               nagRecord.lastNagTimestamp = System.nanoTime();
               nagRecord.messagesSinceNag = 0L;
            }

            Bukkit.getLogger()
               .warning(
                  String.format(
                     "Nag author(s): '%s' of '%s' about their usage of System.out/err.print. Please use your plugin's logger instead (JavaPlugin#getLogger).",
                     plugin.getPluginMeta().getAuthors(),
                     plugin.getPluginMeta().getDisplayName()
                  )
               );
         } catch (IllegalArgumentException | IllegalStateException e) {
            Bukkit.getLogger().log(this.level, String.format("%s[%s] %s", this.prefix, clazz.getName(), line));
         }
      }
   }
}
