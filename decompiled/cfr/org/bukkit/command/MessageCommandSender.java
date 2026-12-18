/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public interface MessageCommandSender
extends CommandSender {
    @Override
    default public void sendMessage(@NotNull @NotNull String @NotNull [] messages) {
        for (String message : messages) {
            this.sendMessage(message);
        }
    }

    @Override
    default public void sendMessage(@Nullable UUID sender, @NotNull String message) {
        this.sendMessage(message);
    }

    @Override
    default public void sendMessage(@Nullable UUID sender, @NotNull @NotNull String @NotNull [] messages) {
        for (String message : messages) {
            this.sendMessage(message);
        }
    }

    @Override
    @NotNull
    default public Server getServer() {
        return Bukkit.getServer();
    }

    @Override
    default public @NotNull Component name() {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public String getName() {
        throw new UnsupportedOperationException();
    }

    @Override
    default public boolean isOp() {
        throw new UnsupportedOperationException();
    }

    @Override
    default public void setOp(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public boolean isPermissionSet(@NotNull String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public boolean isPermissionSet(@NotNull Permission perm) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public boolean hasPermission(@NotNull String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public boolean hasPermission(@NotNull Permission perm) {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public PermissionAttachment addAttachment(@NotNull Plugin plugin) {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public PermissionAttachment addAttachment(@NotNull Plugin plugin, int ticks) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public void removeAttachment(@NotNull PermissionAttachment attachment) {
        throw new UnsupportedOperationException();
    }

    @Override
    default public void recalculatePermissions() {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    default public CommandSender.Spigot spigot() {
        throw new UnsupportedOperationException();
    }
}

