// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiPredicate;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import java.util.function.Predicate;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;

public class RootSystemFeature extends Feature<RootSystemConfiguration>
{
    public RootSystemFeature(final Codec<RootSystemConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<RootSystemConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        if (!worldGenLevel.getBlockState(blockPos).isAir()) {
            return false;
        }
        final RandomSource randomSource = context.random();
        final BlockPos blockPos2 = context.origin();
        final RootSystemConfiguration rootSystemConfiguration = context.config();
        final BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();
        if (placeDirtAndTree(worldGenLevel, context.chunkGenerator(), rootSystemConfiguration, randomSource, mutableBlockPos, blockPos2)) {
            placeRoots(worldGenLevel, rootSystemConfiguration, randomSource, blockPos2, mutableBlockPos);
        }
        return true;
    }
    
    private static boolean spaceForTree(final WorldGenLevel level, final RootSystemConfiguration config, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = 1; i <= config.requiredVerticalSpaceForTree; ++i) {
            mutableBlockPos.move(Direction.UP);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!isAllowedTreeSpace(blockState, i, config.allowedVerticalWaterForTree)) {
                return false;
            }
        }
        return true;
    }
    
    private static boolean isAllowedTreeSpace(final BlockState state, final int y, final int allowedVerticalWater) {
        if (state.isAir()) {
            return true;
        }
        final int i = y + 1;
        return i <= allowedVerticalWater && state.getFluidState().is(FluidTags.WATER);
    }
    
    private static boolean placeDirtAndTree(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RootSystemConfiguration config, final RandomSource random, final BlockPos.MutableBlockPos mutablePos, final BlockPos basePos) {
        for (int i = 0; i < config.rootColumnMaxHeight; ++i) {
            mutablePos.move(Direction.UP);
            if (((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)config.allowedTreePosition).test(level, mutablePos) && spaceForTree(level, config, mutablePos)) {
                final BlockPos blockPos = mutablePos.below();
                if (level.getFluidState(blockPos).is(FluidTags.LAVA) || !level.getBlockState(blockPos).isSolid()) {
                    return false;
                }
                if (config.treeFeature.value().place(level, chunkGenerator, random, mutablePos)) {
                    placeDirt(basePos, basePos.getY() + i, level, config, random);
                    return true;
                }
            }
        }
        return false;
    }
    
    private static void placeDirt(final BlockPos pos, final int maxY, final WorldGenLevel level, final RootSystemConfiguration config, final RandomSource random) {
        final int x = pos.getX();
        final int z = pos.getZ();
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int y = pos.getY(); y < maxY; ++y) {
            placeRootedDirt(level, config, random, x, z, mutableBlockPos.set(x, y, z));
        }
    }
    
    private static void placeRootedDirt(final WorldGenLevel level, final RootSystemConfiguration config, final RandomSource random, final int x, final int z, final BlockPos.MutableBlockPos pos) {
        final int i = config.rootRadius;
        final Predicate<BlockState> predicate = blockState -> blockState.is(config.rootReplaceable);
        for (int i2 = 0; i2 < config.rootPlacementAttempts; ++i2) {
            pos.setWithOffset(pos, random.nextInt(i) - random.nextInt(i), 0, random.nextInt(i) - random.nextInt(i));
            if (predicate.test(level.getBlockState(pos))) {
                level.setBlock(pos, config.rootStateProvider.getState(random, pos), 2);
            }
            pos.setX(x);
            pos.setZ(z);
        }
    }
    
    private static void placeRoots(final WorldGenLevel level, final RootSystemConfiguration config, final RandomSource random, final BlockPos basePos, final BlockPos.MutableBlockPos mutablePos) {
        final int i = config.hangingRootRadius;
        final int i2 = config.hangingRootsVerticalSpan;
        for (int i3 = 0; i3 < config.hangingRootPlacementAttempts; ++i3) {
            mutablePos.setWithOffset(basePos, random.nextInt(i) - random.nextInt(i), random.nextInt(i2) - random.nextInt(i2), random.nextInt(i) - random.nextInt(i));
            if (level.isEmptyBlock(mutablePos)) {
                final BlockState state = config.hangingRootStateProvider.getState(random, mutablePos);
                if (state.canSurvive(level, mutablePos) && level.getBlockState(mutablePos.above()).isFaceSturdy(level, mutablePos, Direction.DOWN)) {
                    level.setBlock(mutablePos, state, 2);
                }
            }
        }
    }
}
