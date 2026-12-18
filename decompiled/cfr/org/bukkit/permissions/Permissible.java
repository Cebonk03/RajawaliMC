/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.permissions;

import java.util.Set;
import net.kyori.adventure.util.TriState;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.permissions.ServerOperator;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Permissible
extends ServerOperator {
    public boolean isPermissionSet(@NotNull String var1);

    public boolean isPermissionSet(@NotNull Permission var1);

    public boolean hasPermission(@NotNull String var1);

    public boolean hasPermission(@NotNull Permission var1);

    @NotNull
    public PermissionAttachment addAttachment(@NotNull Plugin var1, @NotNull String var2, boolean var3);

    @NotNull
    public PermissionAttachment addAttachment(@NotNull Plugin var1);

    @Nullable
    public PermissionAttachment addAttachment(@NotNull Plugin var1, @NotNull String var2, boolean var3, int var4);

    @Nullable
    public PermissionAttachment addAttachment(@NotNull Plugin var1, int var2);

    public void removeAttachment(@NotNull PermissionAttachment var1);

    public void recalculatePermissions();

    @NotNull
    public Set<PermissionAttachmentInfo> getEffectivePermissions();

    default public @NotNull TriState permissionValue(@NotNull Permission permission) {
        if (this.isPermissionSet(permission)) {
            return TriState.byBoolean(this.hasPermission(permission));
        }
        return TriState.NOT_SET;
    }

    default public @NotNull TriState permissionValue(@NotNull String permission) {
        if (this.isPermissionSet(permission)) {
            return TriState.byBoolean(this.hasPermission(permission));
        }
        return TriState.NOT_SET;
    }
}

