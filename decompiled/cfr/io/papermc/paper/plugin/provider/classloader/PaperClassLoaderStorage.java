/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.classloader;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorageAccess;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import org.bukkit.plugin.java.PluginClassLoader;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface PaperClassLoaderStorage {
    public static PaperClassLoaderStorage instance() {
        return PaperClassLoaderStorageAccess.INSTANCE;
    }

    public PluginClassLoaderGroup registerSpigotGroup(PluginClassLoader var1);

    public PluginClassLoaderGroup registerOpenGroup(ConfiguredPluginClassLoader var1);

    public PluginClassLoaderGroup registerAccessBackedGroup(ConfiguredPluginClassLoader var1, ClassLoaderAccess var2);

    public void unregisterClassloader(ConfiguredPluginClassLoader var1);

    public boolean registerUnsafePlugin(ConfiguredPluginClassLoader var1);
}

