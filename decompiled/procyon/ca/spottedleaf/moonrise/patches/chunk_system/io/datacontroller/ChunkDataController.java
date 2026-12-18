// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller;

import net.minecraft.world.level.ChunkPos;
import java.io.IOException;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;

public final class ChunkDataController extends MoonriseRegionFileIO.RegionDataController
{
    private final ServerLevel world;
    
    public ChunkDataController(final ServerLevel world, final ChunkTaskScheduler taskScheduler) {
        super(MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, taskScheduler.ioExecutor, taskScheduler.compressionExecutor);
        this.world = world;
    }
    
    @Override
    public RegionFileStorage getCache() {
        return this.world.getChunkSource().chunkMap.moonrise$getRegionStorage();
    }
    
    @Override
    public WriteData startWrite(final int chunkX, final int chunkZ, final CompoundTag compound) throws IOException {
        return this.getCache().moonrise$startWrite(chunkX, chunkZ, compound);
    }
    
    @Override
    public void finishWrite(final int chunkX, final int chunkZ, final WriteData writeData) throws IOException {
        this.world.getChunkSource().chunkMap.moonrise$writeFinishCallback(new ChunkPos(chunkX, chunkZ));
        this.getCache().moonrise$finishWrite(chunkX, chunkZ, writeData);
    }
    
    @Override
    public ReadData readData(final int chunkX, final int chunkZ) throws IOException {
        return this.getCache().moonrise$readData(chunkX, chunkZ);
    }
    
    @Override
    public CompoundTag finishRead(final int chunkX, final int chunkZ, final ReadData readData) throws IOException {
        return this.getCache().moonrise$finishRead(chunkX, chunkZ, readData);
    }
}
