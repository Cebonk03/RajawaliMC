// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class ArrowBodyCountChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean reset;
    private final int oldAmount;
    private int newAmount;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ArrowBodyCountChangeEvent(@NotNull final LivingEntity entity, final int oldAmount, final int newAmount, final boolean reset) {
        super(entity);
        this.oldAmount = oldAmount;
        this.newAmount = newAmount;
        this.reset = reset;
    }
    
    public boolean isReset() {
        return this.reset;
    }
    
    public int getOldAmount() {
        return this.oldAmount;
    }
    
    public int getNewAmount() {
        return this.newAmount;
    }
    
    public void setNewAmount(final int newAmount) {
        Preconditions.checkArgument(newAmount >= 0, (Object)"New arrow amount must be >= 0");
        this.newAmount = newAmount;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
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
        return ArrowBodyCountChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ArrowBodyCountChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
