// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.logging;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.TimeUnit;
import java.io.PrintStream;
import java.io.OutputStream;
import java.util.logging.Level;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class SysoutCatcher
{
    private static final boolean SUPPRESS_NAGS;
    private static final long NAG_TIMEOUT;
    private static final long NAG_INTERVAL;
    private final ConcurrentMap<String, PluginNag> nagRecords;
    
    public SysoutCatcher() {
        this.nagRecords = new ConcurrentHashMap<String, PluginNag>(64);
        System.setOut(new WrappedOutStream(System.out, Level.INFO, "[STDOUT] "));
        System.setErr(new WrappedOutStream(System.err, Level.SEVERE, "[STDERR] "));
    }
    
    static {
        SUPPRESS_NAGS = Boolean.getBoolean("io.papermc.paper.suppress.sout.nags");
        NAG_TIMEOUT = TimeUnit.MILLISECONDS.toNanos(Long.getLong("io.papermc.paper.sout.nags.timeout", TimeUnit.MINUTES.toMillis(5L)));
        NAG_INTERVAL = Long.getLong("io.papermc.paper.sout.nags.interval", 200L);
    }
    
    private final class WrappedOutStream extends PrintStream
    {
        private static final StackWalker STACK_WALKER;
        private final Level level;
        private final String prefix;
        
        public WrappedOutStream(final OutputStream out, final Level level, final String prefix) {
            super(out);
            this.level = level;
            this.prefix = prefix;
        }
        
        @Override
        public void println(@Nullable final String line) {
            final Class<?> clazz = WrappedOutStream.STACK_WALKER.getCallerClass();
            try {
                final JavaPlugin plugin = JavaPlugin.getProvidingPlugin(clazz);
                plugin.getLogger().log(this.level, this.prefix + line);
                if (SysoutCatcher.SUPPRESS_NAGS) {
                    return;
                }
                if (SysoutCatcher.NAG_INTERVAL > 0L || SysoutCatcher.NAG_TIMEOUT > 0L) {
                    final PluginNag nagRecord = SysoutCatcher.this.nagRecords.computeIfAbsent(plugin.getName(), k -> new PluginNag());
                    final boolean hasTimePassed = SysoutCatcher.NAG_TIMEOUT > 0L && (nagRecord.lastNagTimestamp == Long.MIN_VALUE || nagRecord.lastNagTimestamp + SysoutCatcher.NAG_TIMEOUT <= System.nanoTime());
                    boolean b = false;
                    Label_0169: {
                        Label_0168: {
                            if (SysoutCatcher.NAG_INTERVAL > 0L) {
                                if (nagRecord.messagesSinceNag != Long.MIN_VALUE) {
                                    final PluginNag pluginNag = nagRecord;
                                    final long messagesSinceNag = pluginNag.messagesSinceNag + 1L;
                                    pluginNag.messagesSinceNag = messagesSinceNag;
                                    if (messagesSinceNag < SysoutCatcher.NAG_INTERVAL) {
                                        break Label_0168;
                                    }
                                }
                                b = true;
                                break Label_0169;
                            }
                        }
                        b = false;
                    }
                    final boolean hasMessagesPassed = b;
                    if (!hasMessagesPassed && !hasTimePassed) {
                        return;
                    }
                    nagRecord.lastNagTimestamp = System.nanoTime();
                    nagRecord.messagesSinceNag = 0L;
                }
                Bukkit.getLogger().warning(String.format("Nag author(s): '%s' of '%s' about their usage of System.out/err.print. Please use your plugin's logger instead (JavaPlugin#getLogger).", plugin.getPluginMeta().getAuthors(), plugin.getPluginMeta().getDisplayName()));
            }
            catch (final IllegalArgumentException | IllegalStateException e) {
                Bukkit.getLogger().log(this.level, String.format("%s[%s] %s", this.prefix, clazz.getName(), line));
            }
        }
        
        static {
            STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        }
    }
    
    private static class PluginNag
    {
        private long lastNagTimestamp;
        private long messagesSinceNag;
        
        private PluginNag() {
            this.lastNagTimestamp = Long.MIN_VALUE;
            this.messagesSinceNag = Long.MIN_VALUE;
        }
    }
}
