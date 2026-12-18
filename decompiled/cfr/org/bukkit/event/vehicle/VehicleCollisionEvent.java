/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.vehicle;

import org.bukkit.entity.Vehicle;
import org.bukkit.event.HandlerList;
import org.bukkit.event.vehicle.VehicleEvent;
import org.jetbrains.annotations.NotNull;

public abstract class VehicleCollisionEvent
extends VehicleEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    protected VehicleCollisionEvent(@NotNull Vehicle vehicle) {
        super(vehicle);
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

