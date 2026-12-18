/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.SimpleListPluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class StaticPluginClassLoaderGroup
extends SimpleListPluginClassLoaderGroup {
    private final ClassLoaderAccess access;
    private final ConfiguredPluginClassLoader mainClassloaderHolder;
    private static transient /* synthetic */ String INJsnAYPCX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StaticPluginClassLoaderGroup(List<ConfiguredPluginClassLoader> classloaders, ClassLoaderAccess access, ConfiguredPluginClassLoader mainClassloaderHolder) {
        super(classloaders);
        this.access = access;
        this.mainClassloaderHolder = mainClassloaderHolder;
    }

    @Override
    public ClassLoaderAccess getAccess() {
        return this.access;
    }

    @ApiStatus.Internal
    public ConfiguredPluginClassLoader getPluginClassloader() {
        return this.mainClassloaderHolder;
    }

    @Override
    public String toString() {
        return "StaticPluginClassLoaderGroup{access=" + String.valueOf(this.access) + ", classloaders=" + String.valueOf(this.classloaders) + "}";
    }
}

