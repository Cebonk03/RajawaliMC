/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.GlobalPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.SimpleListPluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.function.Predicate;
import org.bukkit.plugin.java.PluginClassLoader;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class SpigotPluginClassLoaderGroup
extends SimpleListPluginClassLoaderGroup {
    private final Predicate<ConfiguredPluginClassLoader> libraryClassloaderPredicate;
    private final PluginClassLoader pluginClassLoader;
    private static transient /* synthetic */ String pMxsLBRcqH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SpigotPluginClassLoaderGroup(GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup, Predicate<ConfiguredPluginClassLoader> libraryClassloaderPredicate, PluginClassLoader pluginClassLoader) {
        super(globalPluginClassLoaderGroup.getClassLoaders());
        this.libraryClassloaderPredicate = libraryClassloaderPredicate;
        this.pluginClassLoader = pluginClassLoader;
    }

    @Override
    public void add(ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }

    @Override
    public void remove(ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }

    @Override
    public ClassLoaderAccess getAccess() {
        return v -> false;
    }

    @Override
    protected Class<?> lookupClass(String name, boolean resolve, ConfiguredPluginClassLoader current) throws ClassNotFoundException {
        return current.loadClass(name, resolve, false, this.libraryClassloaderPredicate.test(current));
    }

    public PluginClassLoader getPluginClassLoader() {
        return this.pluginClassLoader;
    }

    @Override
    public String toString() {
        return "SpigotPluginClassLoaderGroup{libraryClassloaderPredicate=" + String.valueOf(this.libraryClassloaderPredicate) + ", classloaders=" + String.valueOf(this.classloaders) + "}";
    }
}

