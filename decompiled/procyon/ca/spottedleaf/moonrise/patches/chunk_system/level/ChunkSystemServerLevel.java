// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level;

import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.List;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.core.BlockPos;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;

public interface ChunkSystemServerLevel extends ChunkSystemLevel
{
    ChunkTaskScheduler moonrise$getChunkTaskScheduler();
    
    MoonriseRegionFileIO.RegionDataController moonrise$getChunkDataController();
    
    MoonriseRegionFileIO.RegionDataController moonrise$getPoiChunkDataController();
    
    MoonriseRegionFileIO.RegionDataController moonrise$getEntityChunkDataController();
    
    int moonrise$getRegionChunkShift();
    
    RegionizedPlayerChunkLoader moonrise$getPlayerChunkLoader();
    
    void moonrise$loadChunksAsync(final BlockPos p0, final int p1, final Priority p2, final Consumer<List<ChunkAccess>> p3);
    
    void moonrise$loadChunksAsync(final BlockPos p0, final int p1, final ChunkStatus p2, final Priority p3, final Consumer<List<ChunkAccess>> p4);
    
    void moonrise$loadChunksAsync(final int p0, final int p1, final int p2, final int p3, final Priority p4, final Consumer<List<ChunkAccess>> p5);
    
    void moonrise$loadChunksAsync(final int p0, final int p1, final int p2, final int p3, final ChunkStatus p4, final Priority p5, final Consumer<List<ChunkAccess>> p6);
    
    void moonrise$loadChunksAsync(final int p0, final int p1, final int p2, final int p3, final ChunkStatus p4, final Priority p5, final Consumer<List<ChunkAccess>> p6, final Consumer<ChunkAccess> p7);
    
    RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder();
    
    long moonrise$getLastMidTickFailure();
    
    void moonrise$setLastMidTickFailure(final long p0);
    
    NearbyPlayers moonrise$getNearbyPlayers();
    
    ReferenceList<LevelChunk> moonrise$getLoadedChunks();
    
    ReferenceList<LevelChunk> moonrise$getTickingChunks();
    
    ReferenceList<LevelChunk> moonrise$getEntityTickingChunks();
    
    void moonrise$issueEmergencySave();
}
