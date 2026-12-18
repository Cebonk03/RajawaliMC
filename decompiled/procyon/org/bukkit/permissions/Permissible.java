// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import net.kyori.adventure.util.TriState;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface Permissible extends ServerOperator
{
    boolean isPermissionSet(@NotNull final String p0);
    
    boolean isPermissionSet(@NotNull final Permission p0);
    
    boolean hasPermission(@NotNull final String p0);
    
    boolean hasPermission(@NotNull final Permission p0);
    
    @NotNull
    PermissionAttachment addAttachment(@NotNull final Plugin p0, @NotNull final String p1, final boolean p2);
    
    @NotNull
    PermissionAttachment addAttachment(@NotNull final Plugin p0);
    
    @Nullable
    PermissionAttachment addAttachment(@NotNull final Plugin p0, @NotNull final String p1, final boolean p2, final int p3);
    
    @Nullable
    PermissionAttachment addAttachment(@NotNull final Plugin p0, final int p1);
    
    void removeAttachment(@NotNull final PermissionAttachment p0);
    
    void recalculatePermissions();
    
    @NotNull
    Set<PermissionAttachmentInfo> getEffectivePermissions();
    
    default TriState permissionValue(@NotNull final Permission permission) {
        if (this.isPermissionSet(permission)) {
            return TriState.byBoolean(this.hasPermission(permission));
        }
        return TriState.NOT_SET;
    }
    
    default TriState permissionValue(@NotNull final String permission) {
        if (this.isPermissionSet(permission)) {
            return TriState.byBoolean(this.hasPermission(permission));
        }
        return TriState.NOT_SET;
    }
}
