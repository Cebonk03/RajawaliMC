/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.vehicle;

import org.bukkit.Location;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.HandlerList;
import org.bukkit.event.vehicle.VehicleEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class VehicleMoveEvent
extends VehicleEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Location from;
    private final Location to;
    private static transient /* synthetic */ String vvlATFGqYN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public VehicleMoveEvent(@NotNull Vehicle vehicle, @NotNull Location from, @NotNull Location to) {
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

