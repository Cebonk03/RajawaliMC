// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.world.level.chunk.DataLayer;
import java.util.Arrays;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.core.Direction;

public abstract class LightEngine<M extends DataLayerStorageMap<M>, S extends LayerLightSectionStorage<M>> implements LayerLightEventListener
{
    public static final int MAX_LEVEL = 15;
    protected static final int MIN_OPACITY = 1;
    protected static final long PULL_LIGHT_IN_ENTRY;
    private static final int MIN_QUEUE_SIZE = 512;
    protected static final Direction[] PROPAGATION_DIRECTIONS;
    protected final LightChunkGetter chunkSource;
    protected final S storage;
    private final LongOpenHashSet blockNodesToCheck;
    private final LongArrayFIFOQueue decreaseQueue;
    private final LongArrayFIFOQueue increaseQueue;
    private static final int CACHE_SIZE = 2;
    private final long[] lastChunkPos;
    private final LightChunk[] lastChunk;
    
    protected LightEngine(final LightChunkGetter chunkSource, final S storage) {
        this.blockNodesToCheck = new LongOpenHashSet(512, 0.5f);
        this.decreaseQueue = new LongArrayFIFOQueue();
        this.increaseQueue = new LongArrayFIFOQueue();
        this.lastChunkPos = new long[2];
        this.lastChunk = new LightChunk[2];
        this.chunkSource = chunkSource;
        this.storage = storage;
        this.clearChunkCache();
    }
    
    public static boolean hasDifferentLightProperties(final BlockState state1, final BlockState state2) {
        return state2 != state1 && (state2.getLightBlock() != state1.getLightBlock() || state2.getLightEmission() != state1.getLightEmission() || state2.useShapeForLightOcclusion() || state1.useShapeForLightOcclusion());
    }
    
    public static int getLightBlockInto(final BlockState state1, final BlockState state2, final Direction direction, final int defaultReturnValue) {
        final boolean isEmptyShape = isEmptyShape(state1);
        final boolean isEmptyShape2 = isEmptyShape(state2);
        if (isEmptyShape && isEmptyShape2) {
            return defaultReturnValue;
        }
        final VoxelShape voxelShape = isEmptyShape ? Shapes.empty() : state1.getOcclusionShape();
        final VoxelShape voxelShape2 = isEmptyShape2 ? Shapes.empty() : state2.getOcclusionShape();
        return Shapes.mergedFaceOccludes(voxelShape, voxelShape2, direction) ? 16 : defaultReturnValue;
    }
    
    public static VoxelShape getOcclusionShape(final BlockState state, final Direction direction) {
        return isEmptyShape(state) ? Shapes.empty() : state.getFaceOcclusionShape(direction);
    }
    
    protected static boolean isEmptyShape(final BlockState state) {
        return !state.canOcclude() || !state.useShapeForLightOcclusion();
    }
    
    protected BlockState getState(final BlockPos pos) {
        final int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
        final LightChunk chunk = this.getChunk(sectionPosX, sectionPosZ);
        return (chunk == null) ? Blocks.BEDROCK.defaultBlockState() : chunk.getBlockState(pos);
    }
    
    protected int getOpacity(final BlockState state) {
        return Math.max(1, state.getLightBlock());
    }
    
    protected boolean shapeOccludes(final BlockState state1, final BlockState state2, final Direction direction) {
        final VoxelShape occlusionShape = getOcclusionShape(state1, direction);
        final VoxelShape occlusionShape2 = getOcclusionShape(state2, direction.getOpposite());
        return Shapes.faceShapeOccludes(occlusionShape, occlusionShape2);
    }
    
    protected LightChunk getChunk(final int x, final int z) {
        final long packedChunkPos = ChunkPos.asLong(x, z);
        for (int i = 0; i < 2; ++i) {
            if (packedChunkPos == this.lastChunkPos[i]) {
                return this.lastChunk[i];
            }
        }
        final LightChunk chunkForLighting = this.chunkSource.getChunkForLighting(x, z);
        for (int i2 = 1; i2 > 0; --i2) {
            this.lastChunkPos[i2] = this.lastChunkPos[i2 - 1];
            this.lastChunk[i2] = this.lastChunk[i2 - 1];
        }
        this.lastChunkPos[0] = packedChunkPos;
        return this.lastChunk[0] = chunkForLighting;
    }
    
    private void clearChunkCache() {
        Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
        Arrays.fill(this.lastChunk, null);
    }
    
    @Override
    public void checkBlock(final BlockPos pos) {
        this.blockNodesToCheck.add(pos.asLong());
    }
    
    public void queueSectionData(final long sectionPos, final DataLayer data) {
        this.storage.queueSectionData(sectionPos, data);
    }
    
    public void retainData(final ChunkPos chunkPos, final boolean retainData) {
        this.storage.retainData(SectionPos.getZeroNode(chunkPos.x, chunkPos.z), retainData);
    }
    
    @Override
    public void updateSectionStatus(final SectionPos pos, final boolean isQueueEmpty) {
        this.storage.updateSectionStatus(pos.asLong(), isQueueEmpty);
    }
    
    @Override
    public void setLightEnabled(final ChunkPos chunkPos, final boolean lightEnabled) {
        this.storage.setLightEnabled(SectionPos.getZeroNode(chunkPos.x, chunkPos.z), lightEnabled);
    }
    
    @Override
    public int runLightUpdates() {
        final LongIterator longIterator = this.blockNodesToCheck.iterator();
        while (longIterator.hasNext()) {
            this.checkNode(longIterator.nextLong());
        }
        this.blockNodesToCheck.clear();
        this.blockNodesToCheck.trim(512);
        int i = 0;
        i += this.propagateDecreases();
        i += this.propagateIncreases();
        this.clearChunkCache();
        this.storage.markNewInconsistencies(this);
        this.storage.swapSectionMap();
        return i;
    }
    
