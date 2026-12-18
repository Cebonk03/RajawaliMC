// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerReadyArrowEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack bow;
    private final ItemStack arrow;
    private boolean cancelled;
    
    public PlayerReadyArrowEvent(final Player player, final ItemStack bow, final ItemStack arrow) {
        super(player);
        this.bow = bow;
        this.arrow = arrow;
    }
    
    public ItemStack getBow() {
        return this.bow;
    }
    
    public ItemStack getArrow() {
        return this.arrow;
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
        return PlayerReadyArrowEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerReadyArrowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
