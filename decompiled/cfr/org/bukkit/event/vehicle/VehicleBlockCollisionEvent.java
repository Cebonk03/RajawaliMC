/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.vehicle;

import org.bukkit.block.Block;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.vehicle.VehicleCollisionEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class VehicleBlockCollisionEvent
extends VehicleCollisionEvent {
    private final Block block;
    private final Vector velocity;
    private static transient /* synthetic */ String wVTBVQOMpP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull Vehicle vehicle, @NotNull Block block) {
        this(vehicle, block, vehicle.getVelocity());
    }

    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull Vehicle vehicle, @NotNull Block block, @NotNull Vector velocity) {
        super(vehicle);
        this.block = block;
        this.velocity = velocity;
    }

    @NotNull
    public Block getBlock() {
        return this.block;
    }

    @NotNull
    public Vector getVelocity() {
        return this.velocity.clone();
    }
}

