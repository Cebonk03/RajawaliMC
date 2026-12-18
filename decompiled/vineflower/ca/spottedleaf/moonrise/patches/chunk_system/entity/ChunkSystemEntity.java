package ca.spottedleaf.moonrise.patches.chunk_system.entity;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

public interface ChunkSystemEntity {
   boolean moonrise$isHardColliding();

   default boolean moonrise$isHardCollidingUncached() {
      return this instanceof Boat
         || this instanceof AbstractMinecart
         || this instanceof Shulker
         || this instanceof HappyGhast
         || ((Entity)this).canBeCollidedWith(null);
   }

   FullChunkStatus moonrise$getChunkStatus();

   void moonrise$setChunkStatus(FullChunkStatus var1);

   ChunkData moonrise$getChunkData();

   void moonrise$setChunkData(ChunkData var1);

   int moonrise$getSectionX();

   void moonrise$setSectionX(int var1);

   int moonrise$getSectionY();

   void moonrise$setSectionY(int var1);

   int moonrise$getSectionZ();

   void moonrise$setSectionZ(int var1);

   boolean moonrise$isUpdatingSectionStatus();

   void moonrise$setUpdatingSectionStatus(boolean var1);

   boolean moonrise$hasAnyPlayerPassengers();
}
