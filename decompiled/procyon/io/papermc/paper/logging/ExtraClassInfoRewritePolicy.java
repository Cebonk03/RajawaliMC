// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.logging;

import org.jetbrains.annotations.NotNull;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;

@Plugin(name = "ExtraClassInfoRewritePolicy", category = "Core", elementType = "rewritePolicy", printObject = true)
public final class ExtraClassInfoRewritePolicy implements RewritePolicy
{
    @Override
    public LogEvent rewrite(final LogEvent source) {
        if (source.getThrown() != null) {
            return new ExtraClassInfoLogEvent(source);
        }
        return source;
    }
    
    @PluginFactory
    @NotNull
    public static ExtraClassInfoRewritePolicy createPolicy() {
        return new ExtraClassInfoRewritePolicy();
    }
}
