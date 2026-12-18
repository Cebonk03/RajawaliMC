// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.world.level.chunk.DataLayer;
import java.util.Objects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.core.SectionPos;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.core.BlockPos;

public final class SkyLightEngine extends LightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, SkyLightSectionStorage>
{
    private static final long REMOVE_TOP_SKY_SOURCE_ENTRY;
    private static final long REMOVE_SKY_SOURCE_ENTRY;
    private static final long ADD_SKY_SOURCE_ENTRY;
    private final BlockPos.MutableBlockPos mutablePos;
    private final ChunkSkyLightSources emptyChunkSources;
    
    public SkyLightEngine(final LightChunkGetter chunkSource) {
        this(chunkSource, new SkyLightSectionStorage(chunkSource));
    }
    
    @VisibleForTesting
    protected SkyLightEngine(final LightChunkGetter chunkSource, final SkyLightSectionStorage sectionStorage) {
        super(chunkSource, sectionStorage);
        this.mutablePos = new BlockPos.MutableBlockPos();
        this.emptyChunkSources = new ChunkSkyLightSources(chunkSource.getLevel());
    }
    
    private static boolean isSourceLevel(final int level) {
        return level == 15;
    }
    
    private int getLowestSourceY(final int x, final int z, final int defaultReturnValue) {
        final ChunkSkyLightSources chunkSources = this.getChunkSources(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        return (chunkSources == null) ? defaultReturnValue : chunkSources.getLowestSourceY(SectionPos.sectionRelative(x), SectionPos.sectionRelative(z));
    }
    
    private ChunkSkyLightSources getChunkSources(final int chunkX, final int chunkZ) {
        final LightChunk chunkForLighting = super.chunkSource.getChunkForLighting(chunkX, chunkZ);
        return (chunkForLighting != null) ? chunkForLighting.getSkyLightSources() : null;
    }
    
    @Override
    protected void checkNode(final long pos) {
        final int x = BlockPos.getX(pos);
        final int y = BlockPos.getY(pos);
        final int z = BlockPos.getZ(pos);
        final long packedSectionPos = SectionPos.blockToSection(pos);
        final int i = ((SkyLightSectionStorage)super.storage).lightOnInSection(packedSectionPos) ? this.getLowestSourceY(x, z, Integer.MAX_VALUE) : Integer.MAX_VALUE;
        if (i != Integer.MAX_VALUE) {
            this.updateSourcesInColumn(x, z, i);
        }
        if (((SkyLightSectionStorage)super.storage).storingLightForSection(packedSectionPos)) {
            final boolean flag = y >= i;
            if (flag) {
                this.enqueueDecrease(pos, SkyLightEngine.REMOVE_SKY_SOURCE_ENTRY);
                this.enqueueIncrease(pos, SkyLightEngine.ADD_SKY_SOURCE_ENTRY);
            }
            else {
                final int storedLevel = ((SkyLightSectionStorage)super.storage).getStoredLevel(pos);
                if (storedLevel > 0) {
                    ((SkyLightSectionStorage)super.storage).setStoredLevel(pos, 0);
                    this.enqueueDecrease(pos, QueueEntry.decreaseAllDirections(storedLevel));
                }
                else {
                    this.enqueueDecrease(pos, LightEngine.PULL_LIGHT_IN_ENTRY);
                }
            }
        }
    }
    
    private void updateSourcesInColumn(final int x, final int z, final int lowestY) {
        final int blockPosCoord = SectionPos.sectionToBlockCoord(((SkyLightSectionStorage)super.storage).getBottomSectionY());
        this.removeSourcesBelow(x, z, lowestY, blockPosCoord);
        this.addSourcesAbove(x, z, lowestY, blockPosCoord);
    }
    
    private void removeSourcesBelow(final int x, final int z, final int minY, final int bottomSectionY) {
        if (minY > bottomSectionY) {
            final int sectionPosX = SectionPos.blockToSectionCoord(x);
            final int sectionPosZ = SectionPos.blockToSectionCoord(z);
            final int i = minY - 1;
            for (int sectionPosCoord = SectionPos.blockToSectionCoord(i); ((SkyLightSectionStorage)super.storage).hasLightDataAtOrBelow(sectionPosCoord); --sectionPosCoord) {
                if (((SkyLightSectionStorage)super.storage).storingLightForSection(SectionPos.asLong(sectionPosX, sectionPosCoord, sectionPosZ))) {
                    final int blockPosCoord = SectionPos.sectionToBlockCoord(sectionPosCoord);
                    final int i2 = blockPosCoord + 15;
                    for (int min = Math.min(i2, i); min >= blockPosCoord; --min) {
                        final long packedBlockPos = BlockPos.asLong(x, min, z);
                        if (!isSourceLevel(((SkyLightSectionStorage)super.storage).getStoredLevel(packedBlockPos))) {
                            return;
                        }
                        ((SkyLightSectionStorage)super.storage).setStoredLevel(packedBlockPos, 0);
                        this.enqueueDecrease(packedBlockPos, (min == minY - 1) ? SkyLightEngine.REMOVE_TOP_SKY_SOURCE_ENTRY : SkyLightEngine.REMOVE_SKY_SOURCE_ENTRY);
                    }
                }
            }
        }
    }
    
    private void addSourcesAbove(final int x, final int z, final int maxY, final int bottomSectionY) {
        final int sectionPosX = SectionPos.blockToSectionCoord(x);
        final int sectionPosZ = SectionPos.blockToSectionCoord(z);
        final int max = Math.max(Math.max(this.getLowestSourceY(x - 1, z, Integer.MIN_VALUE), this.getLowestSourceY(x + 1, z, Integer.MIN_VALUE)), Math.max(this.getLowestSourceY(x, z - 1, Integer.MIN_VALUE), this.getLowestSourceY(x, z + 1, Integer.MIN_VALUE)));
        final int max2 = Math.max(maxY, bottomSectionY);
        for (long packedSectionPos = SectionPos.asLong(sectionPosX, SectionPos.blockToSectionCoord(max2), sectionPosZ); !((SkyLightSectionStorage)super.storage).isAboveData(packedSectionPos); packedSectionPos = SectionPos.offset(packedSectionPos, Direction.UP)) {
            if (((SkyLightSectionStorage)super.storage).storingLightForSection(packedSectionPos)) {
                final int blockPosY = SectionPos.sectionToBlockCoord(SectionPos.y(packedSectionPos));
                for (int i = blockPosY + 15, max3 = Math.max(blockPosY, max2); max3 <= i; ++max3) {
                    final long packedBlockPos = BlockPos.asLong(x, max3, z);
                    if (isSourceLevel(((SkyLightSectionStorage)super.storage).getStoredLevel(packedBlockPos))) {
                        return;
                    }
                    ((SkyLightSectionStorage)super.storage).setStoredLevel(packedBlockPos, 15);
                    if (max3 < max || max3 == maxY) {
                        this.enqueueIncrease(packedBlockPos, SkyLightEngine.ADD_SKY_SOURCE_ENTRY);
                    }
                }
            }
        }
    }
    
    @Override
    protected void propagateIncrease(final long packedPos, final long queueEntry, final int lightLevel) {
        BlockState blockState = null;
        final int i = this.countEmptySectionsBelowIfAtBorder(packedPos);
        for (final Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            if (QueueEntry.shouldPropagateInDirection(queueEntry, direction)) {
                final long offsetPackedBlockPos = BlockPos.offset(packedPos, direction);
                if (((SkyLightSectionStorage)super.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos))) {
                    final int storedLevel = ((SkyLightSectionStorage)super.storage).getStoredLevel(offsetPackedBlockPos);
                    final int i2 = lightLevel - 1;
                    if (i2 > storedLevel) {
                        this.mutablePos.set(offsetPackedBlockPos);
                        final BlockState state = this.getState(this.mutablePos);
                        final int i3 = lightLevel - this.getOpacity(state);
                        if (i3 > storedLevel) {
                            if (blockState == null) {
                                blockState = (QueueEntry.isFromEmptyShape(queueEntry) ? Blocks.AIR.defaultBlockState() : this.getState(this.mutablePos.set(packedPos)));
                            }
                            if (!this.shapeOccludes(blockState, state, direction)) {
                                ((SkyLightSectionStorage)super.storage).setStoredLevel(offsetPackedBlockPos, i3);
                                if (i3 > 1) {
                                    this.enqueueIncrease(offsetPackedBlockPos, QueueEntry.increaseSkipOneDirection(i3, LightEngine.isEmptyShape(state), direction.getOpposite()));
                                }
                                this.propagateFromEmptySections(offsetPackedBlockPos, direction, i3, true, i);
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected void propagateDecrease(final long packedPos, final long lightLevel) {
        final int i = this.countEmptySectionsBelowIfAtBorder(packedPos);
        final int fromLevel = QueueEntry.getFromLevel(lightLevel);
        for (final Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            if (QueueEntry.shouldPropagateInDirection(lightLevel, direction)) {
                final long offsetPackedBlockPos = BlockPos.offset(packedPos, direction);
                if (((SkyLightSectionStorage)super.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos))) {
                    final int storedLevel = ((SkyLightSectionStorage)super.storage).getStoredLevel(offsetPackedBlockPos);
                    if (storedLevel != 0) {
                        if (storedLevel <= fromLevel - 1) {
                            ((SkyLightSectionStorage)super.storage).setStoredLevel(offsetPackedBlockPos, 0);
                            this.enqueueDecrease(offsetPackedBlockPos, QueueEntry.decreaseSkipOneDirection(storedLevel, direction.getOpposite()));
                            this.propagateFromEmptySections(offsetPackedBlockPos, direction, storedLevel, false, i);
                        }
                        else {
                            this.enqueueIncrease(offsetPackedBlockPos, QueueEntry.increaseOnlyOneDirection(storedLevel, false, direction.getOpposite()));
                        }
                    }
                }
            }
        }
    }
    
    private int countEmptySectionsBelowIfAtBorder(final long packedPos) {
        final int y = BlockPos.getY(packedPos);
        final int relativeBlockPosY = SectionPos.sectionRelative(y);
        if (relativeBlockPosY != 0) {
            return 0;
        }
        final int x = BlockPos.getX(packedPos);
        final int z = BlockPos.getZ(packedPos);
        final int relativeBlockPosX = SectionPos.sectionRelative(x);
        final int relativeBlockPosZ = SectionPos.sectionRelative(z);
        if (relativeBlockPosX != 0 && relativeBlockPosX != 15 && relativeBlockPosZ != 0 && relativeBlockPosZ != 15) {
            return 0;
        }
        int sectionPosX;
        int sectionPosY;
        int sectionPosZ;
        int i;
        for (sectionPosX = SectionPos.blockToSectionCoord(x), sectionPosY = SectionPos.blockToSectionCoord(y), sectionPosZ = SectionPos.blockToSectionCoord(z), i = 0; !((SkyLightSectionStorage)super.storage).storingLightForSection(SectionPos.asLong(sectionPosX, sectionPosY - i - 1, sectionPosZ)) && ((SkyLightSectionStorage)super.storage).hasLightDataAtOrBelow(sectionPosY - i - 1); ++i) {}
        return i;
    }
    
    private void propagateFromEmptySections(final long packedPos, final Direction direction, final int level, final boolean shouldIncrease, final int emptySections) {
        if (emptySections != 0) {
            final int x = BlockPos.getX(packedPos);
            final int z = BlockPos.getZ(packedPos);
            if (crossedSectionEdge(direction, SectionPos.sectionRelative(x), SectionPos.sectionRelative(z))) {
                final int y = BlockPos.getY(packedPos);
                final int sectionPosX = SectionPos.blockToSectionCoord(x);
                final int sectionPosZ = SectionPos.blockToSectionCoord(z);
                for (int i = SectionPos.blockToSectionCoord(y) - 1, i2 = i - emptySections + 1; i >= i2; --i) {
                    if (!(!((SkyLightSectionStorage)super.storage).storingLightForSection(SectionPos.asLong(sectionPosX, i, sectionPosZ)))) {
                        final int blockPosCoord = SectionPos.sectionToBlockCoord(i);
                        for (int i3 = 15; i3 >= 0; --i3) {
                            final long packedBlockPos = BlockPos.asLong(x, blockPosCoord + i3, z);
                            if (shouldIncrease) {
                                ((SkyLightSectionStorage)super.storage).setStoredLevel(packedBlockPos, level);
                                if (level > 1) {
                                    this.enqueueIncrease(packedBlockPos, QueueEntry.increaseSkipOneDirection(level, true, direction.getOpposite()));
                                }
                            }
                            else {
                                ((SkyLightSectionStorage)super.storage).setStoredLevel(packedBlockPos, 0);
                                this.enqueueDecrease(packedBlockPos, QueueEntry.decreaseSkipOneDirection(level, direction.getOpposite()));
                            }
                        }
                    }
                }
            }
        }
    }
    
    private static boolean crossedSectionEdge(final Direction direction, final int x, final int z) {
        return switch (direction) {
            case NORTH -> z == 15;
            case SOUTH -> z == 0;
            case WEST -> x == 15;
            case EAST -> x == 0;
            default -> false;
        };
    }
    
    @Override
    public void setLightEnabled(final ChunkPos chunkPos, final boolean lightEnabled) {
        super.setLightEnabled(chunkPos, lightEnabled);
        if (lightEnabled) {
            final ChunkSkyLightSources chunkSkyLightSources = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x, chunkPos.z), this.emptyChunkSources);
            final int i = chunkSkyLightSources.getHighestLowestSourceY() - 1;
            final int i2 = SectionPos.blockToSectionCoord(i) + 1;
            final long zeroNode = SectionPos.getZeroNode(chunkPos.x, chunkPos.z);
            final int topSectionY = ((SkyLightSectionStorage)super.storage).getTopSectionY(zeroNode);
            for (int max = Math.max(((SkyLightSectionStorage)super.storage).getBottomSectionY(), i2), i3 = topSectionY - 1; i3 >= max; --i3) {
                final DataLayer dataLayerToWrite = ((SkyLightSectionStorage)super.storage).getDataLayerToWrite(SectionPos.asLong(chunkPos.x, i3, chunkPos.z));
                if (dataLayerToWrite != null && dataLayerToWrite.isEmpty()) {
                    dataLayerToWrite.fill(15);
                }
            }
        }
    }
    
    @Override
    public void propagateLightSources(final ChunkPos chunkPos) {
        final long zeroNode = SectionPos.getZeroNode(chunkPos.x, chunkPos.z);
        ((SkyLightSectionStorage)super.storage).setLightEnabled(zeroNode, true);
        final ChunkSkyLightSources chunkSkyLightSources = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x, chunkPos.z), this.emptyChunkSources);
        final ChunkSkyLightSources chunkSkyLightSources2 = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x, chunkPos.z - 1), this.emptyChunkSources);
        final ChunkSkyLightSources chunkSkyLightSources3 = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x, chunkPos.z + 1), this.emptyChunkSources);
        final ChunkSkyLightSources chunkSkyLightSources4 = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x - 1, chunkPos.z), this.emptyChunkSources);
        final ChunkSkyLightSources chunkSkyLightSources5 = Objects.requireNonNullElse(this.getChunkSources(chunkPos.x + 1, chunkPos.z), this.emptyChunkSources);
        final int topSectionY = ((SkyLightSectionStorage)super.storage).getTopSectionY(zeroNode);
        final int bottomSectionY = ((SkyLightSectionStorage)super.storage).getBottomSectionY();
        final int blockPosX = SectionPos.sectionToBlockCoord(chunkPos.x);
        final int blockPosZ = SectionPos.sectionToBlockCoord(chunkPos.z);
        for (int i = topSectionY - 1; i >= bottomSectionY; --i) {
            final long packedSectionPos = SectionPos.asLong(chunkPos.x, i, chunkPos.z);
            final DataLayer dataLayerToWrite = ((SkyLightSectionStorage)super.storage).getDataLayerToWrite(packedSectionPos);
            if (dataLayerToWrite != null) {
                final int blockPosCoord = SectionPos.sectionToBlockCoord(i);
                final int i2 = blockPosCoord + 15;
                boolean flag = false;
                for (int i3 = 0; i3 < 16; ++i3) {
                    for (int i4 = 0; i4 < 16; ++i4) {
                        final int lowestSourceY = chunkSkyLightSources.getLowestSourceY(i4, i3);
                        if (lowestSourceY <= i2) {
                            final int i5 = (i3 == 0) ? chunkSkyLightSources2.getLowestSourceY(i4, 15) : chunkSkyLightSources.getLowestSourceY(i4, i3 - 1);
                            final int i6 = (i3 == 15) ? chunkSkyLightSources3.getLowestSourceY(i4, 0) : chunkSkyLightSources.getLowestSourceY(i4, i3 + 1);
                            final int i7 = (i4 == 0) ? chunkSkyLightSources4.getLowestSourceY(15, i3) : chunkSkyLightSources.getLowestSourceY(i4 - 1, i3);
                            final int i8 = (i4 == 15) ? chunkSkyLightSources5.getLowestSourceY(0, i3) : chunkSkyLightSources.getLowestSourceY(i4 + 1, i3);
                            final int max = Math.max(Math.max(i5, i6), Math.max(i7, i8));
                            for (int i9 = i2; i9 >= Math.max(blockPosCoord, lowestSourceY); --i9) {
                                dataLayerToWrite.set(i4, SectionPos.sectionRelative(i9), i3, 15);
                                if (i9 == lowestSourceY || i9 < max) {
                                    final long packedBlockPos = BlockPos.asLong(blockPosX + i4, i9, blockPosZ + i3);
                                    this.enqueueIncrease(packedBlockPos, QueueEntry.increaseSkySourceInDirections(i9 == lowestSourceY, i9 < i5, i9 < i6, i9 < i7, i9 < i8));
                                }
                            }
                            if (lowestSourceY < blockPosCoord) {
                                flag = true;
                            }
                        }
                    }
                }
                if (!flag) {
                    break;
                }
            }
        }
    }
    
    static {
        REMOVE_TOP_SKY_SOURCE_ENTRY = QueueEntry.decreaseAllDirections(15);
        REMOVE_SKY_SOURCE_ENTRY = QueueEntry.decreaseSkipOneDirection(15, Direction.UP);
        ADD_SKY_SOURCE_ENTRY = QueueEntry.increaseSkipOneDirection(15, false, Direction.UP);
    }
}
