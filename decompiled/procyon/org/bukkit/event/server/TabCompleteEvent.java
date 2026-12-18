// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class TabCompleteEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSender sender;
    private final String buffer;
    private final boolean isCommand;
    private final Location location;
    private List<String> completions;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public TabCompleteEvent(@NotNull final CommandSender sender, @NotNull final String buffer, @NotNull final List<String> completions) {
        this(sender, buffer, completions, sender instanceof ConsoleCommandSender || buffer.startsWith("/"), null);
    }
    
    @ApiStatus.Internal
    public TabCompleteEvent(@NotNull final CommandSender sender, @NotNull final String buffer, @NotNull final List<String> completions, final boolean isCommand, @Nullable final Location location) {
        this.sender = sender;
        this.buffer = buffer;
        this.completions = new ArrayList<String>(completions);
        this.isCommand = isCommand;
        this.location = location;
    }
    
    @NotNull
    public CommandSender getSender() {
        return this.sender;
    }
    
    @NotNull
    public String getBuffer() {
        return this.buffer;
    }
    
    @NotNull
    public List<String> getCompletions() {
        return this.completions;
    }
    
    public void setCompletions(@NotNull final List<String> completions) {
        Preconditions.checkArgument(completions != null, (Object)"completions cannot be null");
        this.completions = new ArrayList<String>(completions);
    }
    
    public boolean isCommand() {
        return this.isCommand;
    }
    
    @Nullable
    public Location getLocation() {
        return (this.location != null) ? this.location.clone() : null;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return TabCompleteEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return TabCompleteEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
