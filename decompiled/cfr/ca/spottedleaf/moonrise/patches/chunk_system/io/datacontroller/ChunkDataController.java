/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller;

import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;

public final class ChunkDataController
extends MoonriseRegionFileIO.RegionDataController {
    private final ServerLevel world;
    private static transient /* synthetic */ String THOifaoOSF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChunkDataController(ServerLevel world, ChunkTaskScheduler taskScheduler) {
        super(MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, taskScheduler.ioExecutor, taskScheduler.compressionExecutor);
        this.world = world;
    }

    @Override
    public RegionFileStorage getCache() {
        return this.world.getChunkSource().chunkMap.moonrise$getRegionStorage();
    }

    @Override
    public MoonriseRegionFileIO.RegionDataController.WriteData startWrite(int chunkX, int chunkZ, CompoundTag compound) throws IOException {
        return this.getCache().moonrise$startWrite(chunkX, chunkZ, compound);
    }

    @Override
    public void finishWrite(int chunkX, int chunkZ, MoonriseRegionFileIO.RegionDataController.WriteData writeData) throws IOException {
        this.world.getChunkSource().chunkMap.moonrise$writeFinishCallback(new ChunkPos(chunkX, chunkZ));
        this.getCache().moonrise$finishWrite(chunkX, chunkZ, writeData);
    }

    @Override
    public MoonriseRegionFileIO.RegionDataController.ReadData readData(int chunkX, int chunkZ) throws IOException {
        return this.getCache().moonrise$readData(chunkX, chunkZ);
    }

    @Override
    public CompoundTag finishRead(int chunkX, int chunkZ, MoonriseRegionFileIO.RegionDataController.ReadData readData) throws IOException {
        return this.getCache().moonrise$finishRead(chunkX, chunkZ, readData);
    }
}

