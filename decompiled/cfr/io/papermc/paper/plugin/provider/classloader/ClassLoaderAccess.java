/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.classloader;

import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface ClassLoaderAccess {
    public boolean canAccess(ConfiguredPluginClassLoader var1);
}

