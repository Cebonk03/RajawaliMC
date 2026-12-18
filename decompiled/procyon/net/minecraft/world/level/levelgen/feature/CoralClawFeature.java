// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import java.util.List;
import net.minecraft.util.Util;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import com.mojang.serialization.Codec;

public class CoralClawFeature extends CoralFeature
{
    public CoralClawFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected boolean placeFeature(final LevelAccessor level, final RandomSource random, final BlockPos pos, final BlockState state) {
        if (!this.placeCoralBlock(level, random, pos, state)) {
            return false;
        }
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final int i = random.nextInt(2) + 2;
        final List<Direction> list = Util.toShuffledList((Stream<Direction>)Stream.of((T[])new Direction[] { randomDirection, randomDirection.getClockWise(), randomDirection.getCounterClockWise() }), random);
        for (final Direction direction : list.subList(0, i)) {
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
            final int i2 = random.nextInt(2) + 1;
            mutableBlockPos.move(direction);
            Direction direction2;
            int i3;
            if (direction == randomDirection) {
                direction2 = randomDirection;
                i3 = random.nextInt(3) + 2;
            }
            else {
                mutableBlockPos.move(Direction.UP);
                final Direction[] directions = { direction, Direction.UP };
                direction2 = Util.getRandom(directions, random);
                i3 = random.nextInt(3) + 3;
            }
            for (int i4 = 0; i4 < i2 && this.placeCoralBlock(level, random, mutableBlockPos, state); ++i4) {
                mutableBlockPos.move(direction2);
            }
            mutableBlockPos.move(direction2.getOpposite());
            mutableBlockPos.move(Direction.UP);
            for (int i4 = 0; i4 < i3; ++i4) {
                mutableBlockPos.move(randomDirection);
                if (!this.placeCoralBlock(level, random, mutableBlockPos, state)) {
                    break;
                }
                if (random.nextFloat() < 0.25f) {
                    mutableBlockPos.move(Direction.UP);
                }
            }
        }
        return true;
    }
}
