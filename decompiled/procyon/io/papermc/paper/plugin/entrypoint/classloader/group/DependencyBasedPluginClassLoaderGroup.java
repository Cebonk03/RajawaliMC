// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import java.util.Iterator;
import java.util.List;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.ArrayList;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class DependencyBasedPluginClassLoaderGroup extends SimpleListPluginClassLoaderGroup
{
    private final GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup;
    private final ClassLoaderAccess access;
    
    public DependencyBasedPluginClassLoaderGroup(final GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup, final ClassLoaderAccess access) {
        super(new ArrayList<ConfiguredPluginClassLoader>());
        this.access = access;
        this.globalPluginClassLoaderGroup = globalPluginClassLoaderGroup;
    }
    
    public void populateDependencies() {
        super.classloaders.clear();
        for (final ConfiguredPluginClassLoader configuredPluginClassLoader : this.globalPluginClassLoaderGroup.getClassLoaders()) {
            if (this.access.canAccess(configuredPluginClassLoader)) {
                super.classloaders.add(configuredPluginClassLoader);
            }
        }
    }
    
    @Override
    public ClassLoaderAccess getAccess() {
        return this.access;
    }
    
    @Override
    public String toString() {
        return "DependencyBasedPluginClassLoaderGroup{globalPluginClassLoaderGroup=" + String.valueOf(this.globalPluginClassLoaderGroup) + ", access=" + String.valueOf(this.access) + ", classloaders=" + String.valueOf(super.classloaders);
    }
}
