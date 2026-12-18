// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.bukkit.permissions.PermissionAttachmentInfo;
import java.util.Set;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.bukkit.permissions.Permission;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public interface MessageCommandSender extends CommandSender
{
    default void sendMessage(@NotNull final String[] messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    default void sendMessage(@Nullable final UUID sender, @NotNull final String message) {
        this.sendMessage(message);
    }
    
    default void sendMessage(@Nullable final UUID sender, @NotNull final String[] messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    @NotNull
    default Server getServer() {
        return Bukkit.getServer();
    }
    
    default Component name() {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default String getName() {
        throw new UnsupportedOperationException();
    }
    
    default boolean isOp() {
        throw new UnsupportedOperationException();
    }
    
    default void setOp(final boolean value) {
        throw new UnsupportedOperationException();
    }
    
    default boolean isPermissionSet(@NotNull final String name) {
        throw new UnsupportedOperationException();
    }
    
    default boolean isPermissionSet(@NotNull final Permission perm) {
        throw new UnsupportedOperationException();
    }
    
    default boolean hasPermission(@NotNull final String name) {
        throw new UnsupportedOperationException();
    }
    
    default boolean hasPermission(@NotNull final Permission perm) {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default PermissionAttachment addAttachment(@NotNull final Plugin plugin, @NotNull final String name, final boolean value) {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default PermissionAttachment addAttachment(@NotNull final Plugin plugin) {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default PermissionAttachment addAttachment(@NotNull final Plugin plugin, @NotNull final String name, final boolean value, final int ticks) {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default PermissionAttachment addAttachment(@NotNull final Plugin plugin, final int ticks) {
        throw new UnsupportedOperationException();
    }
    
    default void removeAttachment(@NotNull final PermissionAttachment attachment) {
        throw new UnsupportedOperationException();
    }
    
    default void recalculatePermissions() {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default Set<PermissionAttachmentInfo> getEffectivePermissions() {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    default Spigot spigot() {
        throw new UnsupportedOperationException();
    }
}
