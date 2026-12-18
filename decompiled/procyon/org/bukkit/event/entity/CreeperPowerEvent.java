// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class CreeperPowerEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final PowerCause cause;
    private LightningStrike bolt;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public CreeperPowerEvent(@NotNull final Creeper creeper, @NotNull final LightningStrike bolt, @NotNull final PowerCause cause) {
        this(creeper, cause);
        this.bolt = bolt;
    }
    
    @ApiStatus.Internal
    public CreeperPowerEvent(@NotNull final Creeper creeper, @NotNull final PowerCause cause) {
        super(creeper);
        this.cause = cause;
    }
    
    @NotNull
    @Override
    public Creeper getEntity() {
        return (Creeper)this.entity;
    }
    
    @Nullable
    public LightningStrike getLightning() {
        return this.bolt;
    }
    
    @NotNull
    public PowerCause getCause() {
        return this.cause;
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
        return CreeperPowerEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return CreeperPowerEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum PowerCause
    {
        LIGHTNING, 
        SET_ON, 
        SET_OFF;
    }
}
