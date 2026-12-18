// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Witch;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class WitchConsumePotionEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private ItemStack potion;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WitchConsumePotionEvent(final Witch witch, final ItemStack potion) {
        super(witch);
        this.potion = potion;
    }
    
    @Override
    public Witch getEntity() {
        return (Witch)super.getEntity();
    }
    
    public ItemStack getPotion() {
        return this.potion;
    }
    
    public void setPotion(final ItemStack potion) {
        this.potion = ((potion != null) ? potion.clone() : null);
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled || this.potion == null;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WitchConsumePotionEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WitchConsumePotionEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
