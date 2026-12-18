// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.chunk.status.ChunkDependencies;
import java.util.Objects;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import java.util.ArrayList;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;

public class ChunkGenerationTask
{
    private final GeneratingChunkMap chunkMap;
    private final ChunkPos pos;
    private ChunkStatus scheduledStatus;
    public final ChunkStatus targetStatus;
    private volatile boolean markedForCancellation;
    private final List<CompletableFuture<ChunkResult<ChunkAccess>>> scheduledLayer;
    private final StaticCache2D<GenerationChunkHolder> cache;
    private boolean needsGeneration;
    
    private ChunkGenerationTask(final GeneratingChunkMap chunkMap, final ChunkStatus targetStatus, final ChunkPos pos, final StaticCache2D<GenerationChunkHolder> cache) {
        this.scheduledStatus = null;
        this.scheduledLayer = new ArrayList<CompletableFuture<ChunkResult<ChunkAccess>>>();
        this.chunkMap = chunkMap;
        this.targetStatus = targetStatus;
        this.pos = pos;
        this.cache = cache;
    }
    
    public static ChunkGenerationTask create(final GeneratingChunkMap chunkMap, final ChunkStatus targetStatus, final ChunkPos pos) {
        final int accumulatedRadiusOf = ChunkPyramid.GENERATION_PYRAMID.getStepTo(targetStatus).getAccumulatedRadiusOf(ChunkStatus.EMPTY);
        final StaticCache2D<GenerationChunkHolder> staticCache2D = StaticCache2D.create(pos.x, pos.z, accumulatedRadiusOf, (x, z) -> chunkMap.acquireGeneration(ChunkPos.asLong(x, z)));
        return new ChunkGenerationTask(chunkMap, targetStatus, pos, staticCache2D);
    }
    
    public CompletableFuture<?> runUntilWait() {
        while (true) {
            final CompletableFuture<?> completableFuture = this.waitForScheduledLayer();
            if (completableFuture != null) {
                return completableFuture;
            }
            if (this.markedForCancellation || this.scheduledStatus == this.targetStatus) {
                this.releaseClaim();
                return null;
            }
            this.scheduleNextLayer();
        }
    }
    
    private void scheduleNextLayer() {
        ChunkStatus chunkStatus;
        if (this.scheduledStatus == null) {
            chunkStatus = ChunkStatus.EMPTY;
        }
        else if (!this.needsGeneration && this.scheduledStatus == ChunkStatus.EMPTY && !this.canLoadWithoutGeneration()) {
            this.needsGeneration = true;
            chunkStatus = ChunkStatus.EMPTY;
        }
        else {
            chunkStatus = ChunkStatus.getStatusList().get(this.scheduledStatus.getIndex() + 1);
        }
        this.scheduleLayer(chunkStatus, this.needsGeneration);
        this.scheduledStatus = chunkStatus;
    }
    
    public void markForCancellation() {
        this.markedForCancellation = true;
    }
    
    private void releaseClaim() {
        final GenerationChunkHolder generationChunkHolder = this.cache.get(this.pos.x, this.pos.z);
        generationChunkHolder.removeTask(this);
        final StaticCache2D<GenerationChunkHolder> cache = this.cache;
        final GeneratingChunkMap chunkMap = this.chunkMap;
        Objects.requireNonNull(chunkMap);
        cache.forEach(chunkMap::releaseGeneration);
    }
    
    private boolean canLoadWithoutGeneration() {
        if (this.targetStatus == ChunkStatus.EMPTY) {
            return true;
        }
        final ChunkStatus persistedStatus = this.cache.get(this.pos.x, this.pos.z).getPersistedStatus();
        if (persistedStatus != null && !persistedStatus.isBefore(this.targetStatus)) {
            final ChunkDependencies chunkDependencies = ChunkPyramid.LOADING_PYRAMID.getStepTo(this.targetStatus).accumulatedDependencies();
            for (int radius = chunkDependencies.getRadius(), i = this.pos.x - radius; i <= this.pos.x + radius; ++i) {
                for (int i2 = this.pos.z - radius; i2 <= this.pos.z + radius; ++i2) {
                    final int chessboardDistance = this.pos.getChessboardDistance(i, i2);
                    final ChunkStatus chunkStatus = chunkDependencies.get(chessboardDistance);
                    final ChunkStatus persistedStatus2 = this.cache.get(i, i2).getPersistedStatus();
                    if (persistedStatus2 == null || persistedStatus2.isBefore(chunkStatus)) {
                        return false;
                    }
                }
            }
            return true;
        }
        return false;
    }
    
    public GenerationChunkHolder getCenter() {
        return this.cache.get(this.pos.x, this.pos.z);
    }
    
    private void scheduleLayer(final ChunkStatus status, final boolean needsGeneration) {
        for (int radiusForLayer = this.getRadiusForLayer(status, needsGeneration), i = this.pos.x - radiusForLayer; i <= this.pos.x + radiusForLayer; ++i) {
            for (int i2 = this.pos.z - radiusForLayer; i2 <= this.pos.z + radiusForLayer; ++i2) {
                final GenerationChunkHolder generationChunkHolder = this.cache.get(i, i2);
                if (this.markedForCancellation || !this.scheduleChunkInLayer(status, needsGeneration, generationChunkHolder)) {
                    return;
                }
            }
        }
    }
    
    private int getRadiusForLayer(final ChunkStatus status, final boolean needsGeneration) {
        final ChunkPyramid chunkPyramid = needsGeneration ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
        return chunkPyramid.getStepTo(this.targetStatus).getAccumulatedRadiusOf(status);
    }
    
    private boolean scheduleChunkInLayer(final ChunkStatus status, final boolean needsGeneration, final GenerationChunkHolder chunk) {
        final ChunkStatus persistedStatus = chunk.getPersistedStatus();
        final boolean flag = persistedStatus != null && status.isAfter(persistedStatus);
        final ChunkPyramid chunkPyramid = flag ? ChunkPyramid.GENERATION_PYRAMID : ChunkPyramid.LOADING_PYRAMID;
        if (flag && !needsGeneration) {
            throw new IllegalStateException("Can't load chunk, but didn't expect to need to generate");
        }
        final CompletableFuture<ChunkResult<ChunkAccess>> completableFuture = chunk.applyStep(chunkPyramid.getStepTo(status), this.chunkMap, this.cache);
        final ChunkResult<ChunkAccess> chunkResult = completableFuture.getNow(null);
        if (chunkResult == null) {
            this.scheduledLayer.add(completableFuture);
            return true;
        }
        if (chunkResult.isSuccess()) {
            return true;
        }
        this.markForCancellation();
        return false;
    }
    
    private CompletableFuture<?> waitForScheduledLayer() {
        while (!this.scheduledLayer.isEmpty()) {
            final CompletableFuture<ChunkResult<ChunkAccess>> completableFuture = this.scheduledLayer.getLast();
            final ChunkResult<ChunkAccess> chunkResult = completableFuture.getNow(null);
            if (chunkResult == null) {
                return completableFuture;
            }
            this.scheduledLayer.removeLast();
            if (chunkResult.isSuccess()) {
                continue;
            }
            this.markForCancellation();
        }
        return null;
    }
}
