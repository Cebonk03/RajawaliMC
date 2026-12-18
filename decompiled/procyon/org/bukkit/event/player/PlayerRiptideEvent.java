// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerRiptideEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack item;
    private final Vector velocity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerRiptideEvent(@NotNull final Player player, @NotNull final ItemStack item, @NotNull final Vector velocity) {
        super(player);
        this.item = item;
        this.velocity = velocity;
    }
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    public PlayerRiptideEvent(@NotNull final Player player, @NotNull final ItemStack item) {
        this(player, item, new Vector(0, 0, 0));
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.item;
    }
    
    @NotNull
    public Vector getVelocity() {
        return this.velocity.clone();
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
        return PlayerRiptideEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerRiptideEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
