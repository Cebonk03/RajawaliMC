// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import io.papermc.paper.plugin.PermissionManager;
import io.papermc.paper.plugin.configuration.PluginMeta;
import co.aikar.timings.Timings;
import com.google.common.graph.Graph;
import com.google.common.graph.Graphs;
import org.bukkit.permissions.PermissionDefault;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import com.destroystokyo.paper.exception.ServerEventException;
import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerPluginEnableDisableException;
import com.universeprojects.sentry.SentryContext;
import org.bukkit.util.FileUtil;
import org.jetbrains.annotations.Nullable;
import java.util.regex.Matcher;
import java.util.LinkedList;
import java.util.HashSet;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.Collection;
import java.util.Collections;
import java.lang.reflect.Constructor;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import com.google.common.graph.GraphBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import org.bukkit.command.SimpleCommandMap;
import java.io.File;
import com.google.common.graph.MutableGraph;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Map;
import org.bukkit.Server;

@Deprecated(forRemoval = true)
public final class SimplePluginManager implements PluginManager
{
    private final Server server;
    private final Map<Pattern, PluginLoader> fileAssociations;
    private final List<Plugin> plugins;
    private final Map<String, Plugin> lookupNames;
    private MutableGraph<String> dependencyGraph;
    private File updateDirectory;
    private final SimpleCommandMap commandMap;
    public final Map<String, Permission> permissions;
    public final Map<Boolean, Set<Permission>> defaultPerms;
    public final Map<String, Map<Permissible, Boolean>> permSubs;
    public final Map<Boolean, Map<Permissible, Boolean>> defSubs;
    public PluginManager paperPluginManager;
    private boolean useTimings;
    
    public SimplePluginManager(@NotNull final Server instance, @NotNull final SimpleCommandMap commandMap) {
        this.fileAssociations = new HashMap<Pattern, PluginLoader>();
        this.plugins = new ArrayList<Plugin>();
        this.lookupNames = new HashMap<String, Plugin>();
        this.dependencyGraph = GraphBuilder.directed().build();
        this.permissions = new HashMap<String, Permission>();
        this.defaultPerms = new LinkedHashMap<Boolean, Set<Permission>>();
        this.permSubs = new HashMap<String, Map<Permissible, Boolean>>();
        this.defSubs = new HashMap<Boolean, Map<Permissible, Boolean>>();
        this.useTimings = false;
        this.server = instance;
        this.commandMap = commandMap;
        this.defaultPerms.put(true, new LinkedHashSet<Permission>());
        this.defaultPerms.put(false, new LinkedHashSet<Permission>());
    }
    
    @Override
    public void registerInterface(@NotNull final Class<? extends PluginLoader> loader) throws IllegalArgumentException {
        if (PluginLoader.class.isAssignableFrom(loader)) {
            PluginLoader instance = null;
            Label_0145: {
                try {
                    final Constructor<? extends PluginLoader> constructor = loader.getConstructor(Server.class);
                    instance = (PluginLoader)constructor.newInstance(this.server);
                    break Label_0145;
                }
                catch (final NoSuchMethodException ex) {
                    final String className = loader.getName();
                    throw new IllegalArgumentException(String.format("Class %s does not have a public %s(Server) constructor", className, className), ex);
                }
                catch (final Exception ex2) {
                    throw new IllegalArgumentException(String.format("Unexpected exception %s while attempting to construct a new instance of %s", ex2.getClass().getName(), loader.getName()), ex2);
                }
                throw new IllegalArgumentException(String.format("Class %s does not implement interface PluginLoader", loader.getName()));
            }
            final Pattern[] patterns = instance.getPluginFileFilters();
            synchronized (this) {
                for (final Pattern pattern : patterns) {
                    this.fileAssociations.put(pattern, instance);
                }
            }
            return;
        }
        throw new IllegalArgumentException(String.format("Class %s does not implement interface PluginLoader", loader.getName()));
    }
    
    @NotNull
    @Override
    public Plugin[] loadPlugins(@NotNull final File directory) {
        return this.loadPlugins(directory, Collections.emptyList());
    }
    
