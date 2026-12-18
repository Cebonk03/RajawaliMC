// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.SectionPos;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.core.BlockPos;

public final class BlockLightEngine extends LightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage>
{
    private final BlockPos.MutableBlockPos mutablePos;
    
    public BlockLightEngine(final LightChunkGetter chunkSource) {
        this(chunkSource, new BlockLightSectionStorage(chunkSource));
    }
    
    @VisibleForTesting
    public BlockLightEngine(final LightChunkGetter chunkSource, final BlockLightSectionStorage storage) {
        super(chunkSource, storage);
        this.mutablePos = new BlockPos.MutableBlockPos();
    }
    
    @Override
    protected void checkNode(final long packedPos) {
        final long packedSectionPos = SectionPos.blockToSection(packedPos);
        if (((BlockLightSectionStorage)super.storage).storingLightForSection(packedSectionPos)) {
            final BlockState state = this.getState(this.mutablePos.set(packedPos));
            final int emission = this.getEmission(packedPos, state);
            final int storedLevel = ((BlockLightSectionStorage)super.storage).getStoredLevel(packedPos);
            if (emission < storedLevel) {
                ((BlockLightSectionStorage)super.storage).setStoredLevel(packedPos, 0);
                this.enqueueDecrease(packedPos, QueueEntry.decreaseAllDirections(storedLevel));
            }
            else {
                this.enqueueDecrease(packedPos, LightEngine.PULL_LIGHT_IN_ENTRY);
            }
            if (emission > 0) {
                this.enqueueIncrease(packedPos, QueueEntry.increaseLightFromEmission(emission, LightEngine.isEmptyShape(state)));
            }
        }
    }
    
    @Override
    protected void propagateIncrease(final long packedPos, final long queueEntry, final int lightLevel) {
        BlockState blockState = null;
        for (final Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            if (QueueEntry.shouldPropagateInDirection(queueEntry, direction)) {
                final long offsetPackedBlockPos = BlockPos.offset(packedPos, direction);
                if (((BlockLightSectionStorage)super.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos))) {
                    final int storedLevel = ((BlockLightSectionStorage)super.storage).getStoredLevel(offsetPackedBlockPos);
                    final int i = lightLevel - 1;
                    if (i > storedLevel) {
                        this.mutablePos.set(offsetPackedBlockPos);
                        final BlockState state = this.getState(this.mutablePos);
                        final int i2 = lightLevel - this.getOpacity(state);
                        if (i2 > storedLevel) {
                            if (blockState == null) {
                                blockState = (QueueEntry.isFromEmptyShape(queueEntry) ? Blocks.AIR.defaultBlockState() : this.getState(this.mutablePos.set(packedPos)));
                            }
                            if (!this.shapeOccludes(blockState, state, direction)) {
                                ((BlockLightSectionStorage)super.storage).setStoredLevel(offsetPackedBlockPos, i2);
                                if (i2 > 1) {
                                    this.enqueueIncrease(offsetPackedBlockPos, QueueEntry.increaseSkipOneDirection(i2, LightEngine.isEmptyShape(state), direction.getOpposite()));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected void propagateDecrease(final long packedPos, final long lightLevel) {
        final int fromLevel = QueueEntry.getFromLevel(lightLevel);
        for (final Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            if (QueueEntry.shouldPropagateInDirection(lightLevel, direction)) {
                final long offsetPackedBlockPos = BlockPos.offset(packedPos, direction);
                if (((BlockLightSectionStorage)super.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos))) {
                    final int storedLevel = ((BlockLightSectionStorage)super.storage).getStoredLevel(offsetPackedBlockPos);
                    if (storedLevel != 0) {
                        if (storedLevel <= fromLevel - 1) {
                            final BlockState state = this.getState(this.mutablePos.set(offsetPackedBlockPos));
                            final int emission = this.getEmission(offsetPackedBlockPos, state);
                            ((BlockLightSectionStorage)super.storage).setStoredLevel(offsetPackedBlockPos, 0);
                            if (emission < storedLevel) {
                                this.enqueueDecrease(offsetPackedBlockPos, QueueEntry.decreaseSkipOneDirection(storedLevel, direction.getOpposite()));
                            }
                            if (emission > 0) {
                                this.enqueueIncrease(offsetPackedBlockPos, QueueEntry.increaseLightFromEmission(emission, LightEngine.isEmptyShape(state)));
                            }
                        }
                        else {
                            this.enqueueIncrease(offsetPackedBlockPos, QueueEntry.increaseOnlyOneDirection(storedLevel, false, direction.getOpposite()));
                        }
                    }
                }
            }
        }
    }
    
    private int getEmission(final long packedPos, final BlockState state) {
        final int lightEmission = state.getLightEmission();
        return (lightEmission > 0 && ((BlockLightSectionStorage)super.storage).lightOnInSection(SectionPos.blockToSection(packedPos))) ? lightEmission : 0;
    }
    
    @Override
    public void propagateLightSources(final ChunkPos chunkPos) {
        this.setLightEnabled(chunkPos, true);
        final LightChunk chunkForLighting = super.chunkSource.getChunkForLighting(chunkPos.x, chunkPos.z);
        if (chunkForLighting != null) {
            chunkForLighting.findBlockLightSources((blockPos, blockState) -> {
                final int lightEmission = blockState.getLightEmission();
                this.enqueueIncrease(blockPos.asLong(), QueueEntry.increaseLightFromEmission(lightEmission, LightEngine.isEmptyShape(blockState)));
            });
        }
    }
}
