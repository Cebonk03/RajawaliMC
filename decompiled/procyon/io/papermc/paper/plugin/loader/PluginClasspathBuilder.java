// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.loader;

import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PluginClasspathBuilder
{
    @Contract("_ -> this")
    PluginClasspathBuilder addLibrary(final ClassPathLibrary p0);
    
    PluginProviderContext getContext();
}
