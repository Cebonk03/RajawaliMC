// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Event;

public abstract class VehicleEvent extends Event
{
    protected Vehicle vehicle;
    
    protected VehicleEvent(@NotNull final Vehicle vehicle) {
        this.vehicle = vehicle;
    }
    
    @NotNull
    public final Vehicle getVehicle() {
        return this.vehicle;
    }
}
