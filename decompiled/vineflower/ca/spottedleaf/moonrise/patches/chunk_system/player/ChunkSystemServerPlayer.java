package ca.spottedleaf.moonrise.patches.chunk_system.player;

public interface ChunkSystemServerPlayer {
   boolean moonrise$isRealPlayer();

   void moonrise$setRealPlayer(boolean var1);

   RegionizedPlayerChunkLoader.PlayerChunkLoaderData moonrise$getChunkLoader();

   void moonrise$setChunkLoader(RegionizedPlayerChunkLoader.PlayerChunkLoaderData var1);

   RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder();
}
