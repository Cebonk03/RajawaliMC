package io.papermc.paper.logging;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.jetbrains.annotations.NotNull;

@Plugin(name = "ExtraClassInfoRewritePolicy", category = "Core", elementType = "rewritePolicy", printObject = true)
public final class ExtraClassInfoRewritePolicy implements RewritePolicy {
   @Override
   public LogEvent rewrite(LogEvent source) {
      return source.getThrown() != null ? new ExtraClassInfoLogEvent(source) : source;
   }

   @PluginFactory
   @NotNull
   public static ExtraClassInfoRewritePolicy createPolicy() {
      return new ExtraClassInfoRewritePolicy();
   }
}
