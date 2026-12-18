// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event;
import java.io.File;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.PermissionManager;

public interface PluginManager extends PermissionManager
{
    @Deprecated(forRemoval = true)
    void registerInterface(@NotNull final Class<? extends PluginLoader> p0) throws IllegalArgumentException;
    
    @Nullable
    Plugin getPlugin(@NotNull final String p0);
    
    @NotNull
    Plugin[] getPlugins();
    
    boolean isPluginEnabled(@NotNull final String p0);
    
    @Contract("null -> false")
    boolean isPluginEnabled(@Nullable final Plugin p0);
    
    @Nullable
    Plugin loadPlugin(@NotNull final File p0) throws InvalidPluginException, InvalidDescriptionException, UnknownDependencyException;
    
    @NotNull
    Plugin[] loadPlugins(@NotNull final File p0);
    
    @NotNull
    Plugin[] loadPlugins(@NotNull final File[] p0);
    
    void disablePlugins();
    
    void clearPlugins();
    
    void callEvent(@NotNull final Event p0) throws IllegalStateException;
    
    void registerEvents(@NotNull final Listener p0, @NotNull final Plugin p1);
    
    void registerEvent(@NotNull final Class<? extends Event> p0, @NotNull final Listener p1, @NotNull final EventPriority p2, @NotNull final EventExecutor p3, @NotNull final Plugin p4);
    
    void registerEvent(@NotNull final Class<? extends Event> p0, @NotNull final Listener p1, @NotNull final EventPriority p2, @NotNull final EventExecutor p3, @NotNull final Plugin p4, final boolean p5);
    
    void enablePlugin(@NotNull final Plugin p0);
    
    void disablePlugin(@NotNull final Plugin p0);
    
    @Nullable
    Permission getPermission(@NotNull final String p0);
    
    void addPermission(@NotNull final Permission p0);
    
    void removePermission(@NotNull final Permission p0);
    
    void removePermission(@NotNull final String p0);
    
    @NotNull
    Set<Permission> getDefaultPermissions(final boolean p0);
    
    void recalculatePermissionDefaults(@NotNull final Permission p0);
    
    void subscribeToPermission(@NotNull final String p0, @NotNull final Permissible p1);
    
    void unsubscribeFromPermission(@NotNull final String p0, @NotNull final Permissible p1);
    
    @NotNull
    Set<Permissible> getPermissionSubscriptions(@NotNull final String p0);
    
    void subscribeToDefaultPerms(final boolean p0, @NotNull final Permissible p1);
    
    void unsubscribeFromDefaultPerms(final boolean p0, @NotNull final Permissible p1);
    
    @NotNull
    Set<Permissible> getDefaultPermSubscriptions(final boolean p0);
    
    @NotNull
    Set<Permission> getPermissions();
    
    boolean useTimings();
    
    @ApiStatus.Internal
    boolean isTransitiveDependency(final PluginMeta p0, final PluginMeta p1);
    
    @ApiStatus.Experimental
    void overridePermissionManager(@NotNull final Plugin p0, @Nullable final PermissionManager p1);
}
