/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.command;

import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.pointer.Pointers;
import net.kyori.adventure.pointer.PointersSupplier;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;

public abstract class ServerCommandSender
implements CommandSender {
    private static final PointersSupplier<ServerCommandSender> POINTERS_SUPPLIER = (PointersSupplier)PointersSupplier.builder().resolving(Identity.DISPLAY_NAME, CommandSender::name).resolving(PermissionChecker.POINTER, serverCommandSender -> serverCommandSender::permissionValue).build();
    public final PermissibleBase perm;
    private final CommandSender.Spigot spigot = new CommandSender.Spigot(){
        private static transient /* synthetic */ String nSsNIRuggU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public void sendMessage(BaseComponent component) {
            ServerCommandSender.this.sendMessage(TextComponent.toLegacyText(component));
        }

        @Override
        public void sendMessage(BaseComponent ... components) {
            ServerCommandSender.this.sendMessage(TextComponent.toLegacyText(components));
        }

        @Override
        public void sendMessage(UUID sender, BaseComponent ... components) {
            this.sendMessage(components);
        }

        @Override
        public void sendMessage(UUID sender, BaseComponent component) {
            this.sendMessage(component);
        }
    };

    protected ServerCommandSender() {
        this.perm = new PermissibleBase(this);
    }

    protected ServerCommandSender(PermissibleBase perm) {
        this.perm = perm;
    }

    @Override
    public boolean isPermissionSet(String name) {
        return this.perm.isPermissionSet(name);
    }

    @Override
    public boolean isPermissionSet(Permission perm) {
        return this.perm.isPermissionSet(perm);
    }

    @Override
    public boolean hasPermission(String name) {
        return this.perm.hasPermission(name);
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return this.perm.hasPermission(perm);
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value) {
        return this.perm.addAttachment(plugin, name, value);
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin) {
        return this.perm.addAttachment(plugin);
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value, int ticks) {
        return this.perm.addAttachment(plugin, name, value, ticks);
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, int ticks) {
        return this.perm.addAttachment(plugin, ticks);
    }

    @Override
    public void removeAttachment(PermissionAttachment attachment) {
        this.perm.removeAttachment(attachment);
    }

    @Override
    public void recalculatePermissions() {
        this.perm.recalculatePermissions();
    }

    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return this.perm.getEffectivePermissions();
    }

    public boolean isPlayer() {
        return false;
    }

    @Override
    public Server getServer() {
        return Bukkit.getServer();
    }

    @Override
    public void sendMessage(UUID uuid, String message) {
        this.sendMessage(message);
    }

    @Override
    public void sendMessage(UUID uuid, String ... messages) {
        this.sendMessage(messages);
    }

    @Override
    public CommandSender.Spigot spigot() {
        return this.spigot;
    }

    @Override
    public Pointers pointers() {
        return POINTERS_SUPPLIER.view(this);
    }
}

