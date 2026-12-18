// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.classloader;

import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import java.io.Closeable;

@NullMarked
@ApiStatus.Internal
public interface ConfiguredPluginClassLoader extends Closeable
{
    PluginMeta getConfiguration();
    
    Class<?> loadClass(final String p0, final boolean p1, final boolean p2, final boolean p3) throws ClassNotFoundException;
    
    void init(final JavaPlugin p0);
    
    JavaPlugin getPlugin();
    
    PluginClassLoaderGroup getGroup();
}
