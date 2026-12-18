// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.event.command;

import org.jetbrains.annotations.Nullable;
import org.bukkit.command.Command;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class PreTabCompleteDispatchEvent extends Event implements Cancellable
{
    private static final HandlerList handlers;
    @NotNull
    private final CommandSender sender;
    @NotNull
    private final String sentCommandLabel;
    @Nullable
    private Command command;
    private boolean cancelled;
    
    public PreTabCompleteDispatchEvent(@NotNull final CommandSender sender, @NotNull final String sentCommandLabel, @Nullable final Command command) {
        this.sender = sender;
        this.sentCommandLabel = sentCommandLabel;
        this.command = command;
        this.cancelled = false;
    }
    
    @NotNull
    public CommandSender getSender() {
        return this.sender;
    }
    
    @NotNull
    public String getSentCommandLabel() {
        return this.sentCommandLabel;
    }
    
    @Nullable
    public Command getCommand() {
        return this.command;
    }
    
    public void setCommand(@Nullable final Command command) {
        this.command = command;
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
        return PreTabCompleteDispatchEvent.handlers;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PreTabCompleteDispatchEvent.handlers;
    }
    
    static {
        handlers = new HandlerList();
    }
}
