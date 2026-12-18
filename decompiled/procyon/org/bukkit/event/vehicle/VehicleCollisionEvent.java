// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.HandlerList;

public abstract class VehicleCollisionEvent extends VehicleEvent
{
    private static final HandlerList HANDLER_LIST;
    
    protected VehicleCollisionEvent(@NotNull final Vehicle vehicle) {
        super(vehicle);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return VehicleCollisionEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VehicleCollisionEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
