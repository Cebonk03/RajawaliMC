// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.classloader;

import org.bukkit.plugin.java.PluginClassLoader;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface PaperClassLoaderStorage
{
    default PaperClassLoaderStorage instance() {
        return PaperClassLoaderStorageAccess.INSTANCE;
    }
    
    PluginClassLoaderGroup registerSpigotGroup(final PluginClassLoader p0);
    
    PluginClassLoaderGroup registerOpenGroup(final ConfiguredPluginClassLoader p0);
    
    PluginClassLoaderGroup registerAccessBackedGroup(final ConfiguredPluginClassLoader p0, final ClassLoaderAccess p1);
    
    void unregisterClassloader(final ConfiguredPluginClassLoader p0);
    
    boolean registerUnsafePlugin(final ConfiguredPluginClassLoader p0);
}
