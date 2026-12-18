// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import java.util.Iterator;
import net.minecraft.world.level.block.Blocks;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import com.mojang.serialization.Codec;

public class WaterloggedVegetationPatchFeature extends VegetationPatchFeature
{
    public WaterloggedVegetationPatchFeature(final Codec<VegetationPatchConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected Set<BlockPos> placeGroundPatch(final WorldGenLevel level, final VegetationPatchConfiguration config, final RandomSource random, final BlockPos pos, final Predicate<BlockState> state, final int xRadius, final int zRadius) {
        final Set<BlockPos> set = super.placeGroundPatch(level, config, random, pos, state, xRadius, zRadius);
        final Set<BlockPos> set2 = new HashSet<BlockPos>();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final BlockPos blockPos : set) {
            if (!isExposed(level, set, blockPos, mutableBlockPos)) {
                set2.add(blockPos);
            }
        }
        for (final BlockPos blockPosx : set2) {
            level.setBlock(blockPosx, Blocks.WATER.defaultBlockState(), 2);
        }
        return set2;
    }
    
    private static boolean isExposed(final WorldGenLevel level, final Set<BlockPos> positions, final BlockPos pos, final BlockPos.MutableBlockPos mutablePos) {
        return isExposedDirection(level, pos, mutablePos, Direction.NORTH) || isExposedDirection(level, pos, mutablePos, Direction.EAST) || isExposedDirection(level, pos, mutablePos, Direction.SOUTH) || isExposedDirection(level, pos, mutablePos, Direction.WEST) || isExposedDirection(level, pos, mutablePos, Direction.DOWN);
    }
    
    private static boolean isExposedDirection(final WorldGenLevel level, final BlockPos pos, final BlockPos.MutableBlockPos mutablePos, final Direction direction) {
        mutablePos.setWithOffset(pos, direction);
        return !level.getBlockState(mutablePos).isFaceSturdy(level, mutablePos, direction.getOpposite());
    }
    
    @Override
    protected boolean placeVegetation(final WorldGenLevel level, final VegetationPatchConfiguration config, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
        if (super.placeVegetation(level, config, chunkGenerator, random, pos.below())) {
            final BlockState blockState = level.getBlockState(pos);
            if (blockState.hasProperty(BlockStateProperties.WATERLOGGED) && !blockState.getValue((Property<Boolean>)BlockStateProperties.WATERLOGGED)) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true), 2);
            }
            return true;
        }
        return false;
    }
}
