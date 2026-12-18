// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public class PermissionAttachmentInfo
{
    private final Permissible permissible;
    private final String permission;
    private final PermissionAttachment attachment;
    private final boolean value;
    
    public PermissionAttachmentInfo(@NotNull final Permissible permissible, @NotNull final String permission, @Nullable final PermissionAttachment attachment, final boolean value) {
        if (permissible == null) {
            throw new IllegalArgumentException("Permissible may not be null");
        }
        if (permission == null) {
            throw new IllegalArgumentException("Permission may not be null");
        }
        this.permissible = permissible;
        this.permission = permission;
        this.attachment = attachment;
        this.value = value;
    }
    
    @NotNull
    public Permissible getPermissible() {
        return this.permissible;
    }
    
    @NotNull
    public String getPermission() {
        return this.permission;
    }
    
    @Nullable
    public PermissionAttachment getAttachment() {
        return this.attachment;
    }
    
    public boolean getValue() {
        return this.value;
    }
}
