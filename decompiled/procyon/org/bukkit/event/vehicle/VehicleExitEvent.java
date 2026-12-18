// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class VehicleExitEvent extends VehicleEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LivingEntity exited;
    private final boolean isCancellable;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VehicleExitEvent(@NotNull final Vehicle vehicle, @NotNull final LivingEntity exited, final boolean isCancellable) {
        super(vehicle);
        this.exited = exited;
        this.isCancellable = isCancellable;
    }
    
    @ApiStatus.Internal
    public VehicleExitEvent(@NotNull final Vehicle vehicle, @NotNull final LivingEntity exited) {
        this(vehicle, exited, true);
    }
    
    @NotNull
    public LivingEntity getExited() {
        return this.exited;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        if (cancel && !this.isCancellable) {
            return;
        }
        this.cancelled = cancel;
    }
    
    public boolean isCancellable() {
        return this.isCancellable;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return VehicleExitEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VehicleExitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
