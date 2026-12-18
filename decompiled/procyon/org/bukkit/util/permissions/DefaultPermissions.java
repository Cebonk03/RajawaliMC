// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util.permissions;

import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.bukkit.permissions.Permission;

public final class DefaultPermissions
{
    private static final String ROOT = "craftbukkit";
    private static final String LEGACY_PREFIX = "craft";
    
    private DefaultPermissions() {
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final Permission perm) {
        return registerPermission(perm, true);
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final Permission perm, final boolean withLegacy) {
        Permission result = perm;
        try {
            Bukkit.getPluginManager().addPermission(perm);
        }
        catch (final IllegalArgumentException ex) {
            result = Bukkit.getPluginManager().getPermission(perm.getName());
            assert result != null;
        }
        if (withLegacy) {
            final Permission legacy = new Permission("craft" + result.getName(), result.getDescription(), PermissionDefault.FALSE);
            legacy.getChildren().put(result.getName(), true);
            registerPermission(perm, false);
        }
        return result;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final Permission perm, @NotNull final Permission parent) {
        parent.getChildren().put(perm.getName(), true);
        return registerPermission(perm);
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc) {
        final Permission perm = registerPermission(new Permission(name, desc));
        return perm;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc, @NotNull final Permission parent) {
        final Permission perm = registerPermission(name, desc);
        parent.getChildren().put(perm.getName(), true);
        return perm;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc, @Nullable final PermissionDefault def) {
        final Permission perm = registerPermission(new Permission(name, desc, def));
        return perm;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc, @Nullable final PermissionDefault def, @NotNull final Permission parent) {
        final Permission perm = registerPermission(name, desc, def);
        parent.getChildren().put(perm.getName(), true);
        return perm;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc, @Nullable final PermissionDefault def, @Nullable final Map<String, Boolean> children) {
        final Permission perm = registerPermission(new Permission(name, desc, def, children));
        return perm;
    }
    
    @NotNull
    public static Permission registerPermission(@NotNull final String name, @Nullable final String desc, @Nullable final PermissionDefault def, @Nullable final Map<String, Boolean> children, @NotNull final Permission parent) {
        final Permission perm = registerPermission(name, desc, def, children);
        parent.getChildren().put(perm.getName(), true);
        return perm;
    }
    
    public static void registerCorePermissions() {
        final Permission parent = registerPermission("craftbukkit", "Gives the user the ability to use all CraftBukkit utilities and commands");
        CommandPermissions.registerPermissions(parent);
        BroadcastPermissions.registerPermissions(parent);
        parent.recalculatePermissibles();
    }
}
