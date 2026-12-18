/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin;

import java.util.List;
import java.util.Set;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
public interface PermissionManager {
    public @Nullable Permission getPermission(String var1);

    public void addPermission(Permission var1);

    public void removePermission(Permission var1);

    public void removePermission(String var1);

    public Set<Permission> getDefaultPermissions(boolean var1);

    public void recalculatePermissionDefaults(Permission var1);

    public void subscribeToPermission(String var1, Permissible var2);

    public void unsubscribeFromPermission(String var1, Permissible var2);

    public Set<Permissible> getPermissionSubscriptions(String var1);

    public void subscribeToDefaultPerms(boolean var1, Permissible var2);

    public void unsubscribeFromDefaultPerms(boolean var1, Permissible var2);

    public Set<Permissible> getDefaultPermSubscriptions(boolean var1);

    public Set<Permission> getPermissions();

    public void addPermissions(List<Permission> var1);

    public void clearPermissions();
}

