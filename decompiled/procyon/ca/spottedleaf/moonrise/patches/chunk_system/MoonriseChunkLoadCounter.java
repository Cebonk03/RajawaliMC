// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system;

import java.util.List;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.concurrent.CompletableFuture;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.level.ChunkLoadCounter;

public final class MoonriseChunkLoadCounter extends ChunkLoadCounter
{
    private int expected;
    private final AtomicInteger loaded;
    
    public MoonriseChunkLoadCounter() {
        this.loaded = new AtomicInteger(0);
    }
    
    @Override
    public void track(final ServerLevel level, final Runnable task) {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<?> trackLoadWithRadius(final ServerLevel level, final ChunkPos chunkPos, final int chunkRadius, final ChunkStatus status, final Priority priority, final Runnable done) {
        this.expected = (chunkRadius * 2 + 1) * (chunkRadius * 2 + 1);
        final CompletableFuture<?> ret = new CompletableFuture<Object>();
        level.moonrise$loadChunksAsync(chunkPos.x - chunkRadius, chunkPos.x + chunkRadius, chunkPos.z - chunkRadius, chunkPos.z + chunkRadius, status, priority, chunks -> {
            if (done != null) {
                done.run();
            }
            ret.complete(null);
            return;
        }, chunk -> this.loaded.incrementAndGet());
        return ret;
    }
    
    @Override
    public int totalChunks() {
        return this.expected;
    }
    
    @Override
    public int pendingChunks() {
        return this.expected - this.loaded.get();
    }
    
    @Override
    public int readyChunks() {
        return this.loaded.get();
    }
}
