// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import java.util.LinkedHashMap;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import java.util.Map;

public class PermissionAttachment
{
    private PermissionRemovedExecutor removed;
    private final Map<String, Boolean> permissions;
    private final Permissible permissible;
    private final Plugin plugin;
    
    public PermissionAttachment(@NotNull final Plugin plugin, @NotNull final Permissible permissible) {
        this.permissions = new LinkedHashMap<String, Boolean>();
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalArgumentException("Plugin " + plugin.getDescription().getFullName() + " is disabled");
        }
        this.permissible = permissible;
        this.plugin = plugin;
    }
    
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
    
    public void setRemovalCallback(@Nullable final PermissionRemovedExecutor ex) {
        this.removed = ex;
    }
    
    @Nullable
    public PermissionRemovedExecutor getRemovalCallback() {
        return this.removed;
    }
    
    @NotNull
    public Permissible getPermissible() {
        return this.permissible;
    }
    
    @NotNull
    public Map<String, Boolean> getPermissions() {
        return new LinkedHashMap<String, Boolean>(this.permissions);
    }
    
    public void setPermission(@NotNull final String name, final boolean value) {
        this.permissions.put(name.toLowerCase(Locale.ROOT), value);
        this.permissible.recalculatePermissions();
    }
    
    public void setPermission(@NotNull final Permission perm, final boolean value) {
        this.setPermission(perm.getName(), value);
    }
    
    public void unsetPermission(@NotNull final String name) {
        this.permissions.remove(name.toLowerCase(Locale.ROOT));
        this.permissible.recalculatePermissions();
    }
    
    public void unsetPermission(@NotNull final Permission perm) {
        this.unsetPermission(perm.getName());
    }
    
    public boolean remove() {
        try {
            this.permissible.removeAttachment(this);
            return true;
        }
        catch (final IllegalArgumentException ex) {
            return false;
        }
    }
}
