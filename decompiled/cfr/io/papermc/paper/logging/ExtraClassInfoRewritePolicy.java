/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.logging;

import io.papermc.paper.logging.ExtraClassInfoLogEvent;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.jetbrains.annotations.NotNull;

@Plugin(name="ExtraClassInfoRewritePolicy", category="Core", elementType="rewritePolicy", printObject=true)
public final class ExtraClassInfoRewritePolicy
implements RewritePolicy {
    private static transient /* synthetic */ String chKZvkNPDp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public LogEvent rewrite(LogEvent source) {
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

