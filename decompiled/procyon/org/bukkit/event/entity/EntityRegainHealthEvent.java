// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityRegainHealthEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private double amount;
    private final RegainReason regainReason;
    private final boolean isFastRegen;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityRegainHealthEvent(@NotNull final Entity entity, final double amount, @NotNull final RegainReason regainReason) {
        this(entity, amount, regainReason, false);
    }
    
    @ApiStatus.Internal
    public EntityRegainHealthEvent(@NotNull final Entity entity, final double amount, @NotNull final RegainReason regainReason, final boolean isFastRegen) {
        super(entity);
        this.amount = amount;
        this.regainReason = regainReason;
        this.isFastRegen = isFastRegen;
    }
    
    public double getAmount() {
        return this.amount;
    }
    
    public void setAmount(final double amount) {
        this.amount = amount;
    }
    
    @NotNull
    public RegainReason getRegainReason() {
        return this.regainReason;
    }
    
    public boolean isFastRegen() {
        return this.isFastRegen;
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
        return EntityRegainHealthEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityRegainHealthEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum RegainReason
    {
        REGEN, 
        SATIATED, 
        EATING, 
        ENDER_CRYSTAL, 
        MAGIC, 
        MAGIC_REGEN, 
        WITHER_SPAWN, 
        WITHER, 
        CUSTOM;
    }
}
