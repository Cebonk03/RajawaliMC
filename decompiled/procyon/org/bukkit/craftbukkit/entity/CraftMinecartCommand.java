// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.permissions.PermissionAttachmentInfo;
import java.util.Set;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.bukkit.permissions.Permission;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseCommandBlock;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.permissions.ServerOperator;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.permissions.PermissibleBase;
import io.papermc.paper.commands.PaperCommandBlockHolder;
import org.bukkit.entity.minecart.CommandMinecart;

public class CraftMinecartCommand extends CraftMinecart implements CommandMinecart, PaperCommandBlockHolder
{
    private final PermissibleBase perm;
    
    public CraftMinecartCommand(final CraftServer server, final MinecartCommandBlock entity) {
        super(server, entity);
        this.perm = new PermissibleBase(this);
    }
    
    @Override
    public MinecartCommandBlock getHandle() {
        return (MinecartCommandBlock)super.entity;
    }
    
    @Override
    public String getCommand() {
        return this.getHandle().getCommandBlock().getCommand();
    }
    
    @Override
    public void setCommand(final String command) {
        this.getHandle().getCommandBlock().setCommand((command != null) ? command : "");
        this.getHandle().getEntityData().set(MinecartCommandBlock.DATA_ID_COMMAND_NAME, this.getHandle().getCommandBlock().getCommand());
    }
    
    @Override
    public void setName(final String name) {
        this.getHandle().getCommandBlock().setCustomName(CraftChatMessage.fromStringOrNull(name));
    }
    
    @Override
    public void sendMessage(final String message) {
    }
    
    @Override
    public void sendMessage(final String... messages) {
    }
    
    @Override
    public String getName() {
        return CraftChatMessage.fromComponent(this.getHandle().getCommandBlock().getName());
    }
    
    @Override
    public Component name() {
        return PaperAdventure.asAdventure(this.getHandle().getCommandBlock().getName());
    }
    
    @Override
    public BaseCommandBlock getCommandBlockHandle() {
        return this.getHandle().getCommandBlock();
    }
    
    @Override
    public void lastOutput(final Component lastOutput) {
        super.lastOutput(lastOutput);
        this.getCommandBlockHandle().onUpdated((ServerLevel)this.getHandle().level());
    }
    
    @Override
    public boolean isOp() {
        return true;
    }
    
    @Override
    public void setOp(final boolean value) {
        throw new UnsupportedOperationException("Cannot change operator status of a minecart");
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
    
    @Override
    public Server getServer() {
        return Bukkit.getServer();
    }
}
