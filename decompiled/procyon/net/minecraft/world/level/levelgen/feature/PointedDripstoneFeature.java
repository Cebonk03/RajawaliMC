// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.PointedDripstoneConfiguration;

public class PointedDripstoneFeature extends Feature<PointedDripstoneConfiguration>
{
    public PointedDripstoneFeature(final Codec<PointedDripstoneConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<PointedDripstoneConfiguration> context) {
        final LevelAccessor levelAccessor = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final PointedDripstoneConfiguration pointedDripstoneConfiguration = context.config();
        final Optional<Direction> tipDirection = getTipDirection(levelAccessor, blockPos, randomSource);
        if (tipDirection.isEmpty()) {
            return false;
        }
        final BlockPos blockPos2 = blockPos.relative(tipDirection.get().getOpposite());
        createPatchOfDripstoneBlocks(levelAccessor, randomSource, blockPos2, pointedDripstoneConfiguration);
        final int i = (randomSource.nextFloat() < pointedDripstoneConfiguration.chanceOfTallerDripstone && DripstoneUtils.isEmptyOrWater(levelAccessor.getBlockState(blockPos.relative(tipDirection.get())))) ? 2 : 1;
        DripstoneUtils.growPointedDripstone(levelAccessor, blockPos, tipDirection.get(), i, false);
        return true;
    }
    
    private static Optional<Direction> getTipDirection(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        final boolean isDripstoneBase = DripstoneUtils.isDripstoneBase(level.getBlockState(pos.above()));
        final boolean isDripstoneBase2 = DripstoneUtils.isDripstoneBase(level.getBlockState(pos.below()));
        if (isDripstoneBase && isDripstoneBase2) {
            return Optional.of(random.nextBoolean() ? Direction.DOWN : Direction.UP);
        }
        if (isDripstoneBase) {
            return Optional.of(Direction.DOWN);
        }
        return isDripstoneBase2 ? Optional.of(Direction.UP) : Optional.empty();
    }
    
    private static void createPatchOfDripstoneBlocks(final LevelAccessor level, final RandomSource random, final BlockPos pos, final PointedDripstoneConfiguration config) {
        DripstoneUtils.placeDripstoneBlockIfPossible(level, pos);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() <= config.chanceOfDirectionalSpread) {
                final BlockPos blockPos = pos.relative(direction);
                DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos);
                if (random.nextFloat() > config.chanceOfSpreadRadius2) {
                    continue;
                }
                final BlockPos blockPos2 = blockPos.relative(Direction.getRandom(random));
                DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos2);
                if (random.nextFloat() > config.chanceOfSpreadRadius3) {
                    continue;
                }
                final BlockPos blockPos3 = blockPos2.relative(Direction.getRandom(random));
                DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos3);
            }
        }
    }
}
