// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.java;

import java.util.Collection;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import com.universeprojects.sentry.SentryContext;
import co.aikar.timings.TimedEventExecutor;
import java.lang.reflect.InvocationTargetException;
import org.bukkit.event.EventException;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.AuthorNagException;
import java.util.Arrays;
import java.util.logging.Level;
import org.bukkit.Warning;
import org.bukkit.event.EventHandler;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.HashMap;
import org.bukkit.plugin.RegisteredListener;
import java.util.Set;
import org.bukkit.event.Event;
import java.util.Map;
import org.bukkit.event.Listener;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import org.bukkit.plugin.SimplePluginManager;
import java.util.jar.JarEntry;
import java.io.InputStream;
import org.yaml.snakeyaml.error.YAMLException;
import java.io.IOException;
import java.util.zip.ZipEntry;
import org.bukkit.plugin.InvalidDescriptionException;
import java.io.FileNotFoundException;
import java.util.jar.JarFile;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import java.io.File;
import com.google.common.base.Preconditions;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.Server;
import org.bukkit.plugin.PluginLoader;

@Deprecated(forRemoval = true)
public final class JavaPluginLoader implements PluginLoader
{
    final Server server;
    private final Pattern[] fileFilters;
    private final List<PluginClassLoader> loaders;
    private final LibraryLoader libraryLoader;
    
    @Deprecated(since = "1.4.5")
    public JavaPluginLoader(@NotNull final Server instance) {
        this.fileFilters = new Pattern[] { Pattern.compile("\\.jar$") };
        this.loaders = new CopyOnWriteArrayList<PluginClassLoader>();
        Preconditions.checkArgument(instance != null, (Object)"Server cannot be null");
        this.server = instance;
        LibraryLoader libraryLoader = null;
        try {
            libraryLoader = new LibraryLoader(this.server.getLogger());
        }
        catch (final NoClassDefFoundError ex) {
            this.server.getLogger().warning("Could not initialize LibraryLoader (missing dependencies?)");
        }
        this.libraryLoader = libraryLoader;
    }
    
    @NotNull
    @Override
    public Plugin loadPlugin(@NotNull final File file) throws InvalidPluginException {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    @Override
    public PluginDescriptionFile getPluginDescription(@NotNull final File file) throws InvalidDescriptionException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        JarFile jar = null;
        InputStream stream = null;
        try {
            jar = new JarFile(file);
            final JarEntry entry = jar.getJarEntry("plugin.yml");
            if (entry == null) {
                throw new InvalidDescriptionException(new FileNotFoundException("Jar does not contain plugin.yml"));
            }
            stream = jar.getInputStream(entry);
            return new PluginDescriptionFile(stream);
        }
        catch (final IOException ex) {
            throw new InvalidDescriptionException(ex);
        }
        catch (final YAMLException ex2) {
            throw new InvalidDescriptionException((Throwable)ex2);
        }
        finally {
            if (jar != null) {
                try {
                    jar.close();
                }
                catch (final IOException ex3) {}
            }
            if (stream != null) {
                try {
                    stream.close();
                }
                catch (final IOException ex4) {}
            }
        }
    }
    
    @NotNull
    @Override
    public Pattern[] getPluginFileFilters() {
        return this.fileFilters.clone();
    }
    
