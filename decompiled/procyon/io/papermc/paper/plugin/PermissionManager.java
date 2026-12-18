// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin;

import java.util.List;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface PermissionManager
{
    Permission getPermission(final String p0);
    
    void addPermission(final Permission p0);
    
    void removePermission(final Permission p0);
    
    void removePermission(final String p0);
    
    Set<Permission> getDefaultPermissions(final boolean p0);
    
    void recalculatePermissionDefaults(final Permission p0);
    
    void subscribeToPermission(final String p0, final Permissible p1);
    
    void unsubscribeFromPermission(final String p0, final Permissible p1);
    
    Set<Permissible> getPermissionSubscriptions(final String p0);
    
    void subscribeToDefaultPerms(final boolean p0, final Permissible p1);
    
    void unsubscribeFromDefaultPerms(final boolean p0, final Permissible p1);
    
    Set<Permissible> getDefaultPermSubscriptions(final boolean p0);
    
    Set<Permission> getPermissions();
    
    void addPermissions(final List<Permission> p0);
    
    void clearPermissions();
}
