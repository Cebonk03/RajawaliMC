// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;

@ApiStatus.Internal
public class SingletonPluginClassLoaderGroup implements PluginClassLoaderGroup
{
    private final ConfiguredPluginClassLoader configuredPluginClassLoader;
    private final Access access;
    
    public SingletonPluginClassLoaderGroup(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.configuredPluginClassLoader = configuredPluginClassLoader;
        this.access = new Access();
    }
    
    @Nullable
    @Override
    public Class<?> getClassByName(final String name, final boolean resolve, final ConfiguredPluginClassLoader requester) {
        try {
            return this.configuredPluginClassLoader.loadClass(name, resolve, false, true);
        }
        catch (final ClassNotFoundException ex) {
            return null;
        }
    }
    
    @Override
    public void remove(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }
    
    @Override
    public void add(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }
    
    @Override
    public ClassLoaderAccess getAccess() {
        return this.access;
    }
    
    @Override
    public String toString() {
        return "SingletonPluginClassLoaderGroup{configuredPluginClassLoader=" + String.valueOf(this.configuredPluginClassLoader) + ", access=" + String.valueOf(this.access);
    }
    
    @ApiStatus.Internal
    private class Access implements ClassLoaderAccess
    {
        @Override
        public boolean canAccess(final ConfiguredPluginClassLoader classLoader) {
            return SingletonPluginClassLoaderGroup.this.configuredPluginClassLoader == classLoader;
        }
    }
}
