// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.tags.BlockTags;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import java.util.OptionalInt;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.DripstoneClusterConfiguration;

public class DripstoneClusterFeature extends Feature<DripstoneClusterConfiguration>
{
    public DripstoneClusterFeature(final Codec<DripstoneClusterConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<DripstoneClusterConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final DripstoneClusterConfiguration dripstoneClusterConfiguration = context.config();
        final RandomSource randomSource = context.random();
        if (!DripstoneUtils.isEmptyOrWater(worldGenLevel, blockPos)) {
            return false;
        }
        final int i = dripstoneClusterConfiguration.height.sample(randomSource);
        final float f = dripstoneClusterConfiguration.wetness.sample(randomSource);
        final float f2 = dripstoneClusterConfiguration.density.sample(randomSource);
        final int i2 = dripstoneClusterConfiguration.radius.sample(randomSource);
        final int i3 = dripstoneClusterConfiguration.radius.sample(randomSource);
        for (int i4 = -i2; i4 <= i2; ++i4) {
            for (int i5 = -i3; i5 <= i3; ++i5) {
                final double chanceOfStalagmiteOrStalactite = this.getChanceOfStalagmiteOrStalactite(i2, i3, i4, i5, dripstoneClusterConfiguration);
                final BlockPos blockPos2 = blockPos.offset(i4, 0, i5);
                this.placeColumn(worldGenLevel, randomSource, blockPos2, i4, i5, f, chanceOfStalagmiteOrStalactite, i, f2, dripstoneClusterConfiguration);
            }
        }
        return true;
    }
    
    private void placeColumn(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final int x, final int z, final float wetness, final double chance, final int height, final float density, final DripstoneClusterConfiguration config) {
        final Optional<Column> optional = Column.scan(level, pos, config.floorToCeilingSearchRange, DripstoneUtils::isEmptyOrWater, DripstoneUtils::isNeitherEmptyNorWater);
        if (!optional.isEmpty()) {
            final OptionalInt ceiling = optional.get().getCeiling();
            final OptionalInt floor = optional.get().getFloor();
            if (!ceiling.isEmpty() || !floor.isEmpty()) {
                final boolean flag = random.nextFloat() < wetness;
                Column column;
                if (flag && floor.isPresent() && this.canPlacePool(level, pos.atY(floor.getAsInt()))) {
                    final int asInt = floor.getAsInt();
                    column = optional.get().withFloor(OptionalInt.of(asInt - 1));
                    level.setBlock(pos.atY(asInt), Blocks.WATER.defaultBlockState(), 2);
                }
                else {
                    column = optional.get();
                }
                final OptionalInt floor2 = column.getFloor();
                final boolean flag2 = random.nextDouble() < chance;
                int dripstoneHeight;
                if (ceiling.isPresent() && flag2 && !this.isLava(level, pos.atY(ceiling.getAsInt()))) {
                    final int i = config.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(level, pos.atY(ceiling.getAsInt()), i, Direction.UP);
                    int min;
                    if (floor2.isPresent()) {
                        min = Math.min(height, ceiling.getAsInt() - floor2.getAsInt());
                    }
                    else {
                        min = height;
                    }
                    dripstoneHeight = this.getDripstoneHeight(random, x, z, density, min, config);
                }
                else {
                    dripstoneHeight = 0;
                }
                final boolean flag3 = random.nextDouble() < chance;
                int j;
                if (floor2.isPresent() && flag3 && !this.isLava(level, pos.atY(floor2.getAsInt()))) {
                    final int i2 = config.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(level, pos.atY(floor2.getAsInt()), i2, Direction.DOWN);
                    if (ceiling.isPresent()) {
                        j = Math.max(0, dripstoneHeight + Mth.randomBetweenInclusive(random, -config.maxStalagmiteStalactiteHeightDiff, config.maxStalagmiteStalactiteHeightDiff));
                    }
                    else {
                        j = this.getDripstoneHeight(random, x, z, density, height, config);
                    }
                }
                else {
                    j = 0;
                }
                int i5;
                int i6;
                if (ceiling.isPresent() && floor2.isPresent() && ceiling.getAsInt() - dripstoneHeight <= floor2.getAsInt() + j) {
                    final int asInt2 = floor2.getAsInt();
                    final int asInt3 = ceiling.getAsInt();
                    final int max = Math.max(asInt3 - dripstoneHeight, asInt2 + 1);
                    final int min2 = Math.min(asInt2 + j, asInt3 - 1);
                    final int i3 = Mth.randomBetweenInclusive(random, max, min2 + 1);
                    final int i4 = i3 - 1;
                    i5 = asInt3 - i3;
                    i6 = i4 - asInt2;
                }
                else {
                    i5 = dripstoneHeight;
                    i6 = j;
                }
                final boolean flag4 = random.nextBoolean() && i5 > 0 && i6 > 0 && column.getHeight().isPresent() && i5 + i6 == column.getHeight().getAsInt();
                if (ceiling.isPresent()) {
                    DripstoneUtils.growPointedDripstone(level, pos.atY(ceiling.getAsInt() - 1), Direction.DOWN, i5, flag4);
                }
                if (floor2.isPresent()) {
                    DripstoneUtils.growPointedDripstone(level, pos.atY(floor2.getAsInt() + 1), Direction.UP, i6, flag4);
                }
            }
        }
    }
    
    private boolean isLava(final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.LAVA);
    }
    
    private int getDripstoneHeight(final RandomSource random, final int x, final int z, final float chance, final int height, final DripstoneClusterConfiguration config) {
        if (random.nextFloat() > chance) {
            return 0;
        }
        final int i = Math.abs(x) + Math.abs(z);
        final float f = (float)Mth.clampedMap(i, 0.0, config.maxDistanceFromCenterAffectingHeightBias, height / 2.0, 0.0);
        return (int)randomBetweenBiased(random, 0.0f, (float)height, f, (float)config.heightDeviation);
    }
    
    private boolean canPlacePool(final WorldGenLevel level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(Blocks.WATER) || blockState.is(Blocks.DRIPSTONE_BLOCK) || blockState.is(Blocks.POINTED_DRIPSTONE)) {
            return false;
        }
        if (level.getBlockState(pos.above()).getFluidState().is(FluidTags.WATER)) {
            return false;
        }
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (!this.canBeAdjacentToWater(level, pos.relative(direction))) {
                return false;
            }
        }
        return this.canBeAdjacentToWater(level, pos.below());
    }
    
    private boolean canBeAdjacentToWater(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.is(BlockTags.BASE_STONE_OVERWORLD) || blockState.getFluidState().is(FluidTags.WATER);
    }
    
    private void replaceBlocksWithDripstoneBlocks(final WorldGenLevel level, final BlockPos pos, final int thickness, final Direction direction) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = 0; i < thickness; ++i) {
            if (!DripstoneUtils.placeDripstoneBlockIfPossible(level, mutableBlockPos)) {
                return;
            }
            mutableBlockPos.move(direction);
        }
    }
    
    private double getChanceOfStalagmiteOrStalactite(final int xRadius, final int zRadius, final int x, final int z, final DripstoneClusterConfiguration config) {
        final int i = xRadius - Math.abs(x);
        final int i2 = zRadius - Math.abs(z);
        final int min = Math.min(i, i2);
        return Mth.clampedMap((float)min, 0.0f, (float)config.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn, config.chanceOfDripstoneColumnAtMaxDistanceFromCenter, 1.0f);
    }
    
    private static float randomBetweenBiased(final RandomSource random, final float min, final float max, final float mean, final float deviation) {
        return ClampedNormalFloat.sample(random, mean, deviation, min, max);
    }
}
