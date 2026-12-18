// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.player;

public interface ChunkSystemServerPlayer
{
    boolean moonrise$isRealPlayer();
    
    void moonrise$setRealPlayer(final boolean p0);
    
    RegionizedPlayerChunkLoader.PlayerChunkLoaderData moonrise$getChunkLoader();
    
    void moonrise$setChunkLoader(final RegionizedPlayerChunkLoader.PlayerChunkLoaderData p0);
    
    RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder();
}
