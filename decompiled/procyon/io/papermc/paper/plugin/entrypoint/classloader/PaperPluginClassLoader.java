// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.classloader;

import java.io.File;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Enumeration;
import java.net.URL;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import java.io.IOException;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import java.util.jar.JarFile;
import java.nio.file.Path;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Logger;
import java.util.Set;
import java.net.URLClassLoader;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;

public class PaperPluginClassLoader extends PaperSimplePluginClassLoader implements ConfiguredPluginClassLoader
{
    private final URLClassLoader libraryLoader;
    private final Set<String> seenIllegalAccess;
    private final Logger logger;
    @Nullable
    private JavaPlugin loadedJavaPlugin;
    @Nullable
    private PluginClassLoaderGroup group;
    
    public PaperPluginClassLoader(final Logger logger, final Path source, final JarFile file, final PaperPluginMeta configuration, final ClassLoader parentLoader, final URLClassLoader libraryLoader) throws IOException {
        super(source, file, configuration, parentLoader);
        this.seenIllegalAccess = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
        this.libraryLoader = libraryLoader;
        this.logger = logger;
        if (this.configuration().hasOpenClassloader()) {
            this.group = PaperClassLoaderStorage.instance().registerOpenGroup(this);
        }
    }
    
    private PaperPluginMeta configuration() {
        return (PaperPluginMeta)super.configuration;
    }
    
    public void refreshClassloaderDependencyTree(final DependencyContext dependencyContext) {
        if (this.configuration().hasOpenClassloader()) {
            return;
        }
        if (this.group != null) {
            PaperClassLoaderStorage.instance().unregisterClassloader(this);
        }
        this.group = PaperClassLoaderStorage.instance().registerAccessBackedGroup(this, classLoader -> dependencyContext.isTransitiveDependency(super.configuration, classLoader.getConfiguration()));
    }
    
    @Override
    public URL getResource(final String name) {
        final URL resource = this.findResource(name);
        if (resource == null && this.libraryLoader != null) {
            return this.libraryLoader.getResource(name);
        }
        return resource;
    }
    
    @Override
    public Enumeration<URL> getResources(final String name) throws IOException {
        final List<URL> resources = new ArrayList<URL>();
        this.addEnumeration(resources, this.findResources(name));
        if (this.libraryLoader != null) {
            this.addEnumeration(resources, this.libraryLoader.getResources(name));
        }
        return Collections.enumeration(resources);
    }
    
    private <T> void addEnumeration(final List<T> list, final Enumeration<T> enumeration) {
        while (enumeration.hasMoreElements()) {
            list.add(enumeration.nextElement());
        }
    }
    
    @Override
    protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
        return this.loadClass(name, resolve, true, true);
    }
    
    @Override
    public PluginMeta getConfiguration() {
        return super.configuration;
    }
    
    @Override
    public Class<?> loadClass(@NotNull final String name, final boolean resolve, final boolean checkGroup, final boolean checkLibraries) throws ClassNotFoundException {
        try {
            final Class<?> result = super.loadClass(name, resolve);
            if (checkGroup || result.getClassLoader() == this) {
                return result;
            }
        }
        catch (final ClassNotFoundException ex) {}
        if (checkLibraries) {
            try {
                return this.libraryLoader.loadClass(name);
            }
            catch (final ClassNotFoundException ex2) {}
        }
        if (checkGroup) {
            if (this.group == null) {
                throw new IllegalStateException("Tried to resolve class while group was not yet initialized");
            }
            final Class<?> clazz = this.group.getClassByName(name, resolve, this);
            if (clazz != null) {
                return clazz;
            }
        }
        throw new ClassNotFoundException(name);
    }
    
    @Override
    public void init(final JavaPlugin plugin) {
        final PluginMeta config = super.configuration;
        final PluginDescriptionFile pluginDescriptionFile = new PluginDescriptionFile(config.getName(), config.getName(), config.getProvidedPlugins(), config.getMainClass(), "", config.getPluginDependencies(), config.getPluginSoftDependencies(), config.getLoadBeforePlugins(), config.getVersion(), Map.of(), config.getDescription(), config.getAuthors(), config.getContributors(), config.getWebsite(), config.getLoggerPrefix(), config.getLoadOrder(), config.getPermissions(), config.getPermissionDefault(), Set.of(), config.getAPIVersion(), List.of());
        final File dataFolder = new File(Bukkit.getPluginsFolder(), pluginDescriptionFile.getName());
        plugin.init(Bukkit.getServer(), pluginDescriptionFile, dataFolder, super.source.toFile(), this, config, this.logger);
        this.loadedJavaPlugin = plugin;
    }
    
    @Nullable
    @Override
    public JavaPlugin getPlugin() {
        return this.loadedJavaPlugin;
    }
    
    @Override
    public String toString() {
        return "PaperPluginClassLoader{libraryLoader=" + String.valueOf(this.libraryLoader) + ", seenIllegalAccess=" + String.valueOf(this.seenIllegalAccess) + ", loadedJavaPlugin=" + String.valueOf(this.loadedJavaPlugin);
    }
    
    @Override
    public void close() throws IOException {
        try (final JarFile jar = super.jar;
             final URLClassLoader libraryLoader = this.libraryLoader) {
            super.close();
        }
    }
    
    @Nullable
    @Override
    public PluginClassLoaderGroup getGroup() {
        return this.group;
    }
    
    static {
        registerAsParallelCapable();
    }
}
