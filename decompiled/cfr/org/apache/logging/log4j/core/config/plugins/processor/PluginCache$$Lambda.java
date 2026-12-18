/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.config.plugins.processor;

import java.util.function.Function;
import org.apache.logging.log4j.core.config.plugins.processor.PluginCache;

final class PluginCache$$Lambda
implements Function {
    private final String arg$1;
    private final String arg$2;
    private final boolean arg$3;
    private final boolean arg$4;
    private final String arg$5;
    private static transient /* synthetic */ String wIEXWAZdHm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginCache$$Lambda(String string, String string2, boolean bl, boolean bl2, String string3) {
        this.arg$1 = string;
        this.arg$2 = string2;
        this.arg$3 = bl;
        this.arg$4 = bl2;
        this.arg$5 = string3;
    }

    public Object apply(Object object) {
        return PluginCache.lambda$loadCacheFiles$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, (String)object);
    }
}

