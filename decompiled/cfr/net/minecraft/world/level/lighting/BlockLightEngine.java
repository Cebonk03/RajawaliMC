/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.lighting;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightSectionStorage;
import net.minecraft.world.level.lighting.LightEngine;

public final class BlockLightEngine
extends LightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage> {
    private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
    private static transient /* synthetic */ String igBtpeqcgc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockLightEngine(LightChunkGetter chunkSource) {
        this(chunkSource, new BlockLightSectionStorage(chunkSource));
    }

    @VisibleForTesting
    public BlockLightEngine(LightChunkGetter chunkSource, BlockLightSectionStorage storage) {
        super(chunkSource, storage);
    }

    @Override
    protected void checkNode(long packedPos) {
        long packedSectionPos = SectionPos.blockToSection(packedPos);
        if (((BlockLightSectionStorage)this.storage).storingLightForSection(packedSectionPos)) {
            int storedLevel;
            BlockState state = this.getState(this.mutablePos.set(packedPos));
            int emission = this.getEmission(packedPos, state);
            if (emission < (storedLevel = ((BlockLightSectionStorage)this.storage).getStoredLevel(packedPos))) {
                ((BlockLightSectionStorage)this.storage).setStoredLevel(packedPos, 0);
                this.enqueueDecrease(packedPos, LightEngine.QueueEntry.decreaseAllDirections(storedLevel));
            } else {
                this.enqueueDecrease(packedPos, LightEngine.PULL_LIGHT_IN_ENTRY);
            }
            if (emission > 0) {
                this.enqueueIncrease(packedPos, LightEngine.QueueEntry.increaseLightFromEmission(emission, BlockLightEngine.isEmptyShape(state)));
            }
        }
    }

    @Override
    protected void propagateIncrease(long packedPos, long queueEntry, int lightLevel) {
        BlockState blockState = null;
        for (Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            int storedLevel;
            int i;
            long offsetPackedBlockPos;
            if (!LightEngine.QueueEntry.shouldPropagateInDirection(queueEntry, direction) || !((BlockLightSectionStorage)this.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos = BlockPos.offset(packedPos, direction))) || (i = lightLevel - 1) <= (storedLevel = ((BlockLightSectionStorage)this.storage).getStoredLevel(offsetPackedBlockPos))) continue;
            this.mutablePos.set(offsetPackedBlockPos);
            BlockState state = this.getState(this.mutablePos);
            int i1 = lightLevel - this.getOpacity(state);
            if (i1 <= storedLevel) continue;
            if (blockState == null) {
                BlockState blockState2 = blockState = LightEngine.QueueEntry.isFromEmptyShape(queueEntry) ? Blocks.AIR.defaultBlockState() : this.getState(this.mutablePos.set(packedPos));
            }
            if (this.shapeOccludes(blockState, state, direction)) continue;
            ((BlockLightSectionStorage)this.storage).setStoredLevel(offsetPackedBlockPos, i1);
            if (i1 <= 1) continue;
            this.enqueueIncrease(offsetPackedBlockPos, LightEngine.QueueEntry.increaseSkipOneDirection(i1, BlockLightEngine.isEmptyShape(state), direction.getOpposite()));
        }
    }

    @Override
    protected void propagateDecrease(long packedPos, long lightLevel) {
        int fromLevel = LightEngine.QueueEntry.getFromLevel(lightLevel);
        for (Direction direction : LightEngine.PROPAGATION_DIRECTIONS) {
            int storedLevel;
            long offsetPackedBlockPos;
            if (!LightEngine.QueueEntry.shouldPropagateInDirection(lightLevel, direction) || !((BlockLightSectionStorage)this.storage).storingLightForSection(SectionPos.blockToSection(offsetPackedBlockPos = BlockPos.offset(packedPos, direction))) || (storedLevel = ((BlockLightSectionStorage)this.storage).getStoredLevel(offsetPackedBlockPos)) == 0) continue;
            if (storedLevel <= fromLevel - 1) {
                BlockState state = this.getState(this.mutablePos.set(offsetPackedBlockPos));
                int emission = this.getEmission(offsetPackedBlockPos, state);
                ((BlockLightSectionStorage)this.storage).setStoredLevel(offsetPackedBlockPos, 0);
                if (emission < storedLevel) {
                    this.enqueueDecrease(offsetPackedBlockPos, LightEngine.QueueEntry.decreaseSkipOneDirection(storedLevel, direction.getOpposite()));
                }
                if (emission <= 0) continue;
                this.enqueueIncrease(offsetPackedBlockPos, LightEngine.QueueEntry.increaseLightFromEmission(emission, BlockLightEngine.isEmptyShape(state)));
                continue;
            }
            this.enqueueIncrease(offsetPackedBlockPos, LightEngine.QueueEntry.increaseOnlyOneDirection(storedLevel, false, direction.getOpposite()));
        }
    }

    private int getEmission(long packedPos, BlockState state) {
        int lightEmission = state.getLightEmission();
        return lightEmission > 0 && ((BlockLightSectionStorage)this.storage).lightOnInSection(SectionPos.blockToSection(packedPos)) ? lightEmission : 0;
    }

    @Override
    public void propagateLightSources(ChunkPos chunkPos) {
        this.setLightEnabled(chunkPos, true);
        LightChunk chunkForLighting = this.chunkSource.getChunkForLighting(chunkPos.x, chunkPos.z);
        if (chunkForLighting != null) {
            chunkForLighting.findBlockLightSources((blockPos, blockState) -> {
                int lightEmission = blockState.getLightEmission();
                this.enqueueIncrease(blockPos.asLong(), LightEngine.QueueEntry.increaseLightFromEmission(lightEmission, BlockLightEngine.isEmptyShape(blockState)));
            });
        }
    }
}

