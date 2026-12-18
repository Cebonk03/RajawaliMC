/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import io.papermc.paper.pluginremap.PluginRemapper;
import java.nio.file.Path;
import java.util.function.Function;

final class PluginRemapper$$Lambda
implements Function {
    private final PluginRemapper arg$1;
    private final boolean arg$2;
    private final Path arg$3;
    private final Path arg$4;
    private static transient /* synthetic */ String BuxepmJMCD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PluginRemapper$$Lambda(PluginRemapper pluginRemapper, boolean bl, Path path, Path path2) {
        this.arg$1 = pluginRemapper;
        this.arg$2 = bl;
        this.arg$3 = path;
        this.arg$4 = path2;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$remap$7(this.arg$2, this.arg$3, this.arg$4, (Path)object);
    }
}

