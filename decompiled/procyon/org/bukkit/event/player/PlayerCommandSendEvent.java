// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.event.HandlerList;

public class PlayerCommandSendEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Collection<String> commands;
    
    @ApiStatus.Internal
    public PlayerCommandSendEvent(@NotNull final Player player, @NotNull final Collection<String> commands) {
        super(player);
        this.commands = commands;
    }
    
    @NotNull
    public Collection<String> getCommands() {
        return this.commands;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerCommandSendEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerCommandSendEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
