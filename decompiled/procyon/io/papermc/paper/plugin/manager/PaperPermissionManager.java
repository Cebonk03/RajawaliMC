// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import java.util.HashSet;
import java.util.WeakHashMap;
import org.bukkit.permissions.PermissionDefault;
import com.google.common.collect.ImmutableSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import java.util.Map;
import io.papermc.paper.plugin.PermissionManager;

abstract class PaperPermissionManager implements PermissionManager
{
    public abstract Map<String, Permission> permissions();
    
    public abstract Map<Boolean, Set<Permission>> defaultPerms();
    
    public abstract Map<String, Map<Permissible, Boolean>> permSubs();
    
    public abstract Map<Boolean, Map<Permissible, Boolean>> defSubs();
    
    @Nullable
    @Override
    public Permission getPermission(@NotNull final String name) {
        return this.permissions().get(name.toLowerCase(Locale.ENGLISH));
    }
    
    @Override
    public void addPermission(@NotNull final Permission perm) {
        this.addPermission(perm, true);
    }
    
    @Override
    public void addPermissions(@NotNull final List<Permission> permissions) {
        for (final Permission permission : permissions) {
            this.addPermission(permission, false);
        }
        this.dirtyPermissibles();
    }
    
    private void addPermission(@NotNull final Permission perm, final boolean dirty) {
        final String name = perm.getName().toLowerCase(Locale.ENGLISH);
        if (this.permissions().containsKey(name)) {
            throw new IllegalArgumentException("The permission " + name + " is already defined!");
        }
        this.permissions().put(name, perm);
        this.calculatePermissionDefault(perm, dirty);
    }
    
    @NotNull
    @Override
    public Set<Permission> getDefaultPermissions(final boolean op) {
        return (Set<Permission>)ImmutableSet.copyOf((Collection<?>)this.defaultPerms().get(op));
    }
    
    @Override
    public void removePermission(@NotNull final Permission perm) {
        this.removePermission(perm.getName());
    }
    
    @Override
    public void removePermission(@NotNull final String name) {
        this.permissions().remove(name.toLowerCase(Locale.ENGLISH));
    }
    
    @Override
    public void recalculatePermissionDefaults(@NotNull final Permission perm) {
        if (perm != null && this.permissions().containsKey(perm.getName().toLowerCase(Locale.ROOT))) {
            this.defaultPerms().get(true).remove(perm);
            this.defaultPerms().get(false).remove(perm);
            this.calculatePermissionDefault(perm, true);
        }
    }
    
    private void calculatePermissionDefault(@NotNull final Permission perm, final boolean dirty) {
        if (perm.getDefault() == PermissionDefault.OP || perm.getDefault() == PermissionDefault.TRUE) {
            this.defaultPerms().get(true).add(perm);
            if (dirty) {
                this.dirtyPermissibles(true);
            }
        }
        if (perm.getDefault() == PermissionDefault.NOT_OP || perm.getDefault() == PermissionDefault.TRUE) {
            this.defaultPerms().get(false).add(perm);
            if (dirty) {
                this.dirtyPermissibles(false);
            }
        }
    }
    
    @Override
    public void subscribeToPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        final String name = permission.toLowerCase(Locale.ENGLISH);
        final Map<Permissible, Boolean> map = this.permSubs().computeIfAbsent(name, k -> new WeakHashMap());
        map.put(permissible, true);
    }
    
    @Override
    public void unsubscribeFromPermission(@NotNull final String permission, @NotNull final Permissible permissible) {
        final String name = permission.toLowerCase(Locale.ENGLISH);
        final Map<Permissible, Boolean> map = this.permSubs().get(name);
        if (map != null) {
            map.remove(permissible);
            if (map.isEmpty()) {
                this.permSubs().remove(name);
            }
        }
    }
    
    @NotNull
    @Override
    public Set<Permissible> getPermissionSubscriptions(@NotNull final String permission) {
        final String name = permission.toLowerCase(Locale.ENGLISH);
        final Map<Permissible, Boolean> map = this.permSubs().get(name);
        if (map == null) {
            return (Set<Permissible>)ImmutableSet.of();
        }
        return (Set<Permissible>)ImmutableSet.copyOf((Collection<?>)map.keySet());
    }
    
    @Override
    public void subscribeToDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        final Map<Permissible, Boolean> map = this.defSubs().computeIfAbsent(Boolean.valueOf(op), k -> new WeakHashMap());
        map.put(permissible, true);
    }
    
    @Override
    public void unsubscribeFromDefaultPerms(final boolean op, @NotNull final Permissible permissible) {
        final Map<Permissible, Boolean> map = this.defSubs().get(op);
        if (map != null) {
            map.remove(permissible);
            if (map.isEmpty()) {
                this.defSubs().remove(op);
            }
        }
    }
    
    @NotNull
    @Override
    public Set<Permissible> getDefaultPermSubscriptions(final boolean op) {
        final Map<Permissible, Boolean> map = this.defSubs().get(op);
        if (map == null) {
            return (Set<Permissible>)ImmutableSet.of();
        }
        return (Set<Permissible>)ImmutableSet.copyOf((Collection<?>)map.keySet());
    }
    
    @NotNull
    @Override
    public Set<Permission> getPermissions() {
        return new HashSet<Permission>(this.permissions().values());
    }
    
    @Override
    public void clearPermissions() {
        this.permissions().clear();
        this.defaultPerms().get(true).clear();
        this.defaultPerms().get(false).clear();
    }
    
    void dirtyPermissibles(final boolean op) {
        final Set<Permissible> permissibles = this.getDefaultPermSubscriptions(op);
        for (final Permissible p : permissibles) {
            p.recalculatePermissions();
        }
    }
    
    void dirtyPermissibles() {
        this.dirtyPermissibles(true);
        this.dirtyPermissibles(false);
    }
}
