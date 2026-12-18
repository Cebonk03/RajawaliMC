// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class VillagerAcquireTradeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private MerchantRecipe recipe;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VillagerAcquireTradeEvent(@NotNull final AbstractVillager villager, @NotNull final MerchantRecipe recipe) {
        super(villager);
        this.recipe = recipe;
    }
    
    @NotNull
    @Override
    public AbstractVillager getEntity() {
        return (AbstractVillager)this.entity;
    }
    
    @NotNull
    public MerchantRecipe getRecipe() {
        return this.recipe;
    }
    
    public void setRecipe(@NotNull final MerchantRecipe recipe) {
        this.recipe = recipe;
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
        return VillagerAcquireTradeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VillagerAcquireTradeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
