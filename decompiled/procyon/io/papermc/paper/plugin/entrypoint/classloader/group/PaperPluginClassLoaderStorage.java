// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import org.jetbrains.annotations.ApiStatus;
import java.util.Iterator;
import java.util.ArrayList;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.bukkit.plugin.java.PluginClassLoader;
import java.util.concurrent.CopyOnWriteArrayList;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import java.util.List;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;

public final class PaperPluginClassLoaderStorage implements PaperClassLoaderStorage
{
    private final GlobalPluginClassLoaderGroup globalGroup;
    private final List<PluginClassLoaderGroup> groups;
    
    public PaperPluginClassLoaderStorage() {
        this.globalGroup = new GlobalPluginClassLoaderGroup();
        (this.groups = new CopyOnWriteArrayList<PluginClassLoaderGroup>()).add(this.globalGroup);
    }
    
    @Override
    public PluginClassLoaderGroup registerSpigotGroup(final PluginClassLoader pluginClassLoader) {
        return this.registerGroup(pluginClassLoader, new SpigotPluginClassLoaderGroup(this.globalGroup, library -> pluginClassLoader.dependencyContext.isTransitiveDependency(pluginClassLoader.getConfiguration(), library.getConfiguration()), pluginClassLoader));
    }
    
    @Override
    public PluginClassLoaderGroup registerOpenGroup(final ConfiguredPluginClassLoader classLoader) {
        return this.registerGroup(classLoader, this.globalGroup);
    }
    
    @Override
    public PluginClassLoaderGroup registerAccessBackedGroup(final ConfiguredPluginClassLoader classLoader, final ClassLoaderAccess access) {
        final List<ConfiguredPluginClassLoader> allowedLoaders = new ArrayList<ConfiguredPluginClassLoader>();
        for (final ConfiguredPluginClassLoader configuredPluginClassLoader : this.globalGroup.getClassLoaders()) {
            if (access.canAccess(configuredPluginClassLoader)) {
                allowedLoaders.add(configuredPluginClassLoader);
            }
        }
        return this.registerGroup(classLoader, new StaticPluginClassLoaderGroup(allowedLoaders, access, classLoader));
    }
    
    private PluginClassLoaderGroup registerGroup(final ConfiguredPluginClassLoader classLoader, PluginClassLoaderGroup group) {
        for (final PluginClassLoaderGroup loaderGroup : this.groups) {
            if (loaderGroup.getAccess().canAccess(classLoader)) {
                loaderGroup.add(classLoader);
            }
        }
        group = new LockingClassLoaderGroup(group);
        this.groups.add(group);
        return group;
    }
    
    @Override
    public void unregisterClassloader(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.globalGroup.remove(configuredPluginClassLoader);
        this.groups.remove(configuredPluginClassLoader.getGroup());
        for (final PluginClassLoaderGroup group : this.groups) {
            group.remove(configuredPluginClassLoader);
        }
    }
    
    @Override
    public boolean registerUnsafePlugin(final ConfiguredPluginClassLoader pluginLoader) {
        if (this.globalGroup.getClassLoaders().contains(pluginLoader)) {
            return false;
        }
        this.globalGroup.add(pluginLoader);
        return true;
    }
    
    @ApiStatus.Internal
    public GlobalPluginClassLoaderGroup getGlobalGroup() {
        return this.globalGroup;
    }
    
    @ApiStatus.Internal
    public List<PluginClassLoaderGroup> getGroups() {
        return this.groups;
    }
}