    @NotNull
    public Plugin[] loadPlugins(@NotNull final File directory, @NotNull final List<File> extraPluginJars) {
        final List<Plugin> pluginList = new ArrayList<Plugin>();
        Collections.addAll(pluginList, this.paperPluginManager.loadPlugins(directory));
        for (final File file : extraPluginJars) {
            try {
                pluginList.add(this.paperPluginManager.loadPlugin(file));
            }
            catch (final Exception e) {
                this.server.getLogger().log(Level.SEVERE, "Plugin loading error!", e);
            }
        }
        return pluginList.toArray(new Plugin[0]);
    }
    
    @NotNull
    @Override
    public Plugin[] loadPlugins(@NotNull final File[] files) {
        Preconditions.checkArgument(files != null, (Object)"File list cannot be null");
        final List<Plugin> result = new ArrayList<Plugin>();
        final Set<Pattern> filters = this.fileAssociations.keySet();
        final Map<String, File> plugins = new HashMap<String, File>();
        final Set<String> loadedPlugins = new HashSet<String>();
        final Map<String, String> pluginsProvided = new HashMap<String, String>();
        final Map<String, Collection<String>> dependencies = new HashMap<String, Collection<String>>();
        final Map<String, Collection<String>> softDependencies = new HashMap<String, Collection<String>>();
        for (int length = files.length, i = 0; i < length; ++i) {
            final File file = files[i];
            PluginLoader loader = null;
            for (final Pattern filter : filters) {
                final Matcher match = filter.matcher(file.getName());
                if (match.find()) {
                    loader = this.fileAssociations.get(filter);
                }
            }
            if (loader != null) {
                PluginDescriptionFile description = null;
                try {
                    description = loader.getPluginDescription(file);
                    final String name = description.getName();
                    if (name.equalsIgnoreCase("bukkit") || name.equalsIgnoreCase("minecraft") || name.equalsIgnoreCase("mojang")) {
                        this.server.getLogger().log(Level.SEVERE, "Could not load '" + file.getPath() + "': Restricted Name");
                        continue;
                    }
                    if (description.rawName.indexOf(32) != -1) {
                        this.server.getLogger().log(Level.SEVERE, "Could not load '" + file.getPath() + "': uses the space-character (0x20) in its name");
                        continue;
                    }
                }
                catch (final InvalidDescriptionException ex) {
                    this.server.getLogger().log(Level.SEVERE, "Could not load '" + file.getPath(), (Throwable)ex);
                    continue;
                }
                final File replacedFile = plugins.put(description.getName(), file);
                if (replacedFile != null) {
                    this.server.getLogger().severe(String.format("Ambiguous plugin name `%s' for files `%s' and `%s'", description.getName(), file.getPath(), replacedFile.getPath()));
                }
                final String removedProvided = pluginsProvided.remove(description.getName());
                if (removedProvided != null) {
                    this.server.getLogger().warning(String.format("Ambiguous plugin name `%s'. It is also provided by `%s'", description.getName(), removedProvided));
                }
                for (final String provided : description.getProvides()) {
                    final File pluginFile = plugins.get(provided);
                    if (pluginFile != null) {
                        this.server.getLogger().warning(String.format("`%s provides `%s' while this is also the name of `%s'", file.getPath(), provided, pluginFile.getPath()));
                    }
                    else {
                        final String replacedPlugin = pluginsProvided.put(provided, description.getName());
                        if (replacedPlugin == null) {
                            continue;
                        }
                        this.server.getLogger().warning(String.format("`%s' is provided by both `%s' and `%s'", provided, description.getName(), replacedPlugin));
                    }
                }
                final Collection<String> softDependencySet = description.getSoftDepend();
                if (softDependencySet != null && !softDependencySet.isEmpty()) {
                    if (softDependencies.containsKey(description.getName())) {
                        softDependencies.get(description.getName()).addAll(softDependencySet);
                    }
                    else {
                        softDependencies.put(description.getName(), new LinkedList<String>(softDependencySet));
                    }
                    for (final String depend : softDependencySet) {
                        this.dependencyGraph.putEdge(description.getName(), depend);
                    }
                }
                final Collection<String> dependencySet = description.getDepend();
                if (dependencySet != null && !dependencySet.isEmpty()) {
                    dependencies.put(description.getName(), new LinkedList<String>(dependencySet));
                    for (final String depend2 : dependencySet) {
                        this.dependencyGraph.putEdge(description.getName(), depend2);
                    }
                }
                final Collection<String> loadBeforeSet = description.getLoadBefore();
                if (loadBeforeSet != null && !loadBeforeSet.isEmpty()) {
                    for (final String loadBeforeTarget : loadBeforeSet) {
                        if (softDependencies.containsKey(loadBeforeTarget)) {
                            softDependencies.get(loadBeforeTarget).add(description.getName());
                        }
                        else {
                            final Collection<String> shortSoftDependency = new LinkedList<String>();
                            shortSoftDependency.add(description.getName());
                            softDependencies.put(loadBeforeTarget, shortSoftDependency);
                        }
                        this.dependencyGraph.putEdge(loadBeforeTarget, description.getName());
                    }
                }
            }
        }
        while (!plugins.isEmpty()) {
            boolean missingDependency = true;
            Iterator<Map.Entry<String, File>> pluginIterator = plugins.entrySet().iterator();
            while (pluginIterator.hasNext()) {
                final Map.Entry<String, File> entry = pluginIterator.next();
                final String plugin = entry.getKey();
                if (dependencies.containsKey(plugin)) {
                    final Iterator<String> dependencyIterator = dependencies.get(plugin).iterator();
                    while (dependencyIterator.hasNext()) {
                        final String dependency = dependencyIterator.next();
                        if (loadedPlugins.contains(dependency)) {
                            dependencyIterator.remove();
                        }
                        else {
                            if (!plugins.containsKey(dependency) && !pluginsProvided.containsKey(dependency)) {
                                missingDependency = false;
                                pluginIterator.remove();
                                softDependencies.remove(plugin);
                                dependencies.remove(plugin);
                                this.server.getLogger().log(Level.SEVERE, "Could not load '" + entry.getValue().getPath(), (Throwable)new UnknownDependencyException("Unknown dependency " + dependency + ". Please download and install " + dependency + " to run this plugin."));
                                break;
                            }
                            continue;
                        }
                    }
                    if (dependencies.containsKey(plugin) && dependencies.get(plugin).isEmpty()) {
                        dependencies.remove(plugin);
                    }
                }
                if (softDependencies.containsKey(plugin)) {
                    final Iterator<String> softDependencyIterator = softDependencies.get(plugin).iterator();
                    while (softDependencyIterator.hasNext()) {
                        final String softDependency = softDependencyIterator.next();
                        if (!plugins.containsKey(softDependency) && !pluginsProvided.containsKey(softDependency)) {
                            softDependencyIterator.remove();
                        }
                    }
                    if (softDependencies.get(plugin).isEmpty()) {
                        softDependencies.remove(plugin);
                    }
                }
                if (!dependencies.containsKey(plugin) && !softDependencies.containsKey(plugin) && plugins.containsKey(plugin)) {
                    final File file2 = plugins.get(plugin);
                    pluginIterator.remove();
                    missingDependency = false;
                    try {
                        final Plugin loadedPlugin = this.loadPlugin(file2);
                        if (loadedPlugin != null) {
                            result.add(loadedPlugin);
                            loadedPlugins.add(loadedPlugin.getName());
                            loadedPlugins.addAll(loadedPlugin.getDescription().getProvides());
                        }
                        else {
                            this.server.getLogger().log(Level.SEVERE, "Could not load '" + file2.getPath());
                        }
                    }
                    catch (final InvalidPluginException ex2) {
                        this.server.getLogger().log(Level.SEVERE, "Could not load '" + file2.getPath(), (Throwable)ex2);
                    }
                }
            }
            if (missingDependency) {
                pluginIterator = plugins.entrySet().iterator();
                while (pluginIterator.hasNext()) {
                    final Map.Entry<String, File> entry = pluginIterator.next();
                    final String plugin = entry.getKey();
                    if (!dependencies.containsKey(plugin)) {
                        softDependencies.remove(plugin);
                        missingDependency = false;
                        final File file2 = entry.getValue();
                        pluginIterator.remove();
                        try {
                            final Plugin loadedPlugin = this.loadPlugin(file2);
                            if (loadedPlugin != null) {
                                result.add(loadedPlugin);
                                loadedPlugins.add(loadedPlugin.getName());
                                loadedPlugins.addAll(loadedPlugin.getDescription().getProvides());
                            }
                            else {
                                this.server.getLogger().log(Level.SEVERE, "Could not load '" + file2.getPath());
                            }
                            break;
                        }
                        catch (final InvalidPluginException ex2) {
                            this.server.getLogger().log(Level.SEVERE, "Could not load '" + file2.getPath(), (Throwable)ex2);
                        }
                    }
                }
                if (!missingDependency) {
                    continue;
                }
                softDependencies.clear();
                dependencies.clear();
                final Iterator<File> failedPluginIterator = plugins.values().iterator();
                while (failedPluginIterator.hasNext()) {
                    final File file = failedPluginIterator.next();
                    failedPluginIterator.remove();
                    this.server.getLogger().log(Level.SEVERE, "Could not load '" + file.getPath() + "': circular dependency detected");
                }
            }
        }
        return result.toArray(new Plugin[result.size()]);
    }
    
