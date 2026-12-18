// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.java;

import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.security.CodeSigner;
import java.io.InputStream;
import java.util.jar.JarEntry;
import java.security.CodeSource;
import org.bukkit.Bukkit;
import com.google.common.io.ByteStreams;
import java.util.zip.ZipEntry;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Enumeration;
import java.net.MalformedURLException;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.InaccessibleObjectException;
import org.bukkit.plugin.InvalidPluginException;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import com.destroystokyo.paper.utils.PaperPluginLogger;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import java.util.logging.Logger;
import java.util.Set;
import java.net.URL;
import java.util.jar.Manifest;
import java.util.jar.JarFile;
import java.io.File;
import org.bukkit.plugin.PluginDescriptionFile;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.net.URLClassLoader;

@ApiStatus.Internal
public final class PluginClassLoader extends URLClassLoader implements ConfiguredPluginClassLoader
{
    private final JavaPluginLoader loader;
    private final Map<String, Class<?>> classes;
    private final PluginDescriptionFile description;
    private final File dataFolder;
    private final File file;
    private final JarFile jar;
    private final Manifest manifest;
    private final URL url;
    private final ClassLoader libraryLoader;
    final JavaPlugin plugin;
    private JavaPlugin pluginInit;
    private IllegalStateException pluginState;
    private final Set<String> seenIllegalAccess;
    private Logger logger;
    private PluginClassLoaderGroup classLoaderGroup;
    public DependencyContext dependencyContext;
    private boolean closed;
    
    @ApiStatus.Internal
    public PluginClassLoader(@Nullable final ClassLoader parent, @NotNull final PluginDescriptionFile description, @NotNull final File dataFolder, @NotNull final File file, @Nullable final ClassLoader libraryLoader, final JarFile jarFile, final DependencyContext dependencyContext) throws IOException, InvalidPluginException, MalformedURLException {
        super(file.getName(), new URL[] { file.toURI().toURL() }, parent);
        this.classes = new ConcurrentHashMap<String, Class<?>>();
        this.seenIllegalAccess = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
        this.closed = false;
        this.loader = null;
        this.description = description;
        this.dataFolder = dataFolder;
        this.file = file;
        this.jar = jarFile;
        this.manifest = this.jar.getManifest();
        this.url = file.toURI().toURL();
        this.libraryLoader = libraryLoader;
        this.logger = PaperPluginLogger.getLogger(description);
        this.dependencyContext = dependencyContext;
        this.classLoaderGroup = PaperClassLoaderStorage.instance().registerSpigotGroup(this);
        Class<?> jarClass;
        try {
            jarClass = Class.forName(description.getMain(), true, this);
        }
        catch (final ClassNotFoundException ex) {
            throw new InvalidPluginException("Cannot find main class `" + description.getMain(), (Throwable)ex);
        }
        Class<? extends JavaPlugin> pluginClass;
        try {
            pluginClass = jarClass.asSubclass(JavaPlugin.class);
        }
        catch (final ClassCastException ex2) {
            throw new InvalidPluginException("main class `" + description.getMain() + "' must extend JavaPlugin", (Throwable)ex2);
        }
        Constructor<? extends JavaPlugin> pluginConstructor;
        try {
            pluginConstructor = pluginClass.getDeclaredConstructor((Class<?>[])new Class[0]);
        }
        catch (final NoSuchMethodException ex3) {
            throw new InvalidPluginException("main class `" + description.getMain() + "' must have a no-args constructor", (Throwable)ex3);
        }
        try {
            pluginConstructor.setAccessible(true);
        }
        catch (final InaccessibleObjectException | SecurityException ex4) {
            throw new InvalidPluginException("main class `" + description.getMain() + "' constructor inaccessible", (Throwable)ex4);
        }
        try {
            this.plugin = (JavaPlugin)pluginConstructor.newInstance(new Object[0]);
        }
        catch (final IllegalAccessException ex5) {
            throw new InvalidPluginException("main class `" + description.getMain() + "' constructor inaccessible", (Throwable)ex5);
        }
        catch (final InstantiationException ex6) {
            throw new InvalidPluginException("main class `" + description.getMain() + "' must not be abstract", (Throwable)ex6);
        }
        catch (final IllegalArgumentException ex7) {
            throw new InvalidPluginException("Could not invoke main class `" + description.getMain() + "' constructor", (Throwable)ex7);
        }
        catch (final ExceptionInInitializerError | InvocationTargetException ex8) {
            throw new InvalidPluginException("Exception initializing main class `" + description.getMain(), ex8);
        }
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
        final ArrayList<URL> resources = new ArrayList<URL>();
        this.addEnumeration(resources, this.findResources(name));
        if (this.libraryLoader != null) {
            this.addEnumeration(resources, this.libraryLoader.getResources(name));
        }
        return Collections.enumeration(resources);
    }
    
    private <T> void addEnumeration(final ArrayList<T> list, final Enumeration<T> enumeration) {
        while (enumeration.hasMoreElements()) {
            list.add(enumeration.nextElement());
        }
    }
    
    @Override
    public Class<?> loadClass(@NotNull final String name, final boolean resolve, final boolean checkGlobal, final boolean checkLibraries) throws ClassNotFoundException {
        return this.loadClass0(name, resolve, checkGlobal, checkLibraries);
    }
    
    @Override
    public PluginMeta getConfiguration() {
        return this.description;
    }
    
    @Override
    public void init(final JavaPlugin plugin) {
        this.initialize(plugin);
    }
    
    @Override
    public JavaPlugin getPlugin() {
        return this.plugin;
    }
    
