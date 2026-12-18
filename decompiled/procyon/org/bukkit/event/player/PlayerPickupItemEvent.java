// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.Item;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.Cancellable;

@Deprecated(since = "1.12")
@Warning
public class PlayerPickupItemEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Item item;
    private final int remaining;
    private boolean flyAtPlayer;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerPickupItemEvent(@NotNull final Player player, @NotNull final Item item, final int remaining) {
        super(player);
        this.flyAtPlayer = true;
        this.item = item;
        this.remaining = remaining;
    }
    
    @NotNull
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
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerPickupItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerPickupItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
