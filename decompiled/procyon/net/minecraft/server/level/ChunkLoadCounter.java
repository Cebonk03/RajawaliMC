// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;

public class ChunkLoadCounter
{
    private final List<ChunkHolder> pendingChunks;
    private int totalChunks;
    
    public ChunkLoadCounter() {
        this.pendingChunks = new ArrayList<ChunkHolder>();
    }
    
    public void track(final ServerLevel level, final Runnable task) {
        final ServerChunkCache chunkSource = level.getChunkSource();
        final LongSet set = new LongOpenHashSet();
        chunkSource.runDistanceManagerUpdates();
        chunkSource.chunkMap.allChunksWithAtLeastStatus(ChunkStatus.FULL).forEach(chunkHolder -> set.add(chunkHolder.getPos().toLong()));
        task.run();
        chunkSource.runDistanceManagerUpdates();
        chunkSource.chunkMap.allChunksWithAtLeastStatus(ChunkStatus.FULL).forEach(chunkHolder -> {
            if (!set.contains(chunkHolder.getPos().toLong())) {
                this.pendingChunks.add(chunkHolder);
                ++this.totalChunks;
            }
        });
    }
    
    public int readyChunks() {
        return this.totalChunks - this.pendingChunks();
    }
    
    public int pendingChunks() {
        this.pendingChunks.removeIf(chunkHolder -> chunkHolder.getLatestStatus() == ChunkStatus.FULL);
        return this.pendingChunks.size();
    }
    
    public int totalChunks() {
        return this.totalChunks;
    }
}
