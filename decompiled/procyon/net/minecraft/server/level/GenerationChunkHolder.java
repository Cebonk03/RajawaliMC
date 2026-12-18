// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.util.VisibleForDebug;
import com.mojang.datafixers.util.Pair;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.ChunkPos;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.util.List;

public abstract class GenerationChunkHolder
{
    private static final List<ChunkStatus> CHUNK_STATUSES;
    private static final ChunkResult<ChunkAccess> NOT_DONE_YET;
    public static final ChunkResult<ChunkAccess> UNLOADED_CHUNK;
    public static final CompletableFuture<ChunkResult<ChunkAccess>> UNLOADED_CHUNK_FUTURE;
    protected final ChunkPos pos;
    
    public GenerationChunkHolder(final ChunkPos pos) {
        this.pos = pos;
        if (!pos.isValid()) {
            throw new IllegalStateException("Trying to create chunk out of reasonable bounds: " + String.valueOf(pos));
        }
    }
    
    public CompletableFuture<ChunkResult<ChunkAccess>> scheduleChunkGenerationTask(final ChunkStatus targetStatus, final ChunkMap chunkMap) {
        throw new UnsupportedOperationException();
    }
    
    CompletableFuture<ChunkResult<ChunkAccess>> applyStep(final ChunkStep step, final GeneratingChunkMap chunkMap, final StaticCache2D<GenerationChunkHolder> cache) {
        throw new UnsupportedOperationException();
    }
    
    protected void updateHighestAllowedStatus(final ChunkMap chunkMap) {
        throw new UnsupportedOperationException();
    }
    
    public void replaceProtoChunk(final ImposterProtoChunk chunk) {
        throw new UnsupportedOperationException();
    }
    
    void removeTask(final ChunkGenerationTask task) {
        throw new UnsupportedOperationException();
    }
    
    private void rescheduleChunkTask(final ChunkMap chunkMap, final ChunkStatus targetStatus) {
        throw new UnsupportedOperationException();
    }
    
    private CompletableFuture<ChunkResult<ChunkAccess>> getOrCreateFuture(final ChunkStatus targetStatus) {
        throw new UnsupportedOperationException();
    }
    
    private void failAndClearPendingFuturesBetween(final ChunkStatus highestAllowableStatus, final ChunkStatus currentStatus) {
        throw new UnsupportedOperationException();
    }
    
    private void failAndClearPendingFuture(final int status, final CompletableFuture<ChunkResult<ChunkAccess>> future) {
        throw new UnsupportedOperationException();
    }
    
    private void completeFuture(final ChunkStatus targetStatus, final ChunkAccess chunkAccess) {
        throw new UnsupportedOperationException();
    }
    
    private ChunkStatus findHighestStatusWithPendingFuture(final ChunkStatus generationStatus) {
        throw new UnsupportedOperationException();
    }
    
    private boolean acquireStatusBump(final ChunkStatus status) {
        throw new UnsupportedOperationException();
    }
    
    private boolean isStatusDisallowed(final ChunkStatus status) {
        throw new UnsupportedOperationException();
    }
    
    protected abstract void addSaveDependency(final CompletableFuture<?> p0);
    
    public void increaseGenerationRefCount() {
        throw new UnsupportedOperationException();
    }
    
    public void decreaseGenerationRefCount() {
        throw new UnsupportedOperationException();
    }
    
    public ChunkAccess getChunkIfPresentUnchecked(final ChunkStatus status) {
        return ((ChunkSystemChunkHolder)this).moonrise$getRealChunkHolder().getChunkIfPresentUnchecked(status);
    }
    
    public ChunkAccess getChunkIfPresent(final ChunkStatus status) {
        return ((ChunkSystemChunkHolder)this).moonrise$getRealChunkHolder().getChunkIfPresent(status);
    }
    
    public ChunkAccess getLatestChunk() {
        final NewChunkHolder.ChunkCompletion lastCompletion = ((ChunkSystemChunkHolder)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
        return (lastCompletion == null) ? null : lastCompletion.chunk();
    }
    
    public ChunkStatus getPersistedStatus() {
        final ChunkAccess chunk = this.getLatestChunk();
        return (chunk == null) ? null : chunk.getPersistedStatus();
    }
    
    public ChunkPos getPos() {
        return this.pos;
    }
    
    public FullChunkStatus getFullStatus() {
        return ((ChunkSystemChunkHolder)this).moonrise$getRealChunkHolder().getChunkStatus();
    }
    
    public abstract int getTicketLevel();
    
    public abstract int getQueueLevel();
    
    @VisibleForDebug
    public List<Pair<ChunkStatus, CompletableFuture<ChunkResult<ChunkAccess>>>> getAllFutures() {
        throw new UnsupportedOperationException();
    }
    
    @VisibleForDebug
    public ChunkStatus getLatestStatus() {
        final NewChunkHolder.ChunkCompletion lastCompletion = ((ChunkSystemChunkHolder)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
        return (lastCompletion == null) ? null : lastCompletion.genStatus();
    }
    
    static {
        CHUNK_STATUSES = ChunkStatus.getStatusList();
        NOT_DONE_YET = ChunkResult.error("Not done yet");
        UNLOADED_CHUNK = ChunkResult.error("Unloaded chunk");
        UNLOADED_CHUNK_FUTURE = CompletableFuture.completedFuture(GenerationChunkHolder.UNLOADED_CHUNK);
    }
}
