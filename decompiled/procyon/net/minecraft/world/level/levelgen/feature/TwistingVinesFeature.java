// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.TwistingVinesConfig;

public class TwistingVinesFeature extends Feature<TwistingVinesConfig>
{
    public TwistingVinesFeature(final Codec<TwistingVinesConfig> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<TwistingVinesConfig> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        if (isInvalidPlacementLocation(worldGenLevel, blockPos)) {
            return false;
        }
        final RandomSource randomSource = context.random();
        final TwistingVinesConfig twistingVinesConfig = context.config();
        final int spreadWidth = twistingVinesConfig.spreadWidth();
        final int spreadHeight = twistingVinesConfig.spreadHeight();
        final int maxHeight = twistingVinesConfig.maxHeight();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < spreadWidth * spreadWidth; ++i) {
            mutableBlockPos.set(blockPos).move(Mth.nextInt(randomSource, -spreadWidth, spreadWidth), Mth.nextInt(randomSource, -spreadHeight, spreadHeight), Mth.nextInt(randomSource, -spreadWidth, spreadWidth));
            if (findFirstAirBlockAboveGround(worldGenLevel, mutableBlockPos) && !isInvalidPlacementLocation(worldGenLevel, mutableBlockPos)) {
                int randomInt = Mth.nextInt(randomSource, 1, maxHeight);
                if (randomSource.nextInt(6) == 0) {
                    randomInt *= 2;
                }
                if (randomSource.nextInt(5) == 0) {
                    randomInt = 1;
                }
                final int i2 = 17;
                final int i3 = 25;
                placeWeepingVinesColumn(worldGenLevel, randomSource, mutableBlockPos, randomInt, 17, 25);
            }
        }
        return true;
    }
    
    private static boolean findFirstAirBlockAboveGround(final LevelAccessor level, final BlockPos.MutableBlockPos pos) {
        do {
            pos.move(0, -1, 0);
            if (level.isOutsideBuildHeight(pos)) {
                return false;
            }
        } while (level.getBlockState(pos).isAir());
        pos.move(0, 1, 0);
        return true;
    }
    
    public static void placeWeepingVinesColumn(final LevelAccessor level, final RandomSource random, final BlockPos.MutableBlockPos pos, final int length, final int minAge, final int maxAge) {
        for (int i = 1; i <= length; ++i) {
            if (level.isEmptyBlock(pos)) {
                if (i == length || !level.isEmptyBlock(pos.above())) {
                    level.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.TWISTING_VINES.defaultBlockState()).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, Mth.nextInt(random, minAge, maxAge)), 2);
                    break;
                }
                level.setBlock(pos, Blocks.TWISTING_VINES_PLANT.defaultBlockState(), 2);
            }
            pos.move(Direction.UP);
        }
    }
    
    private static boolean isInvalidPlacementLocation(final LevelAccessor level, final BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return true;
        }
        final BlockState blockState = level.getBlockState(pos.below());
        return !blockState.is(Blocks.NETHERRACK) && !blockState.is(Blocks.WARPED_NYLIUM) && !blockState.is(Blocks.WARPED_WART_BLOCK);
    }
}
