// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;

public class MultifaceGrowthFeature extends Feature<MultifaceGrowthConfiguration>
{
    public MultifaceGrowthFeature(final Codec<MultifaceGrowthConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<MultifaceGrowthConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final MultifaceGrowthConfiguration multifaceGrowthConfiguration = context.config();
        if (!isAirOrWater(worldGenLevel.getBlockState(blockPos))) {
            return false;
        }
        final List<Direction> shuffledDirections = multifaceGrowthConfiguration.getShuffledDirections(randomSource);
        if (placeGrowthIfPossible(worldGenLevel, blockPos, worldGenLevel.getBlockState(blockPos), multifaceGrowthConfiguration, randomSource, shuffledDirections)) {
            return true;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        for (final Direction direction : shuffledDirections) {
            mutableBlockPos.set(blockPos);
            final List<Direction> shuffledDirectionsExcept = multifaceGrowthConfiguration.getShuffledDirectionsExcept(randomSource, direction.getOpposite());
            for (int i = 0; i < multifaceGrowthConfiguration.searchRange; ++i) {
                mutableBlockPos.setWithOffset(blockPos, direction);
                final BlockState blockState = worldGenLevel.getBlockState(mutableBlockPos);
                if (!isAirOrWater(blockState) && !blockState.is(multifaceGrowthConfiguration.placeBlock)) {
                    break;
                }
                if (placeGrowthIfPossible(worldGenLevel, mutableBlockPos, blockState, multifaceGrowthConfiguration, randomSource, shuffledDirectionsExcept)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public static boolean placeGrowthIfPossible(final WorldGenLevel level, final BlockPos pos, final BlockState state, final MultifaceGrowthConfiguration config, final RandomSource random, final List<Direction> directions) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (final Direction direction : directions) {
            final BlockState blockState = level.getBlockState(mutableBlockPos.setWithOffset(pos, direction));
            if (blockState.is(config.canBePlacedOn)) {
                final BlockState stateForPlacement = config.placeBlock.getStateForPlacement(state, level, pos, direction);
                if (stateForPlacement == null) {
                    return false;
                }
                level.setBlock(pos, stateForPlacement, 3);
                level.getChunk(pos).markPosForPostprocessing(pos);
                if (random.nextFloat() < config.chanceOfSpreading) {
                    config.placeBlock.getSpreader().spreadFromFaceTowardRandomDirection(stateForPlacement, level, pos, direction, random, true);
                }
                return true;
            }
        }
        return false;
    }
    
    private static boolean isAirOrWater(final BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }
}
