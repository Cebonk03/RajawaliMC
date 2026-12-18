package net.minecrell.terminalconsole;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.lookup.AbstractLookup;
import org.checkerframework.checker.nullness.qual.Nullable;

@Plugin(name = "tca", category = "Lookup")
public final class TCALookup extends AbstractLookup {
   public static final String KEY_DISABLE_ANSI = "disableAnsi";

   @Override
   public @Nullable String lookup(LogEvent event, String key) {
      return "disableAnsi".equals(key) ? String.valueOf(!TerminalConsoleAppender.isAnsiSupported()) : null;
   }
}
