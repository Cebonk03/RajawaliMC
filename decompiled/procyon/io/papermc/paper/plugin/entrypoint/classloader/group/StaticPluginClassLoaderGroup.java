// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import java.util.List;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class StaticPluginClassLoaderGroup extends SimpleListPluginClassLoaderGroup
{
    private final ClassLoaderAccess access;
    private final ConfiguredPluginClassLoader mainClassloaderHolder;
    
    public StaticPluginClassLoaderGroup(final List<ConfiguredPluginClassLoader> classloaders, final ClassLoaderAccess access, final ConfiguredPluginClassLoader mainClassloaderHolder) {
        super(classloaders);
        this.access = access;
        this.mainClassloaderHolder = mainClassloaderHolder;
    }
    
    @Override
    public ClassLoaderAccess getAccess() {
        return this.access;
    }
    
    @ApiStatus.Internal
    public ConfiguredPluginClassLoader getPluginClassloader() {
        return this.mainClassloaderHolder;
    }
    
    @Override
    public String toString() {
        return "StaticPluginClassLoaderGroup{access=" + String.valueOf(this.access) + ", classloaders=" + String.valueOf(super.classloaders);
    }
}
