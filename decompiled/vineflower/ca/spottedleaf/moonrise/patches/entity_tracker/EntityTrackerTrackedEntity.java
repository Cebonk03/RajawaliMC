package ca.spottedleaf.moonrise.patches.entity_tracker;

import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;

public interface EntityTrackerTrackedEntity {
   void moonrise$tick(NearbyPlayers.TrackedChunk var1);

   void moonrise$removeNonTickThreadPlayers();

   void moonrise$clearPlayers();

   boolean moonrise$hasPlayers();
}
