/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.classloader;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import java.io.Closeable;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Internal
public interface ConfiguredPluginClassLoader
extends Closeable {
    public PluginMeta getConfiguration();

    public Class<?> loadClass(String var1, boolean var2, boolean var3, boolean var4) throws ClassNotFoundException;

    public void init(JavaPlugin var1);

    public @Nullable JavaPlugin getPlugin();

    public @Nullable PluginClassLoaderGroup getGroup();
}

