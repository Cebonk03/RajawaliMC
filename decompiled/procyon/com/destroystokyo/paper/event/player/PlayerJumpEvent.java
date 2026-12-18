// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerJumpEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location to;
    private Location from;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerJumpEvent(final Player player, final Location from, final Location to) {
        super(player);
        this.from = from;
        this.to = to;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    public Location getFrom() {
        return this.from;
    }
    
    public void setFrom(final Location from) {
        Preconditions.checkArgument(from != null, (Object)"Cannot use null from location!");
        Preconditions.checkArgument(from.getWorld() != null, (Object)"Cannot use from location with null world!");
        this.from = from.clone();
    }
    
    public Location getTo() {
        return this.to.clone();
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerJumpEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerJumpEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
