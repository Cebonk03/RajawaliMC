// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon;

import org.bukkit.command.CommandSender;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.craftbukkit.command.CraftRemoteConsoleCommandSender;
import java.net.SocketAddress;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.CommandSource;

public class RconConsoleSource implements CommandSource
{
    private static final String RCON = "Rcon";
    private static final Component RCON_COMPONENT;
    private final StringBuffer buffer;
    private final MinecraftServer server;
    public final SocketAddress socketAddress;
    private final CraftRemoteConsoleCommandSender remoteConsole;
    
    public RconConsoleSource(final MinecraftServer server, final SocketAddress socketAddress) {
        this.buffer = new StringBuffer();
        this.remoteConsole = new CraftRemoteConsoleCommandSender(this);
        this.socketAddress = socketAddress;
        this.server = server;
    }
    
    public void prepareForCommand() {
        this.buffer.setLength(0);
    }
    
    public String getCommandResponse() {
        return this.buffer.toString();
    }
    
    public CommandSourceStack createCommandSourceStack() {
        final ServerLevel serverLevel = this.server.overworld();
        return new CommandSourceStack(this, Vec3.atLowerCornerOf(serverLevel.getRespawnData().pos()), Vec2.ZERO, serverLevel, LevelBasedPermissionSet.OWNER, "Rcon", RconConsoleSource.RCON_COMPONENT, this.server, null);
    }
    
    public void sendMessage(final String message) {
        this.buffer.append(message);
    }
    
    @Override
    public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
        return this.remoteConsole;
    }
    
    @Override
    public void sendSystemMessage(final Component message) {
        this.buffer.append(message.getString());
    }
    
    @Override
    public boolean acceptsSuccess() {
        return true;
    }
    
    @Override
    public boolean acceptsFailure() {
        return true;
    }
    
    @Override
    public boolean shouldInformAdmins() {
        return this.server.shouldRconBroadcast();
    }
    
    static {
        RCON_COMPONENT = Component.literal("Rcon");
    }
}
