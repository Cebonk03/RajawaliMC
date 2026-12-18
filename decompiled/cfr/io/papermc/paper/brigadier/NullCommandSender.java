/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.brigadier;

import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@DefaultQualifier(value=NonNull.class)
public final class NullCommandSender
implements CommandSender {
    public static final CommandSender INSTANCE = new NullCommandSender();
    private final Spigot spigot = new Spigot(this);
    private static transient /* synthetic */ String oetKfBHFpN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NullCommandSender() {
    }

    @Override
    public void sendMessage(String message) {
    }

    @Override
    public void sendMessage(String ... messages) {
    }

    @Override
    public void sendMessage(@Nullable UUID sender, String message) {
    }

    @Override
    public void sendMessage(@Nullable UUID sender, String ... messages) {
    }

    @Override
    public Server getServer() {
        @Nullable Server server = Bukkit.getServer();
        if (server == null) {
            throw new UnsupportedOperationException("The server has not been created yet, you cannot access it at this time from the 'null' CommandSender");
        }
        return server;
    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public Spigot spigot() {
        return this.spigot;
    }

    @Override
    public Component name() {
        return Component.empty();
    }

    @Override
    public boolean isPermissionSet(String name) {
        return false;
    }

    @Override
    public boolean isPermissionSet(Permission perm) {
        return false;
    }

    @Override
    public boolean hasPermission(String name) {
        return true;
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return true;
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value) {
        throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin) {
        throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
    }

    @Override
    @Nullable
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value, int ticks) {
        throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
    }

    @Override
    @Nullable
    public PermissionAttachment addAttachment(Plugin plugin, int ticks) {
        throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
    }

    @Override
    public void removeAttachment(PermissionAttachment attachment) {
        throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
    }

    @Override
    public void recalculatePermissions() {
    }

    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        throw new UnsupportedOperationException("Cannot remove attachments from the 'null' CommandSender");
    }

    @Override
    public boolean isOp() {
        return true;
    }

    @Override
    public void setOp(boolean value) {
    }

    public final class Spigot
    extends CommandSender.Spigot {
        private static transient /* synthetic */ String XUVRQHcoyf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Spigot(NullCommandSender this$0) {
        }

        @Override
        public void sendMessage(@NotNull BaseComponent component) {
        }

        @Override
        public void sendMessage(BaseComponent ... components) {
        }

        @Override
        public void sendMessage(@Nullable UUID sender, @NotNull BaseComponent component) {
        }

        @Override
        public void sendMessage(@Nullable UUID sender, BaseComponent ... components) {
        }
    }
}