    private int propagateIncreases() {
        int i = 0;
        while (!this.increaseQueue.isEmpty()) {
            final long l = this.increaseQueue.dequeueLong();
            final long l2 = this.increaseQueue.dequeueLong();
            int storedLevel = this.storage.getStoredLevel(l);
            final int fromLevel = QueueEntry.getFromLevel(l2);
            if (QueueEntry.isIncreaseFromEmission(l2) && storedLevel < fromLevel) {
                this.storage.setStoredLevel(l, fromLevel);
                storedLevel = fromLevel;
            }
            if (storedLevel == fromLevel) {
                this.propagateIncrease(l, l2, storedLevel);
            }
            ++i;
        }
        return i;
    }
    
    private int propagateDecreases() {
        int i = 0;
        while (!this.decreaseQueue.isEmpty()) {
            final long l = this.decreaseQueue.dequeueLong();
            final long l2 = this.decreaseQueue.dequeueLong();
            this.propagateDecrease(l, l2);
            ++i;
        }
        return i;
    }
    
    protected void enqueueDecrease(final long packedPos1, final long packedPos2) {
        this.decreaseQueue.enqueue(packedPos1);
        this.decreaseQueue.enqueue(packedPos2);
    }
    
    protected void enqueueIncrease(final long packedPos1, final long packedPos2) {
        this.increaseQueue.enqueue(packedPos1);
        this.increaseQueue.enqueue(packedPos2);
    }
    
    @Override
    public boolean hasLightWork() {
        return this.storage.hasInconsistencies() || !this.blockNodesToCheck.isEmpty() || !this.decreaseQueue.isEmpty() || !this.increaseQueue.isEmpty();
    }
    
    @Override
    public DataLayer getDataLayerData(final SectionPos sectionPos) {
        return this.storage.getDataLayerData(sectionPos.asLong());
    }
    
    @Override
    public int getLightValue(final BlockPos pos) {
        return this.storage.getLightValue(pos.asLong());
    }
    
    public String getDebugData(final long sectionPos) {
        return this.getDebugSectionType(sectionPos).display();
    }
    
    public LayerLightSectionStorage.SectionType getDebugSectionType(final long sectionPos) {
        return this.storage.getDebugSectionType(sectionPos);
    }
    
    protected abstract void checkNode(final long p0);
    
    protected abstract void propagateIncrease(final long p0, final long p1, final int p2);
    
    protected abstract void propagateDecrease(final long p0, final long p1);
    
    static {
        PULL_LIGHT_IN_ENTRY = QueueEntry.decreaseAllDirections(1);
        PROPAGATION_DIRECTIONS = Direction.VALUES;
    }
    
    public static class QueueEntry
    {
        private static final int FROM_LEVEL_BITS = 4;
        private static final int DIRECTION_BITS = 6;
        private static final long LEVEL_MASK = 15L;
        private static final long DIRECTIONS_MASK = 1008L;
        private static final long FLAG_FROM_EMPTY_SHAPE = 1024L;
        private static final long FLAG_INCREASE_FROM_EMISSION = 2048L;
        
        public static long decreaseSkipOneDirection(final int level, final Direction direction) {
            final long l = withoutDirection(1008L, direction);
            return withLevel(l, level);
        }
        
        public static long decreaseAllDirections(final int level) {
            return withLevel(1008L, level);
        }
        
        public static long increaseLightFromEmission(final int level, final boolean fromEmptyShape) {
            long l = 1008L;
            l |= 0x800L;
            if (fromEmptyShape) {
                l |= 0x400L;
            }
            return withLevel(l, level);
        }
        
        public static long increaseSkipOneDirection(final int level, final boolean fromEmptyShape, final Direction direction) {
            long l = withoutDirection(1008L, direction);
            if (fromEmptyShape) {
                l |= 0x400L;
            }
            return withLevel(l, level);
        }
        
        public static long increaseOnlyOneDirection(final int level, final boolean fromEmptyShape, final Direction direction) {
            long l = 0L;
            if (fromEmptyShape) {
                l |= 0x400L;
            }
            l = withDirection(l, direction);
            return withLevel(l, level);
        }
        
        public static long increaseSkySourceInDirections(final boolean down, final boolean north, final boolean south, final boolean west, final boolean east) {
            long l = withLevel(0L, 15);
            if (down) {
                l = withDirection(l, Direction.DOWN);
            }
            if (north) {
                l = withDirection(l, Direction.NORTH);
            }
            if (south) {
                l = withDirection(l, Direction.SOUTH);
            }
            if (west) {
                l = withDirection(l, Direction.WEST);
            }
            if (east) {
                l = withDirection(l, Direction.EAST);
            }
            return l;
        }
        
        public static int getFromLevel(final long entry) {
            return (int)(entry & 0xFL);
        }
        
        public static boolean isFromEmptyShape(final long entry) {
            return (entry & 0x400L) != 0x0L;
        }
        
        public static boolean isIncreaseFromEmission(final long entry) {
            return (entry & 0x800L) != 0x0L;
        }
        
        public static boolean shouldPropagateInDirection(final long entry, final Direction direction) {
            return (entry & 1L << direction.ordinal() + 4) != 0x0L;
        }
        
        private static long withLevel(final long entry, final int level) {
            return (entry & 0xFFFFFFFFFFFFFFF0L) | ((long)level & 0xFL);
        }
        
        private static long withDirection(final long entry, final Direction direction) {
            return entry | 1L << direction.ordinal() + 4;
        }
        
        private static long withoutDirection(final long entry, final Direction direction) {
            return entry & ~(1L << direction.ordinal() + 4);
        }
    }
}
