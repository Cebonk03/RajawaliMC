// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.OverrideOnly
public interface PluginLoader
{
    void classloader(final PluginClasspathBuilder p0);
}
