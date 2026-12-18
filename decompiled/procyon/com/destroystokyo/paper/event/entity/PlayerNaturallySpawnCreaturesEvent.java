// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerNaturallySpawnCreaturesEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private byte radius;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerNaturallySpawnCreaturesEvent(final Player player, final byte radius) {
        super(player);
        this.radius = radius;
    }
    
    public byte getSpawnRadius() {
        return this.radius;
    }
    
    public void setSpawnRadius(final byte radius) {
        this.radius = radius;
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
        return PlayerNaturallySpawnCreaturesEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerNaturallySpawnCreaturesEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