    @Override
    protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
        return this.loadClass0(name, resolve, true, true);
    }
    
    Class<?> loadClass0(@NotNull final String name, final boolean resolve, final boolean checkGlobal, final boolean checkLibraries) throws ClassNotFoundException {
        try {
            final Class<?> result = super.loadClass(name, resolve);
            if (checkGlobal || result.getClassLoader() == this) {
                return result;
            }
        }
        catch (final ClassNotFoundException ex) {}
        if (checkLibraries && this.libraryLoader != null) {
            try {
                return this.libraryLoader.loadClass(name);
            }
            catch (final ClassNotFoundException ex2) {}
        }
        if (checkGlobal) {
            final Class<?> result = this.classLoaderGroup.getClassByName(name, resolve, this);
            if (result != null) {
                return result;
            }
        }
        throw new ClassNotFoundException(name);
    }
    
    public boolean _airplane_hasClass(@NotNull final String name) {
        return this.classes.containsKey(name);
    }
    
    @Override
    protected Class<?> findClass(final String name) throws ClassNotFoundException {
        if (name.startsWith("org.bukkit.") || name.startsWith("net.minecraft.")) {
            throw new ClassNotFoundException(name);
        }
        Class<?> result = this.classes.get(name);
        if (result == null && !this.closed) {
            final String path = name.replace('.', '/').concat(".class");
            JarEntry entry;
            try {
                entry = this.jar.getJarEntry(path);
            }
            catch (final IllegalStateException zipFileClosed) {
                if (this.plugin == null) {
                    throw zipFileClosed;
                }
                throw new IllegalStateException("The plugin classloader for " + this.plugin.getName() + " has thrown a zip file error.", (Throwable)zipFileClosed);
            }
            if (entry != null) {
                byte[] classBytes;
                try (final InputStream is = this.jar.getInputStream(entry)) {
                    classBytes = ByteStreams.toByteArray(is);
                }
                catch (final IOException ex) {
                    throw new ClassNotFoundException(name, ex);
                }
                classBytes = Bukkit.getServer().getUnsafe().processClass(this.description, path, classBytes);
                final int dot = name.lastIndexOf(46);
                if (dot != -1) {
                    final String pkgName = name.substring(0, dot);
                    if (this.getPackage(pkgName) == null) {
                        try {
                            if (this.manifest != null) {
                                this.definePackage(pkgName, this.manifest, this.url);
                            }
                            else {
                                this.definePackage(pkgName, null, null, null, null, null, null, null);
                            }
                        }
                        catch (final IllegalArgumentException ex2) {
                            if (this.getPackage(pkgName) == null) {
                                throw new IllegalStateException("Cannot find package " + pkgName);
                            }
                        }
                    }
                }
                final CodeSigner[] signers = entry.getCodeSigners();
                final CodeSource source = new CodeSource(this.url, signers);
                result = this.defineClass(name, classBytes, 0, classBytes.length, source);
            }
            if (result == null) {
                result = super.findClass(name);
            }
            this.classes.put(name, result);
            this.setClass(name, result);
        }
        if (result == null) {
            throw new ClassNotFoundException(name);
        }
        return result;
    }
    
    @Override
    public void close() throws IOException {
        try {
            final Collection<Class<?>> classes = this.getClasses();
            for (final Class<?> clazz : classes) {
                this.removeClass(clazz);
            }
            super.close();
        }
        finally {
            this.closed = true;
            this.jar.close();
        }
    }
    
    @NotNull
    Collection<Class<?>> getClasses() {
        return this.classes.values();
    }
    
    public synchronized void initialize(@NotNull final JavaPlugin javaPlugin) {
        Preconditions.checkArgument(javaPlugin != null, (Object)"Initializing plugin cannot be null");
        Preconditions.checkArgument(javaPlugin.getClass().getClassLoader() == this, (Object)"Cannot initialize plugin outside of this class loader");
        if (this.plugin != null || this.pluginInit != null) {
            throw new IllegalArgumentException("Plugin already initialized!", this.pluginState);
        }
        this.pluginState = new IllegalStateException("Initial initialization");
        (this.pluginInit = javaPlugin).init(Bukkit.getServer(), this.description, this.dataFolder, this.file, this, this.description, this.logger);
    }
    
    @Override
    public String toString() {
        final JavaPlugin currPlugin = (this.plugin != null) ? this.plugin : this.pluginInit;
        return "PluginClassLoader{plugin=" + String.valueOf(currPlugin) + ", pluginEnabled=" + String.valueOf((currPlugin == null) ? "uninitialized" : Boolean.valueOf(currPlugin.isEnabled())) + ", url=" + String.valueOf(this.file);
    }
    
    void setClass(@NotNull final String name, @NotNull final Class<?> clazz) {
        if (ConfigurationSerializable.class.isAssignableFrom(clazz)) {
            final Class<? extends ConfigurationSerializable> serializable = clazz.asSubclass(ConfigurationSerializable.class);
            ConfigurationSerialization.registerClass(serializable);
        }
    }
    
    private void removeClass(@NotNull final Class<?> clazz) {
        if (ConfigurationSerializable.class.isAssignableFrom(clazz)) {
            final Class<? extends ConfigurationSerializable> serializable = clazz.asSubclass(ConfigurationSerializable.class);
            ConfigurationSerialization.unregisterClass(serializable);
        }
    }
    
    @Nullable
    @Override
    public PluginClassLoaderGroup getGroup() {
        return this.classLoaderGroup;
    }
    
    static {
        ClassLoader.registerAsParallelCapable();
    }
}
