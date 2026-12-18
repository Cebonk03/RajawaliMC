// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import net.kyori.adventure.identity.Identity;
import java.util.Objects;
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.pointer.Pointers;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.permissions.PermissionAttachmentInfo;
import java.util.Set;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.ServerOperator;
import java.util.UUID;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.permissions.PermissibleBase;
import net.kyori.adventure.pointer.PointersSupplier;
import org.bukkit.command.CommandSender;

public abstract class ServerCommandSender implements CommandSender
{
    private static final PointersSupplier<ServerCommandSender> POINTERS_SUPPLIER;
    public final PermissibleBase perm;
    private final Spigot spigot;
    
    protected ServerCommandSender() {
        this.spigot = new Spigot() {
            @Override
            public void sendMessage(final BaseComponent component) {
                ServerCommandSender.this.sendMessage(BaseComponent.toLegacyText(component));
            }
            
            @Override
            public void sendMessage(final BaseComponent... components) {
                ServerCommandSender.this.sendMessage(BaseComponent.toLegacyText(components));
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent... components) {
                this.sendMessage(components);
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent component) {
                this.sendMessage(component);
            }
        };
        this.perm = new PermissibleBase(this);
    }
    
    protected ServerCommandSender(final PermissibleBase perm) {
        this.spigot = new Spigot() {
            @Override
            public void sendMessage(final BaseComponent component) {
                ServerCommandSender.this.sendMessage(BaseComponent.toLegacyText(component));
            }
            
            @Override
            public void sendMessage(final BaseComponent... components) {
                ServerCommandSender.this.sendMessage(BaseComponent.toLegacyText(components));
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent... components) {
                this.sendMessage(components);
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent component) {
                this.sendMessage(component);
            }
        };
        this.perm = perm;
    }
    
    @Override
    public boolean isPermissionSet(final String name) {
        return this.perm.isPermissionSet(name);
    }
    
    @Override
    public boolean isPermissionSet(final Permission perm) {
        return this.perm.isPermissionSet(perm);
    }
    
    @Override
    public boolean hasPermission(final String name) {
        return this.perm.hasPermission(name);
    }
    
    @Override
    public boolean hasPermission(final Permission perm) {
        return this.perm.hasPermission(perm);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value) {
        return this.perm.addAttachment(plugin, name, value);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin) {
        return this.perm.addAttachment(plugin);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value, final int ticks) {
        return this.perm.addAttachment(plugin, name, value, ticks);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final int ticks) {
        return this.perm.addAttachment(plugin, ticks);
    }
    
    @Override
    public void removeAttachment(final PermissionAttachment attachment) {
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
    public void sendMessage(final UUID uuid, final String message) {
        this.sendMessage(message);
    }
    
    @Override
    public void sendMessage(final UUID uuid, final String... messages) {
        this.sendMessage(messages);
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    @Override
    public Pointers pointers() {
        return ServerCommandSender.POINTERS_SUPPLIER.view(this);
    }
    
    static {
        POINTERS_SUPPLIER = PointersSupplier.builder().resolving(Identity.DISPLAY_NAME, CommandSender::name).resolving(PermissionChecker.POINTER, serverCommandSender -> {
            Objects.requireNonNull(serverCommandSender);
            return serverCommandSender::permissionValue;
        }).build();
    }
}
