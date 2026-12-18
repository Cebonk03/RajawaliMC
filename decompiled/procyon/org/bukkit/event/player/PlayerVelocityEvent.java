// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerVelocityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Vector velocity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerVelocityEvent(@NotNull final Player player, @NotNull final Vector velocity) {
        super(player);
        this.velocity = velocity;
    }
    
    @NotNull
    public Vector getVelocity() {
        return this.velocity;
    }
    
    public void setVelocity(@NotNull final Vector velocity) {
        this.velocity = velocity.clone();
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
        return PlayerVelocityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerVelocityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
