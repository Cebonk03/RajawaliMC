// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerElytraBoostEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack itemStack;
    private final Firework firework;
    private boolean consume;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerElytraBoostEvent(final Player player, final ItemStack itemStack, final Firework firework, final EquipmentSlot hand) {
        super(player);
        this.consume = true;
        this.itemStack = itemStack;
        this.firework = firework;
        this.hand = hand;
    }
    
    public ItemStack getItemStack() {
        return this.itemStack;
    }
    
    public Firework getFirework() {
        return this.firework;
    }
    
    public boolean shouldConsume() {
        return this.consume;
    }
    
    public void setShouldConsume(final boolean consume) {
        this.consume = consume;
    }
    
    public EquipmentSlot getHand() {
        return this.hand;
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
        return PlayerElytraBoostEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerElytraBoostEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
