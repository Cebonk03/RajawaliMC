/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.PaperPluginClassLoaderStorage;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.function.Predicate;
import org.bukkit.plugin.java.PluginClassLoader;

final class PaperPluginClassLoaderStorage$$Lambda
implements Predicate {
    private final PluginClassLoader arg$1;
    private static transient /* synthetic */ String tXFLWBWvMa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperPluginClassLoaderStorage$$Lambda(PluginClassLoader pluginClassLoader) {
        this.arg$1 = pluginClassLoader;
    }

    public boolean test(Object object) {
        return PaperPluginClassLoaderStorage.lambda$registerSpigotGroup$0(this.arg$1, (ConfiguredPluginClassLoader)object);
    }
}

