// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader.group;

import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;

@ApiStatus.Internal
public abstract class SimpleListPluginClassLoaderGroup implements PluginClassLoaderGroup
{
    private static final boolean DISABLE_CLASS_PRIORITIZATION;
    protected final List<ConfiguredPluginClassLoader> classloaders;
    
    protected SimpleListPluginClassLoaderGroup() {
        this(new CopyOnWriteArrayList<ConfiguredPluginClassLoader>());
    }
    
    protected SimpleListPluginClassLoaderGroup(final List<ConfiguredPluginClassLoader> classloaders) {
        this.classloaders = classloaders;
    }
    
    @Nullable
    @Override
    public Class<?> getClassByName(final String name, final boolean resolve, final ConfiguredPluginClassLoader requester) {
        if (!SimpleListPluginClassLoaderGroup.DISABLE_CLASS_PRIORITIZATION) {
            try {
                return this.lookupClass(name, false, requester);
            }
            catch (final ClassNotFoundException ex) {}
        }
        for (final ConfiguredPluginClassLoader loader : this.classloaders) {
            try {
                return this.lookupClass(name, resolve, loader);
            }
            catch (final ClassNotFoundException ex2) {
                continue;
            }
            break;
        }
        return null;
    }
    
    protected Class<?> lookupClass(final String name, final boolean resolve, final ConfiguredPluginClassLoader current) throws ClassNotFoundException {
        return current.loadClass(name, resolve, false, true);
    }
    
    @Override
    public void remove(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.classloaders.remove(configuredPluginClassLoader);
    }
    
    @Override
    public void add(final ConfiguredPluginClassLoader configuredPluginClassLoader) {
        this.classloaders.add(configuredPluginClassLoader);
    }
    
    public List<ConfiguredPluginClassLoader> getClassLoaders() {
        return this.classloaders;
    }
    
    @Override
    public String toString() {
        return "SimpleListPluginClassLoaderGroup{classloaders=" + String.valueOf(this.classloaders);
    }
    
    static {
        DISABLE_CLASS_PRIORITIZATION = Boolean.getBoolean("Paper.DisableClassPrioritization");
    }
}
