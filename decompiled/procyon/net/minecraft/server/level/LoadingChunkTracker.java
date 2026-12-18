// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.TicketStorage;

class LoadingChunkTracker extends ChunkTracker
{
    private static final int MAX_LEVEL;
    private final DistanceManager distanceManager;
    private final TicketStorage ticketStorage;
    
    public LoadingChunkTracker(final DistanceManager distanceManager, final TicketStorage ticketStorage) {
        super(LoadingChunkTracker.MAX_LEVEL + 1, 16, 256);
        this.distanceManager = distanceManager;
        (this.ticketStorage = ticketStorage).setLoadingChunkUpdatedListener(this::update);
    }
    
    @Override
    protected int getLevelFromSource(final long pos) {
        return this.ticketStorage.getTicketLevelAt(pos, false);
    }
    
    @Override
    protected int getLevel(final long chunkPos) {
        if (!this.distanceManager.isChunkToRemove(chunkPos)) {
            final ChunkHolder chunk = this.distanceManager.getChunk(chunkPos);
            if (chunk != null) {
                return chunk.getTicketLevel();
            }
        }
        return LoadingChunkTracker.MAX_LEVEL;
    }
    
    @Override
    protected void setLevel(final long chunkPos, final int level) {
        ChunkHolder chunk = this.distanceManager.getChunk(chunkPos);
        final int i = (chunk == null) ? LoadingChunkTracker.MAX_LEVEL : chunk.getTicketLevel();
        if (i != level) {
            chunk = this.distanceManager.updateChunkScheduling(chunkPos, level, chunk, i);
            if (chunk != null) {}
        }
    }
    
    public int runDistanceUpdates(final int toUpdateCount) {
        return this.runUpdates(toUpdateCount);
    }
    
    static {
        MAX_LEVEL = ChunkLevel.MAX_LEVEL + 1;
    }
}
