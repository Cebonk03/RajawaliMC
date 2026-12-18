// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class ServerCommandEvent extends ServerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSender sender;
    private String command;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ServerCommandEvent(@NotNull final CommandSender sender, @NotNull final String command) {
        this.sender = sender;
        this.command = command;
    }
    
    @NotNull
    public CommandSender getSender() {
        return this.sender;
    }
    
    @NotNull
    public String getCommand() {
        return this.command;
    }
    
    public void setCommand(@NotNull final String message) {
        this.command = message;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ServerCommandEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ServerCommandEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
