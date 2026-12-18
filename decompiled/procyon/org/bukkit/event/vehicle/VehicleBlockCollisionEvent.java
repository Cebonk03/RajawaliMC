// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.util.Vector;
import org.bukkit.block.Block;

public class VehicleBlockCollisionEvent extends VehicleCollisionEvent
{
    private final Block block;
    private final Vector velocity;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block) {
        this(vehicle, block, vehicle.getVelocity());
    }
    
    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block, @NotNull final Vector velocity) {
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
