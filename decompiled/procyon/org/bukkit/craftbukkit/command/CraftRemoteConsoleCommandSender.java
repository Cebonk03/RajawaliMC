// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import org.bukkit.permissions.Permission;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.chat.Component;
import java.net.SocketAddress;
import net.minecraft.server.rcon.RconConsoleSource;
import org.bukkit.command.RemoteConsoleCommandSender;

public class CraftRemoteConsoleCommandSender extends ServerCommandSender implements RemoteConsoleCommandSender
{
    private final RconConsoleSource listener;
    
    public CraftRemoteConsoleCommandSender(final RconConsoleSource listener) {
        this.listener = listener;
    }
    
    public RconConsoleSource getListener() {
        return this.listener;
    }
    
    @Override
    public SocketAddress getAddress() {
        return this.listener.socketAddress;
    }
    
    @Override
    public void sendMessage(final String message) {
        this.listener.sendSystemMessage(Component.literal(message));
    }
    
    @Override
    public void sendMessage(final String... messages) {
        for (final String message : messages) {
            this.sendMessage(message);
        }
    }
    
    @Override
    public String getName() {
        return "Rcon";
    }
    
    @Override
    public net.kyori.adventure.text.Component name() {
        return net.kyori.adventure.text.Component.text(this.getName());
    }
    
    @Override
    public boolean isOp() {
        return true;
    }
    
    @Override
    public void setOp(final boolean value) {
        throw new UnsupportedOperationException("Cannot change operator status of remote controller.");
    }
    
    @Override
    public boolean hasPermission(final String name) {
        return GlobalConfiguration.get().console.hasAllPermissions || super.hasPermission(name);
    }
    
    @Override
    public boolean hasPermission(final Permission perm) {
        return GlobalConfiguration.get().console.hasAllPermissions || super.hasPermission(perm);
    }
}
