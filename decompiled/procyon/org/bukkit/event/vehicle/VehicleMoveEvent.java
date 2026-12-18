// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;

public class VehicleMoveEvent extends VehicleEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Location from;
    private final Location to;
    
    @ApiStatus.Internal
    public VehicleMoveEvent(@NotNull final Vehicle vehicle, @NotNull final Location from, @NotNull final Location to) {
        super(vehicle);
        this.from = from;
        this.to = to;
    }
    
    @NotNull
    public Location getFrom() {
        return this.from.clone();
    }
    
    @NotNull
    public Location getTo() {
        return this.to.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return VehicleMoveEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VehicleMoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
