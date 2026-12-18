/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.classloader;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Internal
public interface PluginClassLoaderGroup {
    public @Nullable Class<?> getClassByName(String var1, boolean var2, ConfiguredPluginClassLoader var3);

    @Contract(mutates="this")
    public void remove(ConfiguredPluginClassLoader var1);

    @Contract(mutates="this")
    public void add(ConfiguredPluginClassLoader var1);

    public ClassLoaderAccess getAccess();
}

