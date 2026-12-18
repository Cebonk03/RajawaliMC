/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;

public class MultifaceGrowthFeature
extends Feature<MultifaceGrowthConfiguration> {
    private static transient /* synthetic */ String jWnKkBhpUe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MultifaceGrowthFeature(Codec<MultifaceGrowthConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<MultifaceGrowthConfiguration> context) {
        WorldGenLevel worldGenLevel = context.level();
        BlockPos blockPos = context.origin();
        RandomSource randomSource = context.random();
        MultifaceGrowthConfiguration multifaceGrowthConfiguration = context.config();
        if (!MultifaceGrowthFeature.isAirOrWater(worldGenLevel.getBlockState(blockPos))) {
            return false;
        }
        List<Direction> shuffledDirections = multifaceGrowthConfiguration.getShuffledDirections(randomSource);
        if (MultifaceGrowthFeature.placeGrowthIfPossible(worldGenLevel, blockPos, worldGenLevel.getBlockState(blockPos), multifaceGrowthConfiguration, randomSource, shuffledDirections)) {
            return true;
        }
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        block0: for (Direction direction : shuffledDirections) {
            mutableBlockPos.set(blockPos);
            List<Direction> shuffledDirectionsExcept = multifaceGrowthConfiguration.getShuffledDirectionsExcept(randomSource, direction.getOpposite());
            for (int i = 0; i < multifaceGrowthConfiguration.searchRange; ++i) {
                mutableBlockPos.setWithOffset((Vec3i)blockPos, direction);
                BlockState blockState = worldGenLevel.getBlockState(mutableBlockPos);
                if (!MultifaceGrowthFeature.isAirOrWater(blockState) && !blockState.is(multifaceGrowthConfiguration.placeBlock)) continue block0;
                if (!MultifaceGrowthFeature.placeGrowthIfPossible(worldGenLevel, mutableBlockPos, blockState, multifaceGrowthConfiguration, randomSource, shuffledDirectionsExcept)) continue;
                return true;
            }
        }
        return false;
    }

    public static boolean placeGrowthIfPossible(WorldGenLevel level, BlockPos pos, BlockState state, MultifaceGrowthConfiguration config, RandomSource random, List<Direction> directions) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (Direction direction : directions) {
            BlockState blockState = level.getBlockState(mutableBlockPos.setWithOffset((Vec3i)pos, direction));
            if (!blockState.is(config.canBePlacedOn)) continue;
            BlockState stateForPlacement = config.placeBlock.getStateForPlacement(state, level, pos, direction);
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
        return false;
    }

    private static boolean isAirOrWater(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }
}

