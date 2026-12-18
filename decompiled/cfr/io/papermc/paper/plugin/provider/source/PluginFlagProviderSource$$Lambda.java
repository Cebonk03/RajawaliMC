/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.source;

import io.papermc.paper.plugin.provider.source.PluginFlagProviderSource;
import java.nio.file.Path;
import java.util.function.Function;

final class PluginFlagProviderSource$$Lambda
implements Function {
    private final String arg$1;
    private static transient /* synthetic */ String hmNWyOysif = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginFlagProviderSource$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object apply(Object object) {
        return PluginFlagProviderSource.lambda$static$0(this.arg$1, (Path)object);
    }
}

