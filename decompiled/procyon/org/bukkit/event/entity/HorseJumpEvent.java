// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class HorseJumpEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private float power;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public HorseJumpEvent(@NotNull final AbstractHorse horse, final float power) {
        super(horse);
        this.power = power;
    }
    
    @NotNull
    @Override
    public AbstractHorse getEntity() {
        return (AbstractHorse)this.entity;
    }
    
    public float getPower() {
        return this.power;
    }
    
    @Deprecated(since = "1.9")
    public void setPower(final float power) {
        this.power = power;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Deprecated(since = "1.9")
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HorseJumpEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return HorseJumpEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
