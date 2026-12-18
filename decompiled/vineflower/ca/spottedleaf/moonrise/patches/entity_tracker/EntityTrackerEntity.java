package ca.spottedleaf.moonrise.patches.entity_tracker;

import net.minecraft.server.level.ChunkMap;

public interface EntityTrackerEntity {
   ChunkMap.TrackedEntity moonrise$getTrackedEntity();

   void moonrise$setTrackedEntity(ChunkMap.TrackedEntity var1);
}
