// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import java.util.Collection;
import java.util.HashSet;
import java.util.logging.Level;
import java.util.Iterator;
import java.util.Set;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import java.util.HashMap;
import java.util.LinkedList;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.List;

public class PermissibleBase implements Permissible
{
    private final ServerOperator opable;
    private final Permissible parent;
    private final List<PermissionAttachment> attachments;
    private final Map<String, PermissionAttachmentInfo> permissions;
    
    public PermissibleBase(@Nullable final ServerOperator opable) {
        this.attachments = new LinkedList<PermissionAttachment>();
        this.permissions = new HashMap<String, PermissionAttachmentInfo>();
        this.opable = opable;
        this.parent = ((opable instanceof Permissible) ? ((Permissible)opable) : this);
        this.recalculatePermissions();
    }
    
    @Override
    public boolean isOp() {
        return this.opable != null && this.opable.isOp();
    }
    
    @Override
    public void setOp(final boolean value) {
        if (this.opable == null) {
            throw new UnsupportedOperationException("Cannot change op value as no ServerOperator is set");
        }
        this.opable.setOp(value);
    }
    
    @Override
    public boolean isPermissionSet(@NotNull final String name) {
        if (name == null) {
            throw new IllegalArgumentException("Permission name cannot be null");
        }
        return this.permissions.containsKey(name.toLowerCase(Locale.ROOT));
    }
    
    @Override
    public boolean isPermissionSet(@NotNull final Permission perm) {
        if (perm == null) {
            throw new IllegalArgumentException("Permission cannot be null");
        }
        return this.isPermissionSet(perm.getName());
    }
    
    @Override
    public boolean hasPermission(@NotNull final String inName) {
        if (inName == null) {
            throw new IllegalArgumentException("Permission name cannot be null");
        }
        final String name = inName.toLowerCase(Locale.ROOT);
        final PermissionAttachmentInfo info = this.permissions.get(name);
        if (info != null) {
            return info.getValue();
        }
        final Permission perm = Bukkit.getServer().getPluginManager().getPermission(name);
        if (perm != null) {
            return perm.getDefault().getValue(this.isOp());
        }
        return Permission.DEFAULT_PERMISSION.getValue(this.isOp());
    }
    
    @Override
    public boolean hasPermission(@NotNull final Permission perm) {
        if (perm == null) {
            throw new IllegalArgumentException("Permission cannot be null");
        }
        final String name = perm.getName().toLowerCase(Locale.ROOT);
        final PermissionAttachmentInfo info = this.permissions.get(name);
        if (info != null) {
            return info.getValue();
        }
        return perm.getDefault().getValue(this.isOp());
    }
    
