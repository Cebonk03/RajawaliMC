/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.GlobalPluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;

final class GlobalPluginClassLoaderGroup$$Lambda
implements ClassLoaderAccess {
    private static transient /* synthetic */ String yoBbQHSfFg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GlobalPluginClassLoaderGroup$$Lambda() {
    }

    @Override
    public boolean canAccess(ConfiguredPluginClassLoader configuredPluginClassLoader) {
        return GlobalPluginClassLoaderGroup.lambda$getAccess$0(configuredPluginClassLoader);
    }
}

