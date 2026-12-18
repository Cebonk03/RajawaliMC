// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import com.google.common.graph.MutableGraph;
import org.bukkit.plugin.PluginLoader;
import co.aikar.timings.Timings;
import java.util.List;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import java.io.File;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.command.CommandMap;
import org.bukkit.Server;
import io.papermc.paper.plugin.PermissionManager;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import org.bukkit.plugin.PluginManager;

public class PaperPluginManagerImpl implements PluginManager, DependencyContext
{
    final PaperPluginInstanceManager instanceManager;
    final PaperEventManager paperEventManager;
    PermissionManager permissionManager;
    
    public PaperPluginManagerImpl(final Server server, final CommandMap commandMap, @Nullable final SimplePluginManager permissionManager) {
        this.instanceManager = new PaperPluginInstanceManager(this, commandMap, server);
        this.paperEventManager = new PaperEventManager(server);
        if (permissionManager == null) {
            this.permissionManager = new NormalPaperPermissionManager();
        }
        else {
            this.permissionManager = new StupidSPMPermissionManagerWrapper(permissionManager);
        }
    }
    
    public static PaperPluginManagerImpl getInstance() {
        return ((CraftServer)Bukkit.getServer()).paperPluginManager;
    }
    
    @Nullable
    @Override
    public Plugin getPlugin(@NotNull final String name) {
        return this.instanceManager.getPlugin(name);
    }
    
    @NotNull
    @Override
    public Plugin[] getPlugins() {
        return this.instanceManager.getPlugins();
    }
    
    @Override
    public boolean isPluginEnabled(@NotNull final String name) {
        return this.instanceManager.isPluginEnabled(name);
    }
    
    @Override
    public boolean isPluginEnabled(@Nullable final Plugin plugin) {
        return this.instanceManager.isPluginEnabled(plugin);
    }
    
    public void loadPlugin(final Plugin plugin) {
        this.instanceManager.loadPlugin(plugin);
    }
    
    @Nullable
    @Override
    public Plugin loadPlugin(@NotNull final File file) throws InvalidPluginException, InvalidDescriptionException, UnknownDependencyException {
        return this.instanceManager.loadPlugin(file.toPath());
    }
    
    @NotNull
    @Override
    public Plugin[] loadPlugins(@NotNull final File directory) {
        return this.instanceManager.loadPlugins(directory.toPath());
    }
    
    @NotNull
    @Override
    public Plugin[] loadPlugins(@NotNull final File[] files) {
        return this.instanceManager.loadPlugins(files);
    }
    
    @Override
    public void disablePlugins() {
        this.instanceManager.disablePlugins();
    }
    
    @Override
    public synchronized void clearPlugins() {
        this.instanceManager.clearPlugins();
        this.permissionManager.clearPermissions();
        this.paperEventManager.clearEvents();
    }
    
    @Override
    public void enablePlugin(@NotNull final Plugin plugin) {
        this.instanceManager.enablePlugin(plugin);
    }
    
    @Override
    public void disablePlugin(@NotNull final Plugin plugin) {
        this.instanceManager.disablePlugin(plugin);
    }
    
    @Override
    public boolean isTransitiveDependency(final PluginMeta pluginMeta, final PluginMeta dependencyConfig) {
        return this.instanceManager.isTransitiveDepend(pluginMeta, dependencyConfig);
    }
    
    @Override
    public boolean hasDependency(final String pluginIdentifier) {
        return this.instanceManager.hasDependency(pluginIdentifier);
    }
    
    @Override
    public void callEvent(@NotNull final Event event) throws IllegalStateException {
        this.paperEventManager.callEvent(event);
    }
    
    @Override
    public void registerEvents(@NotNull final Listener listener, @NotNull final Plugin plugin) {
        this.paperEventManager.registerEvents(listener, plugin);
    }
    
    @Override
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull final EventExecutor executor, @NotNull final Plugin plugin) {
        this.paperEventManager.registerEvent(event, listener, priority, executor, plugin);
    }
    
    @Override
    public void registerEvent(@NotNull final Class<? extends Event> event, @NotNull final Listener listener, @NotNull final EventPriority priority, @NotNull final EventExecutor executor, @NotNull final Plugin plugin, final boolean ignoreCancelled) {
        this.paperEventManager.registerEvent(event, listener, priority, executor, plugin, ignoreCancelled);
    }
    
    @Nullable
    @Override
    public Permission getPermission(@NotNull final String name) {
        return this.permissionManager.getPermission(name);
    }
    
    @Override
    public void addPermission(@NotNull final Permission perm) {
        this.permissionManager.addPermission(perm);
    }
    
    @Override
    public void removePermission(@NotNull final Permission perm) {
        this.permissionManager.removePermission(perm);
    }
    
    @Override
    public void removePermission(@NotNull final String name) {
        this.permissionManager.removePermission(name);
    }
    
    @NotNull
    @Override
    public Set<Permission> getDefaultPermissions(final boolean op) {
        return this.permissionManager.getDefaultPermissions(op);
    }
    
    @Override
    public void recalculatePermissionDefaults(@NotNull final Permission perm) {
        this.permissionManager.recalculatePermissionDefaults(perm);
    }
    
    @Override
    public void subscribeToPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        this.permissionManager.subscribeToPermission(permission, permissible);
    }
    
    @Override
    public void unsubscribeFromPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        this.permissionManager.unsubscribeFromPermission(permission, permissible);
    }
    
    @NotNull
    @Override
    public Set<Permissible> getPermissionSubscriptions(@NotNull final String permission) {
        return this.permissionManager.getPermissionSubscriptions(permission);
    }
    
    @Override
    public void subscribeToDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        this.permissionManager.subscribeToDefaultPerms(op, permissible);
    }
    
    @Override
    public void unsubscribeFromDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        this.permissionManager.unsubscribeFromDefaultPerms(op, permissible);
    }
    
    @NotNull
    @Override
    public Set<Permissible> getDefaultPermSubscriptions(final boolean op) {
        return this.permissionManager.getDefaultPermSubscriptions(op);
    }
    
    @NotNull
    @Override
    public Set<Permission> getPermissions() {
        return this.permissionManager.getPermissions();
    }
    
    @Override
    public void addPermissions(@NotNull final List<Permission> perm) {
        this.permissionManager.addPermissions(perm);
    }
    
    @Override
    public void clearPermissions() {
        this.permissionManager.clearPermissions();
    }
    
    @Override
    public void overridePermissionManager(@NotNull final Plugin plugin, @Nullable final PermissionManager permissionManager) {
        this.permissionManager = permissionManager;
    }
    
    @Override
    public boolean useTimings() {
        return Timings.isTimingsEnabled();
    }
    
    @Override
    public void registerInterface(@NotNull final Class<? extends PluginLoader> loader) throws IllegalArgumentException {
        throw new UnsupportedOperationException();
    }
    
    public MutableGraph<String> getInstanceManagerGraph() {
        return this.instanceManager.getDependencyGraph();
    }
}
