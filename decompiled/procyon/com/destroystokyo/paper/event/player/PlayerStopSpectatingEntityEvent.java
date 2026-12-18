// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerStopSpectatingEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity spectatorTarget;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerStopSpectatingEntityEvent(final Player player, final Entity spectatorTarget) {
        super(player);
        this.spectatorTarget = spectatorTarget;
    }
    
    public Entity getSpectatorTarget() {
        return this.spectatorTarget;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerStopSpectatingEntityEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerStopSpectatingEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
