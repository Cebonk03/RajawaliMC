/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.loader;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.OverrideOnly
public interface PluginLoader {
    public void classloader(PluginClasspathBuilder var1);
}

