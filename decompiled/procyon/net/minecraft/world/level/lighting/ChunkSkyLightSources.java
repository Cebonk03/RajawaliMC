// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BitStorage;

public class ChunkSkyLightSources
{
    private static final int SIZE = 16;
    public static final int NEGATIVE_INFINITY = Integer.MIN_VALUE;
    private final int minY;
    private final BitStorage heightmap;
    private final BlockPos.MutableBlockPos mutablePos1;
    private final BlockPos.MutableBlockPos mutablePos2;
    
    public ChunkSkyLightSources(final LevelHeightAccessor level) {
        this.mutablePos1 = new BlockPos.MutableBlockPos();
        this.mutablePos2 = new BlockPos.MutableBlockPos();
        this.minY = level.getMinY() - 1;
        final int i = level.getMaxY() + 1;
        final int i2 = Mth.ceillog2(i - this.minY + 1);
        this.heightmap = new SimpleBitStorage(i2, 256);
    }
    
    public void fillFrom(final ChunkAccess chunk) {
        final int highestFilledSectionIndex = chunk.getHighestFilledSectionIndex();
        if (highestFilledSectionIndex == -1) {
            this.fill(this.minY);
        }
        else {
            for (int i = 0; i < 16; ++i) {
                for (int i2 = 0; i2 < 16; ++i2) {
                    final int max = Math.max(this.findLowestSourceY(chunk, highestFilledSectionIndex, i2, i), this.minY);
                    this.set(index(i2, i), max);
                }
            }
        }
    }
    
    private int findLowestSourceY(final ChunkAccess chunk, final int sectionIndex, final int x, final int z) {
        final int blockPosCoord = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(sectionIndex) + 1);
        final BlockPos.MutableBlockPos mutableBlockPos = this.mutablePos1.set(x, blockPosCoord, z);
        final BlockPos.MutableBlockPos mutableBlockPos2 = this.mutablePos2.setWithOffset(mutableBlockPos, Direction.DOWN);
        BlockState blockState = Blocks.AIR.defaultBlockState();
        for (int i = sectionIndex; i >= 0; --i) {
            final LevelChunkSection section = chunk.getSection(i);
            if (section.hasOnlyAir()) {
                blockState = Blocks.AIR.defaultBlockState();
                final int sectionYFromSectionIndex = chunk.getSectionYFromSectionIndex(i);
                mutableBlockPos.setY(SectionPos.sectionToBlockCoord(sectionYFromSectionIndex));
                mutableBlockPos2.setY(mutableBlockPos.getY() - 1);
            }
            else {
                for (int sectionYFromSectionIndex = 15; sectionYFromSectionIndex >= 0; --sectionYFromSectionIndex) {
                    final BlockState blockState2 = section.getBlockState(x, sectionYFromSectionIndex, z);
                    if (isEdgeOccluded(blockState, blockState2)) {
                        return mutableBlockPos.getY();
                    }
                    blockState = blockState2;
                    mutableBlockPos.set(mutableBlockPos2);
                    mutableBlockPos2.move(Direction.DOWN);
                }
            }
        }
        return this.minY;
    }
    
    public boolean update(final BlockGetter level, final int x, final int y, final int z) {
        final int i = y + 1;
        final int i2 = index(x, z);
        final int i3 = this.get(i2);
        if (i < i3) {
            return false;
        }
        final BlockPos blockPos = this.mutablePos1.set(x, y + 1, z);
        final BlockState blockState = level.getBlockState(blockPos);
        final BlockPos blockPos2 = this.mutablePos2.set(x, y, z);
        final BlockState blockState2 = level.getBlockState(blockPos2);
        if (this.updateEdge(level, i2, i3, blockPos, blockState, blockPos2, blockState2)) {
            return true;
        }
        final BlockPos blockPos3 = this.mutablePos1.set(x, y - 1, z);
        final BlockState blockState3 = level.getBlockState(blockPos3);
        return this.updateEdge(level, i2, i3, blockPos2, blockState2, blockPos3, blockState3);
    }
    
    private boolean updateEdge(final BlockGetter level, final int index, final int minY, final BlockPos pos1, final BlockState state1, final BlockPos pos2, final BlockState state2) {
        final int y = pos1.getY();
        if (isEdgeOccluded(state1, state2)) {
            if (y > minY) {
                this.set(index, y);
                return true;
            }
        }
        else if (y == minY) {
            this.set(index, this.findLowestSourceBelow(level, pos2, state2));
            return true;
        }
        return false;
    }
    
    private int findLowestSourceBelow(final BlockGetter level, final BlockPos pos, final BlockState state) {
        final BlockPos.MutableBlockPos mutableBlockPos = this.mutablePos1.set(pos);
        final BlockPos.MutableBlockPos mutableBlockPos2 = this.mutablePos2.setWithOffset(pos, Direction.DOWN);
        BlockState blockState = state;
        while (mutableBlockPos2.getY() >= this.minY) {
            final BlockState blockState2 = level.getBlockState(mutableBlockPos2);
            if (isEdgeOccluded(blockState, blockState2)) {
                return mutableBlockPos.getY();
            }
            blockState = blockState2;
            mutableBlockPos.set(mutableBlockPos2);
            mutableBlockPos2.move(Direction.DOWN);
        }
        return this.minY;
    }
    
    private static boolean isEdgeOccluded(final BlockState state1, final BlockState state2) {
        if (state2.getLightBlock() != 0) {
            return true;
        }
        final VoxelShape occlusionShape = LightEngine.getOcclusionShape(state1, Direction.DOWN);
        final VoxelShape occlusionShape2 = LightEngine.getOcclusionShape(state2, Direction.UP);
        return Shapes.faceShapeOccludes(occlusionShape, occlusionShape2);
    }
    
    public int getLowestSourceY(final int x, final int z) {
        final int i = this.get(index(x, z));
        return this.extendSourcesBelowWorld(i);
    }
    
    public int getHighestLowestSourceY() {
        int i = Integer.MIN_VALUE;
        for (int i2 = 0; i2 < this.heightmap.getSize(); ++i2) {
            final int i3 = this.heightmap.get(i2);
            if (i3 > i) {
                i = i3;
            }
        }
        return this.extendSourcesBelowWorld(i + this.minY);
    }
    
    private void fill(final int value) {
        final int i = value - this.minY;
        for (int i2 = 0; i2 < this.heightmap.getSize(); ++i2) {
            this.heightmap.set(i2, i);
        }
    }
    
    private void set(final int index, final int value) {
        this.heightmap.set(index, value - this.minY);
    }
    
    private int get(final int index) {
        return this.heightmap.get(index) + this.minY;
    }
    
    private int extendSourcesBelowWorld(final int y) {
        return (y == this.minY) ? Integer.MIN_VALUE : y;
    }
    
    private static int index(final int x, final int z) {
        return x + z * 16;
    }
}
