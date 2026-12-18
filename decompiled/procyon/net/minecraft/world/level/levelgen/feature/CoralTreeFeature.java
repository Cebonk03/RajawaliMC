// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import com.mojang.serialization.Codec;

public class CoralTreeFeature extends CoralFeature
{
    public CoralTreeFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected boolean placeFeature(final LevelAccessor level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = random.nextInt(3) + 1, i2 = 0; i2 < i; ++i2) {
            if (!this.placeCoralBlock(level, random, mutableBlockPos, state)) {
                return true;
            }
            mutableBlockPos.move(Direction.UP);
        }
        final BlockPos blockPos = mutableBlockPos.immutable();
        final int i3 = random.nextInt(3) + 2;
        final List<Direction> list = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        for (final Direction direction : list.subList(0, i3)) {
            mutableBlockPos.set(blockPos);
            mutableBlockPos.move(direction);
            final int i4 = random.nextInt(5) + 2;
            int i5 = 0;
            for (int i6 = 0; i6 < i4 && this.placeCoralBlock(level, random, mutableBlockPos, state); ++i6) {
                ++i5;
                mutableBlockPos.move(Direction.UP);
                if (i6 == 0 || (i5 >= 2 && random.nextFloat() < 0.25f)) {
                    mutableBlockPos.move(direction);
                    i5 = 0;
                }
            }
        }
        return true;
    }
}
