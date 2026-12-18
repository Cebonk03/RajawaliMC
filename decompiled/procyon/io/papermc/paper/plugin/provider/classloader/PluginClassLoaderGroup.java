// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.classloader;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public interface PluginClassLoaderGroup
{
    Class<?> getClassByName(final String p0, final boolean p1, final ConfiguredPluginClassLoader p2);
    
    @Contract(mutates = "this")
    void remove(final ConfiguredPluginClassLoader p0);
    
    @Contract(mutates = "this")
    void add(final ConfiguredPluginClassLoader p0);
    
    ClassLoaderAccess getAccess();
}
