// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

public abstract class ChunkTracker extends DynamicGraphMinFixedPoint
{
    protected ChunkTracker(final int firstQueuedLevel, final int width, final int height) {
        super(firstQueuedLevel, width, height);
    }
    
    @Override
    protected boolean isSource(final long pos) {
        return pos == ChunkPos.INVALID_CHUNK_POS;
    }
    
    @Override
    protected void checkNeighborsAfterUpdate(final long pos, final int level, final boolean isDecreasing) {
        if (!isDecreasing || level < super.levelCount - 2) {
            final ChunkPos chunkPos = new ChunkPos(pos);
            final int i = chunkPos.x;
            final int i2 = chunkPos.z;
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    final long packedChunkPos = ChunkPos.asLong(i + i3, i2 + i4);
                    if (packedChunkPos != pos) {
                        this.checkNeighbor(pos, packedChunkPos, level, isDecreasing);
                    }
                }
            }
        }
    }
    
    @Override
    protected int getComputedLevel(final long pos, final long excludedSourcePos, final int level) {
        int i = level;
        final ChunkPos chunkPos = new ChunkPos(pos);
        final int i2 = chunkPos.x;
        final int i3 = chunkPos.z;
        for (int i4 = -1; i4 <= 1; ++i4) {
            for (int i5 = -1; i5 <= 1; ++i5) {
                long packedChunkPos = ChunkPos.asLong(i2 + i4, i3 + i5);
                if (packedChunkPos == pos) {
                    packedChunkPos = ChunkPos.INVALID_CHUNK_POS;
                }
                if (packedChunkPos != excludedSourcePos) {
                    final int i6 = this.computeLevelFromNeighbor(packedChunkPos, pos, this.getLevel(packedChunkPos));
                    if (i > i6) {
                        i = i6;
                    }
                    if (i == 0) {
                        return i;
                    }
                }
            }
        }
        return i;
    }
    
    @Override
    protected int computeLevelFromNeighbor(final long startPos, final long endPos, final int startLevel) {
        return (startPos == ChunkPos.INVALID_CHUNK_POS) ? this.getLevelFromSource(endPos) : (startLevel + 1);
    }
    
    protected abstract int getLevelFromSource(final long p0);
    
    public void update(final long pos, final int level, final boolean isDecreasing) {
        this.checkEdge(ChunkPos.INVALID_CHUNK_POS, pos, level, isDecreasing);
    }
}
