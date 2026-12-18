// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.HandlerList;

public class VehicleUpdateEvent extends VehicleEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public VehicleUpdateEvent(@NotNull final Vehicle vehicle) {
        super(vehicle);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return VehicleUpdateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VehicleUpdateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
