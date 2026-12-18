/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level;

import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemServerLevel
extends ChunkSystemLevel {
    public ChunkTaskScheduler moonrise$getChunkTaskScheduler();

    public MoonriseRegionFileIO.RegionDataController moonrise$getChunkDataController();

    public MoonriseRegionFileIO.RegionDataController moonrise$getPoiChunkDataController();

    public MoonriseRegionFileIO.RegionDataController moonrise$getEntityChunkDataController();

    public int moonrise$getRegionChunkShift();

    public RegionizedPlayerChunkLoader moonrise$getPlayerChunkLoader();

    public void moonrise$loadChunksAsync(BlockPos var1, int var2, Priority var3, Consumer<List<ChunkAccess>> var4);

    public void moonrise$loadChunksAsync(BlockPos var1, int var2, ChunkStatus var3, Priority var4, Consumer<List<ChunkAccess>> var5);

    public void moonrise$loadChunksAsync(int var1, int var2, int var3, int var4, Priority var5, Consumer<List<ChunkAccess>> var6);

    public void moonrise$loadChunksAsync(int var1, int var2, int var3, int var4, ChunkStatus var5, Priority var6, Consumer<List<ChunkAccess>> var7);

    public void moonrise$loadChunksAsync(int var1, int var2, int var3, int var4, ChunkStatus var5, Priority var6, Consumer<List<ChunkAccess>> var7, Consumer<ChunkAccess> var8);

    public RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder();

    public long moonrise$getLastMidTickFailure();

    public void moonrise$setLastMidTickFailure(long var1);

    public NearbyPlayers moonrise$getNearbyPlayers();

    public ReferenceList<LevelChunk> moonrise$getLoadedChunks();

    public ReferenceList<LevelChunk> moonrise$getTickingChunks();

    public ReferenceList<LevelChunk> moonrise$getEntityTickingChunks();

    public void moonrise$issueEmergencySave();
}

