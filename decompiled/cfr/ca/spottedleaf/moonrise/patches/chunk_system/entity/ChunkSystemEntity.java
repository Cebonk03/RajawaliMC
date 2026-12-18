/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.entity;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

public interface ChunkSystemEntity {
    public boolean moonrise$isHardColliding();

    default public boolean moonrise$isHardCollidingUncached() {
        return this instanceof Boat || this instanceof AbstractMinecart || this instanceof Shulker || this instanceof HappyGhast || ((Entity)this).canBeCollidedWith(null);
    }

    public FullChunkStatus moonrise$getChunkStatus();

    public void moonrise$setChunkStatus(FullChunkStatus var1);

    public ChunkData moonrise$getChunkData();

    public void moonrise$setChunkData(ChunkData var1);

    public int moonrise$getSectionX();

    public void moonrise$setSectionX(int var1);

    public int moonrise$getSectionY();

    public void moonrise$setSectionY(int var1);

    public int moonrise$getSectionZ();

    public void moonrise$setSectionZ(int var1);

    public boolean moonrise$isUpdatingSectionStatus();

    public void moonrise$setUpdatingSectionStatus(boolean var1);

    public boolean moonrise$hasAnyPlayerPassengers();
}

