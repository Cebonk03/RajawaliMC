// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import java.io.IOException;
import java.util.function.BooleanSupplier;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public abstract class ChunkSource implements LightChunkGetter, AutoCloseable
{
    public LevelChunk getChunk(final int chunkX, final int chunkZ, final boolean load) {
        return (LevelChunk)this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, load);
    }
    
    public LevelChunk getChunkNow(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, false);
    }
    
    @Override
    public LightChunk getChunkForLighting(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
    }
    
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) != null;
    }
    
    public abstract ChunkAccess getChunk(final int p0, final int p1, final ChunkStatus p2, final boolean p3);
    
    public abstract void tick(final BooleanSupplier p0, final boolean p1);
    
    public void onSectionEmptinessChanged(final int x, final int y, final int z, final boolean isEmpty) {
    }
    
    public abstract String gatherStats();
    
    public abstract int getLoadedChunksCount();
    
    @Override
    public void close() throws IOException {
    }
    
    public abstract LevelLightEngine getLightEngine();
    
    public void setSpawnSettings(final boolean spawnSettings) {
    }
    
    public boolean updateChunkForced(final ChunkPos chunkPos, final boolean add) {
        return false;
    }
    
    public LongSet getForceLoadedChunks() {
        return LongSet.of();
    }
}
