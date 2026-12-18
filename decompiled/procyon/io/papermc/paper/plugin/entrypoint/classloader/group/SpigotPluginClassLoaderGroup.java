// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.bukkit.plugin.java.PluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class SpigotPluginClassLoaderGroup extends SimpleListPluginClassLoaderGroup
{
    private final Predicate<ConfiguredPluginClassLoader> libraryClassloaderPredicate;
    private final PluginClassLoader pluginClassLoader;
    
    public SpigotPluginClassLoaderGroup(final GlobalPluginClassLoaderGroup globalPluginClassLoaderGroup, final Predicate<ConfiguredPluginClassLoader> libraryClassloaderPredicate, final PluginClassLoader pluginClassLoader) {
        super(globalPluginClassLoaderGroup.getClassLoaders());
        this.libraryClassloaderPredicate = libraryClassloaderPredicate;
        this.pluginClassLoader = pluginClassLoader;
    }
    
    @Override
    public void add(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }
    
    @Override
    public void remove(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
    }
    
    @Override
    public ClassLoaderAccess getAccess() {
        return v -> false;
    }
    
    @Override
    protected Class<?> lookupClass(final String name, final boolean resolve, final ConfiguredPluginClassLoader current) throws ClassNotFoundException {
        return current.loadClass(name, resolve, false, this.libraryClassloaderPredicate.test(current));
    }
    
    public PluginClassLoader getPluginClassLoader() {
        return this.pluginClassLoader;
    }
    
    @Override
    public String toString() {
        return "SpigotPluginClassLoaderGroup{libraryClassloaderPredicate=" + String.valueOf(this.libraryClassloaderPredicate) + ", classloaders=" + String.valueOf(super.classloaders);
    }
}
