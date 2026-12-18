// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.World;
import org.bukkit.event.HandlerList;

public class PlayerChangedWorldEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final World from;
    
    @ApiStatus.Internal
    public PlayerChangedWorldEvent(@NotNull final Player player, @NotNull final World from) {
        super(player);
        this.from = from;
    }
    
    @NotNull
    public World getFrom() {
        return this.from;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerChangedWorldEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerChangedWorldEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
