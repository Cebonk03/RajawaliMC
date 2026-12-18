// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.BlockState;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.core.BlockPos;

public final class BlockStarLightEngine extends StarLightEngine
{
    protected final BlockPos.MutableBlockPos recalcCenterPos;
    
    public BlockStarLightEngine() {
        super(false);
        this.recalcCenterPos = new BlockPos.MutableBlockPos();
    }
    
    @Override
    protected boolean[] getEmptinessMap(final ChunkAccess chunk) {
        return chunk.starlight$getBlockEmptinessMap();
    }
    
    @Override
    protected void setEmptinessMap(final ChunkAccess chunk, final boolean[] to) {
        chunk.starlight$setBlockEmptinessMap(to);
    }
    
    @Override
    protected SWMRNibbleArray[] getNibblesOnChunk(final ChunkAccess chunk) {
        return chunk.starlight$getBlockNibbles();
    }
    
    @Override
    protected void setNibbles(final ChunkAccess chunk, final SWMRNibbleArray[] to) {
        chunk.starlight$setBlockNibbles(to);
    }
    
    @Override
    protected boolean canUseChunk(final ChunkAccess chunk) {
        return chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && (super.isClientSide || chunk.isLightCorrect());
    }
    
    @Override
    protected void setNibbleNull(final int chunkX, final int chunkY, final int chunkZ) {
        final SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (nibble != null) {
            nibble.setHidden();
        }
    }
    
    @Override
    protected void initNibble(final int chunkX, final int chunkY, final int chunkZ, final boolean extrude, final boolean initRemovedNibbles) {
        if (chunkY < super.minLightSection || chunkY > super.maxLightSection || this.getChunkInCache(chunkX, chunkZ) == null) {
            return;
        }
        final SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
        if (nibble == null) {
            if (!initRemovedNibbles) {
                throw new IllegalStateException();
            }
            this.setNibbleInCache(chunkX, chunkY, chunkZ, new SWMRNibbleArray());
        }
        else {
            nibble.setNonNull();
        }
    }
    
    @Override
    protected final void checkBlock(final LightChunkGetter lightAccess, final int worldX, final int worldY, final int worldZ) {
        final int encodeOffset = super.coordinateOffset;
        final int emittedMask = super.emittedLightMask;
        final int currentLevel = this.getLightLevel(worldX, worldY, worldZ);
        final BlockState blockState = this.getBlockState(worldX, worldY, worldZ);
        final int emittedLevel = PlatformHooks.get().getLightEmission(blockState, lightAccess.getLevel(), super.lightEmissionPos.set(worldX, worldY, worldZ)) & emittedMask;
        this.setLightLevel(worldX, worldY, worldZ, emittedLevel);
        if (emittedLevel != 0) {
            this.appendToIncreaseQueue(((long)(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)emittedLevel & 0xFL) << 28 | 0x3F00000000L | (blockState.starlight$isConditionallyFullOpaque() ? Long.MIN_VALUE : 0L));
        }
        this.appendToDecreaseQueue(((long)(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset) & 0xFFFFFFFL) | ((long)currentLevel & 0xFL) << 28 | 0x3F00000000L);
    }
    
    @Override
    protected int calculateLightValue(final LightChunkGetter lightAccess, final int worldX, final int worldY, final int worldZ, final int expect) {
        this.recalcCenterPos.set(worldX, worldY, worldZ);
        final BlockState centerState = this.getBlockState(worldX, worldY, worldZ);
        final BlockGetter world = lightAccess.getLevel();
        int level = PlatformHooks.get().getLightEmission(centerState, world, this.recalcCenterPos) & super.emittedLightMask;
        if (level >= 14 || level > expect) {
            return level;
        }
        final int opacity = Math.max(1, centerState.getLightBlock());
        if (opacity >= 15) {
            return level;
        }
        BlockState conditionallyOpaqueState;
        if (centerState.starlight$isConditionallyFullOpaque()) {
            conditionallyOpaqueState = centerState;
        }
        else {
            conditionallyOpaqueState = null;
        }
        final int sectionOffset = super.chunkSectionIndexOffset;
        for (final AxisDirection direction : StarLightEngine.AXIS_DIRECTIONS) {
            final int offX = worldX + direction.x;
            final int offY = worldY + direction.y;
            final int offZ = worldZ + direction.z;
            final int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
            final int neighbourLevel = this.getLightLevel(sectionIndex, (offX & 0xF) | (offZ & 0xF) << 4 | (offY & 0xF) << 8);
            Label_0337: {
                if (neighbourLevel - 1 > level) {
                    final BlockState neighbourState = this.getBlockState(offX, offY, offZ);
                    if (neighbourState.starlight$isConditionallyFullOpaque()) {
                        final VoxelShape neighbourFace = neighbourState.getFaceOcclusionShape(direction.opposite.nms);
                        final VoxelShape thisFace = (conditionallyOpaqueState == null) ? Shapes.empty() : conditionallyOpaqueState.getFaceOcclusionShape(direction.nms);
                        if (Shapes.faceShapeOccludes(thisFace, neighbourFace)) {
                            break Label_0337;
                        }
                    }
                    final int calculated = neighbourLevel - opacity;
                    level = Math.max(calculated, level);
                    if (level > expect) {
                        return level;
                    }
                }
            }
        }
        return level;
    }
    
