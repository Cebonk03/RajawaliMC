/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.type.spigot;

import io.papermc.paper.plugin.entrypoint.classloader.BytecodeModifyingURLClassLoader;
import java.net.URL;
import java.util.function.BiFunction;

final class SpigotPluginProviderFactory$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String LAXjCuEevf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpigotPluginProviderFactory$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new BytecodeModifyingURLClassLoader((URL[])object, (ClassLoader)object2);
    }
}