    @Nullable
    @Override
    public synchronized Plugin loadPlugin(@NotNull final File file) throws InvalidPluginException, UnknownDependencyException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        try {
            return this.paperPluginManager.loadPlugin(file);
        }
        catch (final InvalidDescriptionException ignored) {
            return null;
        }
    }
    
    private void checkUpdate(@NotNull final File file) {
        if (this.updateDirectory == null || !this.updateDirectory.isDirectory()) {
            return;
        }
        final File updateFile = new File(this.updateDirectory, file.getName());
        if (updateFile.isFile() && FileUtil.copy(updateFile, file)) {
            updateFile.delete();
        }
    }
    
    @Nullable
    @Override
    public synchronized Plugin getPlugin(@NotNull final String name) {
        return this.paperPluginManager.getPlugin(name);
    }
    
    @NotNull
    @Override
    public synchronized Plugin[] getPlugins() {
        return this.paperPluginManager.getPlugins();
    }
    
    @Override
    public boolean isPluginEnabled(@NotNull final String name) {
        return this.paperPluginManager.isPluginEnabled(name);
    }
    
    @Override
    public boolean isPluginEnabled(@Nullable final Plugin plugin) {
        return this.paperPluginManager.isPluginEnabled(plugin);
    }
    
    @Override
    public void enablePlugin(@NotNull final Plugin plugin) {
        this.paperPluginManager.enablePlugin(plugin);
    }
    
    @Override
    public void disablePlugins() {
        this.paperPluginManager.disablePlugins();
    }
    
    @Override
    public void disablePlugin(@NotNull final Plugin plugin) {
        this.paperPluginManager.disablePlugin(plugin);
    }
    
    private void handlePluginException(final String msg, final Throwable ex, final Plugin plugin) {
        SentryContext.setPluginContext(plugin);
        this.server.getLogger().log(Level.SEVERE, msg, ex);
        SentryContext.removePluginContext();
        this.callEvent(new ServerExceptionEvent(new ServerPluginEnableDisableException(msg, ex, plugin)));
    }
    
    @Override
    public void clearPlugins() {
        this.paperPluginManager.clearPlugins();
    }
    
    @Override
    public void callEvent(@NotNull final Event event) {
        this.paperPluginManager.callEvent(event);
    }
    
    private void fireEvent(@NotNull final Event event) {
        final HandlerList handlers = event.getHandlers();
        final RegisteredListener[] registeredListeners;
        final RegisteredListener[] listeners = registeredListeners = handlers.getRegisteredListeners();
        for (int length = registeredListeners.length, i = 0; i < length; ++i) {
            final RegisteredListener registration = registeredListeners[i];
            if (registration.getPlugin().isEnabled()) {
                try {
                    registration.callEvent(event);
                }
                catch (final AuthorNagException ex) {
                    final Plugin plugin = registration.getPlugin();
                    if (plugin.isNaggable()) {
                        plugin.setNaggable(false);
                        this.server.getLogger().log(Level.SEVERE, String.format("Nag author(s): '%s' of '%s' about the following: %s", plugin.getDescription().getAuthors(), plugin.getDescription().getFullName(), ex.getMessage()));
                    }
                }
                catch (final Throwable ex2) {
                    SentryContext.setEventContext(event, registration);
                    final String msg = "Could not pass event " + event.getEventName() + " to " + registration.getPlugin().getDescription().getFullName();
                    this.server.getLogger().log(Level.SEVERE, msg, ex2);
                    SentryContext.removeEventContext();
                    if (!(event instanceof ServerExceptionEvent)) {
                        this.callEvent(new ServerExceptionEvent(new ServerEventException(msg, ex2, registration.getPlugin(), registration.getListener(), event)));
                    }
                }
            }
        }
    }
    
    @Override
    public void registerEvents(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        this.paperPluginManager.registerEvents(listener, plugin);
    }
    
    @Override
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull final EventExecutor executor, @NotNull final Plugin plugin) {
        this.registerEvent(event, listener, priority, executor, plugin, false);
    }
    
    @Override
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull final EventExecutor executor, @NotNull final Plugin plugin, final boolean ignoreCancelled) {
        Preconditions.checkArgument(listener != null, (Object)"Listener cannot be null");
        Preconditions.checkArgument(priority != null, (Object)"Priority cannot be null");
        Preconditions.checkArgument(executor != null, (Object)"Executor cannot be null");
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        this.paperPluginManager.registerEvent(event, listener, priority, executor, plugin, ignoreCancelled);
    }
    
    @NotNull
    private HandlerList getEventListeners(@NotNull final Class<? extends Event> type) {
        try {
            final Method method = this.getRegistrationClass(type).getDeclaredMethod("getHandlerList", (Class<?>[])new Class[0]);
            method.setAccessible(true);
            if (!Modifier.isStatic(method.getModifiers())) {
                throw new IllegalAccessException("getHandlerList must be static");
            }
            return (HandlerList)method.invoke(null, new Object[0]);
        }
        catch (final Exception e) {
            throw new IllegalPluginAccessException("Error while registering listener for event type " + type.toString() + ": " + e.toString());
        }
    }
    
    @NotNull
    private Class<? extends Event> getRegistrationClass(@NotNull final Class<? extends Event> clazz) {
        try {
            clazz.getDeclaredMethod("getHandlerList", (Class<?>[])new Class[0]);
            return clazz;
        }
        catch (final NoSuchMethodException e) {
            if (clazz.getSuperclass() != null && !clazz.getSuperclass().equals(Event.class) && Event.class.isAssignableFrom(clazz.getSuperclass())) {
                return this.getRegistrationClass(clazz.getSuperclass().asSubclass(Event.class));
            }
            throw new IllegalPluginAccessException("Unable to find handler list for event " + clazz.getName() + ". Static getHandlerList method required!");
        }
    }
    
    @Nullable
    @Override
    public Permission getPermission(@NotNull final String name) {
        return this.paperPluginManager.getPermission(name);
    }
    
    @Override
    public void addPermission(@NotNull final Permission perm) {
        this.paperPluginManager.addPermission(perm);
    }
    
    @Deprecated(since = "1.12")
    public void addPermission(@NotNull final Permission perm, final boolean dirty) {
        this.paperPluginManager.addPermission(perm);
    }
    
    @NotNull
    @Override
    public Set<Permission> getDefaultPermissions(final boolean op) {
        return this.paperPluginManager.getDefaultPermissions(op);
    }
    
    @Override
    public void removePermission(@NotNull final Permission perm) {
        this.paperPluginManager.removePermission(perm);
    }
    
    @Override
    public void removePermission(@NotNull final String name) {
        this.paperPluginManager.removePermission(name);
    }
    
    @Override
    public void recalculatePermissionDefaults(@NotNull final Permission perm) {
        this.paperPluginManager.recalculatePermissionDefaults(perm);
    }
    
    private void calculatePermissionDefault(@NotNull final Permission perm, final boolean dirty) {
        if (perm.getDefault() == PermissionDefault.OP || perm.getDefault() == PermissionDefault.TRUE) {
            this.defaultPerms.get(true).add(perm);
            if (dirty) {
                this.dirtyPermissibles(true);
            }
        }
        if (perm.getDefault() == PermissionDefault.NOT_OP || perm.getDefault() == PermissionDefault.TRUE) {
            this.defaultPerms.get(false).add(perm);
            if (dirty) {
                this.dirtyPermissibles(false);
            }
        }
    }
    
    @Deprecated(since = "1.12")
    public void dirtyPermissibles() {
        this.dirtyPermissibles(true);
        this.dirtyPermissibles(false);
    }
    
    private void dirtyPermissibles(final boolean op) {
        final Set<Permissible> permissibles = this.getDefaultPermSubscriptions(op);
        for (final Permissible p : permissibles) {
            p.recalculatePermissions();
        }
    }
    
    @Override
    public void subscribeToPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        this.paperPluginManager.subscribeToPermission(permission, permissible);
    }
    
    @Override
    public void unsubscribeFromPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        this.paperPluginManager.unsubscribeFromPermission(permission, permissible);
    }
    
    @NotNull
    @Override
    public Set<Permissible> getPermissionSubscriptions(@NotNull final String permission) {
        return this.paperPluginManager.getPermissionSubscriptions(permission);
    }
    
    @Override
    public void subscribeToDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        this.paperPluginManager.subscribeToDefaultPerms(op, permissible);
    }
    
    @Override
    public void unsubscribeFromDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        this.paperPluginManager.unsubscribeFromDefaultPerms(op, permissible);
    }
    
    @NotNull
    @Override
    public Set<Permissible> getDefaultPermSubscriptions(final boolean op) {
        return this.paperPluginManager.getDefaultPermSubscriptions(op);
    }
    
    @NotNull
    @Override
    public Set<Permission> getPermissions() {
        return this.paperPluginManager.getPermissions();
    }
    
    public boolean isTransitiveDepend(@NotNull final PluginDescriptionFile plugin, @NotNull final PluginDescriptionFile depend) {
        Preconditions.checkArgument(plugin != null, (Object)"plugin");
        Preconditions.checkArgument(depend != null, (Object)"depend");
        if (this.dependencyGraph.nodes().contains(plugin.getName())) {
            final Set<String> reachableNodes = Graphs.reachableNodes(this.dependencyGraph, plugin.getName());
            if (reachableNodes.contains(depend.getName())) {
                return true;
            }
            for (final String provided : depend.getProvides()) {
                if (reachableNodes.contains(provided)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    public boolean useTimings() {
        return this.paperPluginManager.useTimings();
    }
    
    @Deprecated(forRemoval = true)
    public void useTimings(final boolean use) {
        Timings.setTimingsEnabled(use);
    }
    
    @Override
    public void clearPermissions() {
        this.paperPluginManager.clearPermissions();
    }
    
    @Override
    public boolean isTransitiveDependency(final PluginMeta pluginMeta, final PluginMeta dependencyConfig) {
        return this.paperPluginManager.isTransitiveDependency(pluginMeta, dependencyConfig);
    }
    
    @Override
    public void overridePermissionManager(@NotNull final Plugin plugin, @Nullable final PermissionManager permissionManager) {
        this.paperPluginManager.overridePermissionManager(plugin, permissionManager);
    }
    
    @Override
    public void addPermissions(@NotNull final List<Permission> perm) {
        this.paperPluginManager.addPermissions(perm);
    }
}
