// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.Item;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;

@NullMarked
public class PlayerAttemptPickupItemEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Item item;
    private final int remaining;
    private boolean flyAtPlayer;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerAttemptPickupItemEvent(final Player player, final Item item) {
        this(player, item, 0);
    }
    
    @ApiStatus.Internal
    public PlayerAttemptPickupItemEvent(final Player player, final Item item, final int remaining) {
        super(player);
        this.flyAtPlayer = true;
        this.item = item;
        this.remaining = remaining;
    }
    
    public Item getItem() {
        return this.item;
    }
    
    public int getRemaining() {
        return this.remaining;
    }
    
    public void setFlyAtPlayer(final boolean flyAtPlayer) {
        this.flyAtPlayer = flyAtPlayer;
    }
    
    public boolean getFlyAtPlayer() {
        return this.flyAtPlayer;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
        this.flyAtPlayer = !cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerAttemptPickupItemEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerAttemptPickupItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
