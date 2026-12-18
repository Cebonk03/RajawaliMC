// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

public class DripstoneUtils
{
    protected static double getDripstoneHeight(double radius, final double maxRadius, final double scale, final double minRadius) {
        if (radius < minRadius) {
            radius = minRadius;
        }
        final double d = 0.384;
        final double d2 = radius / maxRadius * 0.384;
        final double d3 = 0.75 * Math.pow(d2, 1.3333333333333333);
        final double d4 = Math.pow(d2, 0.6666666666666666);
        final double d5 = 0.3333333333333333 * Math.log(d2);
        double d6 = scale * (d3 - d4 - d5);
        d6 = Math.max(d6, 0.0);
        return d6 / 0.384 * maxRadius;
    }
    
    protected static boolean isCircleMostlyEmbeddedInStone(final WorldGenLevel level, final BlockPos pos, final int radius) {
        if (isEmptyOrWaterOrLava(level, pos)) {
            return false;
        }
        final float f = 6.0f;
        for (float f2 = 6.0f / radius, f3 = 0.0f; f3 < 6.2831855f; f3 += f2) {
            final int i = (int)(Mth.cos(f3) * radius);
            final int i2 = (int)(Mth.sin(f3) * radius);
            if (isEmptyOrWaterOrLava(level, pos.offset(i, 0, i2))) {
                return false;
            }
        }
        return true;
    }
    
    protected static boolean isEmptyOrWater(final LevelAccessor level, final BlockPos pos) {
        return level.isStateAtPosition(pos, DripstoneUtils::isEmptyOrWater);
    }
    
    protected static boolean isEmptyOrWaterOrLava(final LevelAccessor level, final BlockPos pos) {
        return level.isStateAtPosition(pos, DripstoneUtils::isEmptyOrWaterOrLava);
    }
    
    protected static void buildBaseToTipColumn(final Direction direction, final int height, final boolean mergeTip, final Consumer<BlockState> blockSetter) {
        if (height >= 3) {
            blockSetter.accept(createPointedDripstone(direction, DripstoneThickness.BASE));
            for (int i = 0; i < height - 3; ++i) {
                blockSetter.accept(createPointedDripstone(direction, DripstoneThickness.MIDDLE));
            }
        }
        if (height >= 2) {
            blockSetter.accept(createPointedDripstone(direction, DripstoneThickness.FRUSTUM));
        }
        if (height >= 1) {
            blockSetter.accept(createPointedDripstone(direction, mergeTip ? DripstoneThickness.TIP_MERGE : DripstoneThickness.TIP));
        }
    }
    
    protected static void growPointedDripstone(final LevelAccessor level, final BlockPos pos, final Direction direction, final int height, final boolean mergeTip) {
        if (isDripstoneBase(level.getBlockState(pos.relative(direction.getOpposite())))) {
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
            buildBaseToTipColumn(direction, height, mergeTip, blockState -> {
                if (blockState.is(Blocks.POINTED_DRIPSTONE)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)PointedDripstoneBlock.WATERLOGGED, level.isWaterAt(mutableBlockPos));
                }
                level.setBlock(mutableBlockPos, blockState, 2);
                mutableBlockPos.move(direction);
            });
        }
    }
    
    protected static boolean placeDripstoneBlockIfPossible(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(BlockTags.DRIPSTONE_REPLACEABLE)) {
            level.setBlock(pos, Blocks.DRIPSTONE_BLOCK.defaultBlockState(), 2);
            return true;
        }
        return false;
    }
    
    private static BlockState createPointedDripstone(final Direction direction, final DripstoneThickness dripstoneThickness) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.POINTED_DRIPSTONE.defaultBlockState()).setValue(PointedDripstoneBlock.TIP_DIRECTION, direction)).setValue(PointedDripstoneBlock.THICKNESS, dripstoneThickness);
    }
    
    public static boolean isDripstoneBaseOrLava(final BlockState state) {
        return isDripstoneBase(state) || state.is(Blocks.LAVA);
    }
    
    public static boolean isDripstoneBase(final BlockState state) {
        return state.is(Blocks.DRIPSTONE_BLOCK) || state.is(BlockTags.DRIPSTONE_REPLACEABLE);
    }
    
    public static boolean isEmptyOrWater(final BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }
    
    public static boolean isNeitherEmptyNorWater(final BlockState state) {
        return !state.isAir() && !state.is(Blocks.WATER);
    }
    
    public static boolean isEmptyOrWaterOrLava(final BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }
}
