// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.entity;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.boat.Boat;

public interface ChunkSystemEntity
{
    boolean moonrise$isHardColliding();
    
    default boolean moonrise$isHardCollidingUncached() {
        return this instanceof Boat || this instanceof AbstractMinecart || this instanceof Shulker || this instanceof HappyGhast || ((Entity)this).canBeCollidedWith(null);
    }
    
    FullChunkStatus moonrise$getChunkStatus();
    
    void moonrise$setChunkStatus(final FullChunkStatus p0);
    
    ChunkData moonrise$getChunkData();
    
    void moonrise$setChunkData(final ChunkData p0);
    
    int moonrise$getSectionX();
    
    void moonrise$setSectionX(final int p0);
    
    int moonrise$getSectionY();
    
    void moonrise$setSectionY(final int p0);
    
    int moonrise$getSectionZ();
    
    void moonrise$setSectionZ(final int p0);
    
    boolean moonrise$isUpdatingSectionStatus();
    
    void moonrise$setUpdatingSectionStatus(final boolean p0);
    
    boolean moonrise$hasAnyPlayerPassengers();
}
