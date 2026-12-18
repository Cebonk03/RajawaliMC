// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class Vibration
{
    private final Location origin;
    private final Destination destination;
    private final int arrivalTime;
    
    public Vibration(@NotNull final Destination destination, @NotNull final int arrivalTime) {
        this.destination = destination;
        this.arrivalTime = arrivalTime;
        this.origin = new Location(null, 0.0, 0.0, 0.0);
    }
    
    @Deprecated(forRemoval = true)
    public Vibration(@NotNull final Location origin, @NotNull final Destination destination, final int arrivalTime) {
        this.origin = origin;
        this.destination = destination;
        this.arrivalTime = arrivalTime;
    }
    
    @Deprecated(forRemoval = true)
    @NotNull
    public Location getOrigin() {
        return this.origin;
    }
    
    @NotNull
    public Destination getDestination() {
        return this.destination;
    }
    
    public int getArrivalTime() {
        return this.arrivalTime;
    }
    
    public interface Destination
    {
        public static class EntityDestination implements Destination
        {
            private final Entity entity;
            
            public EntityDestination(@NotNull final Entity entity) {
                this.entity = entity;
            }
            
            @NotNull
            public Entity getEntity() {
                return this.entity;
            }
        }
        
        public static class BlockDestination implements Destination
        {
            private final Location block;
            
            public BlockDestination(@NotNull final Location block) {
                this.block = block.clone();
            }
            
            public BlockDestination(@NotNull final Block block) {
                this(block.getLocation());
            }
            
            @NotNull
            public Location getLocation() {
                return this.block.clone();
            }
            
            @NotNull
            public Block getBlock() {
                return this.block.getBlock();
            }
        }
    }
}
