// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Vec3i;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class BlockUtil
{
    public static FoundRectangle getLargestRectangleAround(final BlockPos centerPos, final Direction.Axis axis1, final int max1, final Direction.Axis axis2, final int max2, final Predicate<BlockPos> posPredicate) {
        final BlockPos.MutableBlockPos mutableBlockPos = centerPos.mutable();
        final Direction direction = Direction.get(Direction.AxisDirection.NEGATIVE, axis1);
        final Direction opposite = direction.getOpposite();
        final Direction direction2 = Direction.get(Direction.AxisDirection.NEGATIVE, axis2);
        final Direction opposite2 = direction2.getOpposite();
        final int limit = getLimit(posPredicate, mutableBlockPos.set(centerPos), direction, max1);
        final int limit2 = getLimit(posPredicate, mutableBlockPos.set(centerPos), opposite, max1);
        final int i = limit;
        final IntBounds[] intBoundss = new IntBounds[limit + 1 + limit2];
        intBoundss[limit] = new IntBounds(getLimit(posPredicate, mutableBlockPos.set(centerPos), direction2, max2), getLimit(posPredicate, mutableBlockPos.set(centerPos), opposite2, max2));
        final int i2 = intBoundss[limit].min;
        for (int i3 = 1; i3 <= limit; ++i3) {
            final IntBounds intBounds = intBoundss[i - (i3 - 1)];
            intBoundss[i - i3] = new IntBounds(getLimit(posPredicate, mutableBlockPos.set(centerPos).move(direction, i3), direction2, intBounds.min), getLimit(posPredicate, mutableBlockPos.set(centerPos).move(direction, i3), opposite2, intBounds.max));
        }
        for (int i3 = 1; i3 <= limit2; ++i3) {
            final IntBounds intBounds = intBoundss[i + i3 - 1];
            intBoundss[i + i3] = new IntBounds(getLimit(posPredicate, mutableBlockPos.set(centerPos).move(opposite, i3), direction2, intBounds.min), getLimit(posPredicate, mutableBlockPos.set(centerPos).move(opposite, i3), opposite2, intBounds.max));
        }
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        final int[] ints = new int[intBoundss.length];
        for (int i7 = i2; i7 >= 0; --i7) {
            for (int i8 = 0; i8 < intBoundss.length; ++i8) {
                final IntBounds intBounds2 = intBoundss[i8];
                final int i9 = i2 - intBounds2.min;
                final int i10 = i2 + intBounds2.max;
                ints[i8] = ((i7 >= i9 && i7 <= i10) ? (i10 + 1 - i7) : 0);
            }
            final Pair<IntBounds, Integer> maxRectangleLocation = getMaxRectangleLocation(ints);
            final IntBounds intBounds2 = maxRectangleLocation.getFirst();
            final int i9 = 1 + intBounds2.max - intBounds2.min;
            final int i10 = maxRectangleLocation.getSecond();
            if (i9 * i10 > i5 * i6) {
                i3 = intBounds2.min;
                i4 = i7;
                i5 = i9;
                i6 = i10;
            }
        }
        return new FoundRectangle(centerPos.relative(axis1, i3 - i).relative(axis2, i4 - i2), i5, i6);
    }
    
    private static int getLimit(final Predicate<BlockPos> posPredicate, final BlockPos.MutableBlockPos centerPos, final Direction direction, final int max) {
        int i;
        for (i = 0; i < max && posPredicate.test(centerPos.move(direction)); ++i) {}
        return i;
    }
    
    @VisibleForTesting
    static Pair<IntBounds, Integer> getMaxRectangleLocation(final int[] heights) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        final IntStack intStack = new IntArrayList();
        intStack.push(0);
        for (int i4 = 1; i4 <= heights.length; ++i4) {
            final int i5 = (i4 == heights.length) ? 0 : heights[i4];
            while (!intStack.isEmpty()) {
                final int i6 = heights[intStack.topInt()];
                if (i5 >= i6) {
                    intStack.push(i4);
                    break;
                }
                intStack.popInt();
                final int i7 = intStack.isEmpty() ? 0 : (intStack.topInt() + 1);
                if (i6 * (i4 - i7) <= i3 * (i2 - i)) {
                    continue;
                }
                i2 = i4;
                i = i7;
                i3 = i6;
            }
            if (intStack.isEmpty()) {
                intStack.push(i4);
            }
        }
        return new Pair<IntBounds, Integer>(new IntBounds(i, i2 - 1), i3);
    }
    
    public static Optional<BlockPos> getTopConnectedBlock(final BlockGetter level, final BlockPos pos, final Block baseBlock, final Direction direction, final Block endBlock) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        BlockState blockState;
        do {
            mutableBlockPos.move(direction);
            blockState = level.getBlockState(mutableBlockPos);
        } while (blockState.is(baseBlock));
        return (Optional<BlockPos>)(blockState.is(endBlock) ? Optional.of(mutableBlockPos) : Optional.empty());
    }
    
    public static class FoundRectangle
    {
        public final BlockPos minCorner;
        public final int axis1Size;
        public final int axis2Size;
        
        public FoundRectangle(final BlockPos minCorner, final int axis1Size, final int axis2Size) {
            this.minCorner = minCorner;
            this.axis1Size = axis1Size;
            this.axis2Size = axis2Size;
        }
    }
    
    public static class IntBounds
    {
        public final int min;
        public final int max;
        
        public IntBounds(final int min, final int max) {
            this.min = min;
            this.max = max;
        }
        
        @Override
        public String toString() {
            return "IntBounds{min=" + this.min + ", max=" + this.max;
        }
    }
}