    @Override
    protected void propagateBlockChanges(final LightChunkGetter lightAccess, final ChunkAccess atChunk, final Set<BlockPos> positions) {
        for (final BlockPos pos : positions) {
            this.checkBlock(lightAccess, pos.getX(), pos.getY(), pos.getZ());
        }
        this.performLightDecrease(lightAccess);
    }
    
    protected List<BlockPos> getSources(final LightChunkGetter lightAccess, final ChunkAccess chunk) {
        final List<BlockPos> sources = new ArrayList<BlockPos>();
        final int offX = chunk.getPos().x << 4;
        final int offZ = chunk.getPos().z << 4;
        final PlatformHooks platformHooks = PlatformHooks.get();
        final BlockGetter world = lightAccess.getLevel();
        final LevelChunkSection[] sections = chunk.getSections();
        for (int sectionY = super.minSection; sectionY <= super.maxSection; ++sectionY) {
            final LevelChunkSection section = sections[sectionY - super.minSection];
            if (!section.hasOnlyAir()) {
                if (section.maybeHas(platformHooks.maybeHasLightEmission())) {
                    final PalettedContainer<BlockState> states = section.states;
                    final int offY = sectionY << 4;
                    final BlockPos.MutableBlockPos mutablePos = super.lightEmissionPos;
                    for (int index = 0; index < 4096; ++index) {
                        final BlockState state = states.get(index);
                        mutablePos.set(offX | (index & 0xF), offY | index >>> 8, offZ | (index >>> 4 & 0xF));
                        if (platformHooks.getLightEmission(state, world, mutablePos) != 0) {
                            sources.add(mutablePos.immutable());
                        }
                    }
                }
            }
        }
        return sources;
    }
    
    public void lightChunk(final LightChunkGetter lightAccess, final ChunkAccess chunk, final boolean needsEdgeChecks) {
        final BlockGetter world = lightAccess.getLevel();
        final PlatformHooks platformHooks = PlatformHooks.get();
        final int emittedMask = super.emittedLightMask;
        final List<BlockPos> positions = this.getSources(lightAccess, chunk);
        for (int i = 0, len = positions.size(); i < len; ++i) {
            final BlockPos pos = positions.get(i);
            final BlockState blockState = this.getBlockState(pos.getX(), pos.getY(), pos.getZ());
            final int emittedLight = platformHooks.getLightEmission(blockState, world, pos) & emittedMask;
            if (emittedLight > this.getLightLevel(pos.getX(), pos.getY(), pos.getZ())) {
                this.appendToIncreaseQueue(((long)(pos.getX() + (pos.getZ() << 6) + (pos.getY() << 12) + super.coordinateOffset) & 0xFFFFFFFL) | ((long)emittedLight & 0xFL) << 28 | 0x3F00000000L | (blockState.starlight$isConditionallyFullOpaque() ? Long.MIN_VALUE : 0L));
                this.setLightLevel(pos.getX(), pos.getY(), pos.getZ(), emittedLight);
            }
        }
        if (needsEdgeChecks) {
            this.performLightIncrease(lightAccess);
            this.checkChunkEdges(lightAccess, chunk, super.minLightSection, super.maxLightSection);
        }
        else {
            this.propagateNeighbourLevels(lightAccess, chunk, super.minLightSection, super.maxLightSection);
            this.performLightIncrease(lightAccess);
        }
    }
}