    @Nullable
    Class<?> getClassByName(final String name, final boolean resolve, final PluginDescriptionFile description) {
        for (final PluginClassLoader loader : this.loaders) {
            try {
                return loader.loadClass0(name, resolve, false, ((SimplePluginManager)this.server.getPluginManager()).isTransitiveDepend(description, loader.plugin.getDescription()));
            }
            catch (final ClassNotFoundException ex) {
                continue;
            }
            break;
        }
        return null;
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
    
    @NotNull
    @Override
    public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin can not be null");
        Preconditions.checkArgument(listener != null, (Object)"Listener can not be null");
        final Map<Class<? extends Event>, Set<RegisteredListener>> ret = new HashMap<Class<? extends Event>, Set<RegisteredListener>>();
        Set<Method> methods;
        try {
            final Method[] publicMethods = listener.getClass().getMethods();
            final Method[] privateMethods = listener.getClass().getDeclaredMethods();
            methods = new HashSet<Method>(publicMethods.length + privateMethods.length, 1.0f);
            for (final Method method : publicMethods) {
                methods.add(method);
            }
            for (final Method method : privateMethods) {
                methods.add(method);
            }
        }
        catch (final NoClassDefFoundError e) {
            plugin.getLogger().severe("Plugin " + plugin.getDescription().getFullName() + " has failed to register events for " + String.valueOf(listener.getClass()) + " because " + e.getMessage() + " does not exist.");
            return ret;
        }
        for (Method method2 : methods) {
            final EventHandler eh = method2.getAnnotation(EventHandler.class);
            if (eh == null) {
                continue;
            }
            if (method2.isBridge()) {
                continue;
            }
            if (method2.isSynthetic()) {
                continue;
            }
            final Class<?> checkClass;
            if (method2.getParameterTypes().length != 1 || !Event.class.isAssignableFrom(checkClass = method2.getParameterTypes()[0])) {
                plugin.getLogger().severe(plugin.getDescription().getFullName() + " attempted to register an invalid EventHandler method signature \"" + method2.toGenericString() + "\" in " + String.valueOf(listener.getClass()));
            }
            else {
                final Class<? extends Event> eventClass = checkClass.asSubclass(Event.class);
                method2.setAccessible(true);
                Set<RegisteredListener> eventSet = ret.get(eventClass);
                if (eventSet == null) {
                    eventSet = new HashSet<RegisteredListener>();
                    ret.put(eventClass, eventSet);
                }
                Class<?> clazz = eventClass;
                while (Event.class.isAssignableFrom(clazz)) {
                    if (clazz.getAnnotation(Deprecated.class) != null) {
                        final Warning warning = clazz.getAnnotation(Warning.class);
                        final Warning.WarningState warningState = this.server.getWarningState();
                        if (!warningState.printFor(warning)) {
                            break;
                        }
                        plugin.getLogger().log(Level.WARNING, String.format("\"%s\" has registered a listener for %s on method \"%s\", but the event is Deprecated. \"%s\"; please notify the authors %s.", plugin.getDescription().getFullName(), clazz.getName(), method2.toGenericString(), (warning != null && warning.reason().length() != 0) ? warning.reason() : "Server performance will be affected", Arrays.toString(plugin.getDescription().getAuthors().toArray())), (warningState == Warning.WarningState.ON) ? new AuthorNagException((String)null) : null);
                        break;
                    }
                    else {
                        clazz = clazz.getSuperclass();
                    }
                }
                final EventExecutor executor = new TimedEventExecutor(new EventExecutor(this) {
                    @Override
                    public void execute(@NotNull final Listener listener, @NotNull final Event event) throws EventException {
                        try {
                            if (!eventClass.isAssignableFrom(event.getClass())) {
                                return;
                            }
                            method2.invoke(listener, event);
                        }
                        catch (final InvocationTargetException ex) {
                            throw new EventException(ex.getCause());
                        }
                        catch (final Throwable t) {
                            throw new EventException(t);
                        }
                    }
                }, plugin, method2, eventClass);
                eventSet.add(new RegisteredListener(listener, executor, eh.priority(), plugin, eh.ignoreCancelled()));
            }
        }
        return ret;
    }
    
    @Override
    public void enablePlugin(@NotNull final Plugin plugin) {
        Preconditions.checkArgument(plugin instanceof JavaPlugin, (Object)"Plugin is not associated with this PluginLoader");
        if (!plugin.isEnabled()) {
            plugin.getLogger().info("Enabling " + plugin.getDescription().getFullName());
            final JavaPlugin jPlugin = (JavaPlugin)plugin;
            final PluginClassLoader pluginLoader = (PluginClassLoader)jPlugin.getClassLoader();
            if (!this.loaders.contains(pluginLoader)) {
                this.loaders.add(pluginLoader);
                this.server.getLogger().log(Level.WARNING, "Enabled plugin with unregistered PluginClassLoader " + plugin.getDescription().getFullName());
            }
            try {
                jPlugin.setEnabled(true);
            }
            catch (final Throwable ex) {
                SentryContext.setPluginContext(plugin);
                this.server.getLogger().log(Level.SEVERE, "Error occurred while enabling " + plugin.getDescription().getFullName() + " (Is it up to date?)", ex);
                SentryContext.removePluginContext();
            }
            this.server.getPluginManager().callEvent(new PluginEnableEvent(plugin));
        }
    }
    
    @Override
    public void disablePlugin(@NotNull final Plugin plugin) {
        Preconditions.checkArgument(plugin instanceof JavaPlugin, (Object)"Plugin is not associated with this PluginLoader");
        if (plugin.isEnabled()) {
            final String message = String.format("Disabling %s", plugin.getDescription().getFullName());
            plugin.getLogger().info(message);
            this.server.getPluginManager().callEvent(new PluginDisableEvent(plugin));
            final JavaPlugin jPlugin = (JavaPlugin)plugin;
            final ClassLoader cloader = jPlugin.getClassLoader();
            try {
                jPlugin.setEnabled(false);
            }
            catch (final Throwable ex) {
                SentryContext.setPluginContext(plugin);
                this.server.getLogger().log(Level.SEVERE, "Error occurred while disabling " + plugin.getDescription().getFullName() + " (Is it up to date?)", ex);
                SentryContext.removePluginContext();
            }
            if (cloader instanceof final PluginClassLoader loader) {
                this.loaders.remove(loader);
                final Collection<Class<?>> classes = loader.getClasses();
                for (final Class<?> clazz : classes) {
                    this.removeClass(clazz);
                }
                try {
                    loader.close();
                }
                catch (final IOException ex2) {}
            }
        }
    }
}