    @NotNull
    @Override
    public synchronized PermissionAttachment addAttachment(@NotNull final Plugin plugin, @NotNull final String name, final boolean value) {
        if (name == null) {
            throw new IllegalArgumentException("Permission name cannot be null");
        }
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalArgumentException("Plugin " + plugin.getDescription().getFullName() + " is disabled");
        }
        final PermissionAttachment result = this.addAttachment(plugin);
        result.setPermission(name, value);
        this.recalculatePermissions();
        return result;
    }
    
    @NotNull
    @Override
    public synchronized PermissionAttachment addAttachment(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalArgumentException("Plugin " + plugin.getDescription().getFullName() + " is disabled");
        }
        final PermissionAttachment result = new PermissionAttachment(plugin, this.parent);
        this.attachments.add(result);
        this.recalculatePermissions();
        return result;
    }
    
    @Override
    public synchronized void removeAttachment(@NotNull final PermissionAttachment attachment) {
        if (attachment == null) {
            throw new IllegalArgumentException("Attachment cannot be null");
        }
        if (this.attachments.remove(attachment)) {
            final PermissionRemovedExecutor ex = attachment.getRemovalCallback();
            if (ex != null) {
                ex.attachmentRemoved(attachment);
            }
            this.recalculatePermissions();
            return;
        }
        throw new IllegalArgumentException("Given attachment is not part of Permissible object " + String.valueOf(this.parent));
    }
    
    @Override
    public synchronized void recalculatePermissions() {
        this.clearPermissions();
        final Set<Permission> defaults = Bukkit.getServer().getPluginManager().getDefaultPermissions(this.isOp());
        Bukkit.getServer().getPluginManager().subscribeToDefaultPerms(this.isOp(), this.parent);
        for (final Permission perm : defaults) {
            final String name = perm.getName().toLowerCase(Locale.ROOT);
            this.permissions.put(name, new PermissionAttachmentInfo(this.parent, name, null, true));
            Bukkit.getServer().getPluginManager().subscribeToPermission(name, this.parent);
            this.calculateChildPermissions(perm.getChildren(), false, null);
        }
        for (final PermissionAttachment attachment : this.attachments) {
            this.calculateChildPermissions(attachment.getPermissions(), false, attachment);
        }
    }
    
    public synchronized void clearPermissions() {
        final Set<String> perms = this.permissions.keySet();
        for (final String name : perms) {
            Bukkit.getServer().getPluginManager().unsubscribeFromPermission(name, this.parent);
        }
        Bukkit.getServer().getPluginManager().unsubscribeFromDefaultPerms(false, this.parent);
        Bukkit.getServer().getPluginManager().unsubscribeFromDefaultPerms(true, this.parent);
        this.permissions.clear();
    }
    
    private void calculateChildPermissions(@NotNull final Map<String, Boolean> children, final boolean invert, @Nullable final PermissionAttachment attachment) {
        for (final Map.Entry<String, Boolean> entry : children.entrySet()) {
            final String name = entry.getKey();
            final Permission perm = Bukkit.getServer().getPluginManager().getPermission(name);
            final boolean value = entry.getValue() ^ invert;
            final String lname = name.toLowerCase(Locale.ROOT);
            this.permissions.put(lname, new PermissionAttachmentInfo(this.parent, lname, attachment, value));
            Bukkit.getServer().getPluginManager().subscribeToPermission(name, this.parent);
            if (perm != null) {
                this.calculateChildPermissions(perm.getChildren(), !value, attachment);
            }
        }
    }
    
    @Nullable
    @Override
    public synchronized PermissionAttachment addAttachment(@NotNull final Plugin plugin, @NotNull final String name, final boolean value, final int ticks) {
        if (name == null) {
            throw new IllegalArgumentException("Permission name cannot be null");
        }
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalArgumentException("Plugin " + plugin.getDescription().getFullName() + " is disabled");
        }
        final PermissionAttachment result = this.addAttachment(plugin, ticks);
        if (result != null) {
            result.setPermission(name, value);
        }
        return result;
    }
    
    @Nullable
    @Override
    public synchronized PermissionAttachment addAttachment(@NotNull final Plugin plugin, final int ticks) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalArgumentException("Plugin " + plugin.getDescription().getFullName() + " is disabled");
        }
        final PermissionAttachment result = this.addAttachment(plugin);
        if (Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new RemoveAttachmentRunnable(result), ticks) == -1) {
            Bukkit.getServer().getLogger().log(Level.WARNING, "Could not add PermissionAttachment to " + String.valueOf(this.parent) + " for plugin " + plugin.getDescription().getFullName() + ": Scheduler returned -1");
            result.remove();
            return null;
        }
        return result;
    }
    
    @NotNull
    @Override
    public synchronized Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return new HashSet<PermissionAttachmentInfo>(this.permissions.values());
    }
    
    private static class RemoveAttachmentRunnable implements Runnable
    {
        private final PermissionAttachment attachment;
        
        public RemoveAttachmentRunnable(@NotNull final PermissionAttachment attachment) {
            this.attachment = attachment;
        }
        
        @Override
        public void run() {
            this.attachment.remove();
        }
    }
}
