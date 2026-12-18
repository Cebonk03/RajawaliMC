// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Strider;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class StriderTemperatureChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean shivering;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public StriderTemperatureChangeEvent(@NotNull final Strider strider, final boolean shivering) {
        super(strider);
        this.shivering = shivering;
    }
    
    @NotNull
    @Override
    public Strider getEntity() {
        return (Strider)this.entity;
    }
    
    public boolean isShivering() {
        return this.shivering;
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
        return StriderTemperatureChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return StriderTemperatureChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
