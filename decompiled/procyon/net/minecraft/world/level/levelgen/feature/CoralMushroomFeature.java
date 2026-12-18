// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import com.mojang.serialization.Codec;

public class CoralMushroomFeature extends CoralFeature
{
    public CoralMushroomFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected boolean placeFeature(final LevelAccessor level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final int i = random.nextInt(3) + 3;
        final int i2 = random.nextInt(3) + 3;
        final int i3 = random.nextInt(3) + 3;
        final int i4 = random.nextInt(3) + 1;
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i5 = 0; i5 <= i2; ++i5) {
            for (int i6 = 0; i6 <= i; ++i6) {
                for (int i7 = 0; i7 <= i3; ++i7) {
                    mutableBlockPos.set(i5 + pos.getX(), i6 + pos.getY(), i7 + pos.getZ());
                    mutableBlockPos.move(Direction.DOWN, i4);
                    if (((i5 == 0 || i5 == i2) && (i6 == 0 || i6 == i)) || ((i7 == 0 || i7 == i3) && (i6 == 0 || i6 == i)) || ((i5 == 0 || i5 == i2) && (i7 == 0 || i7 == i3)) || (i5 != 0 && i5 != i2 && i6 != 0 && i6 != i && i7 != 0 && i7 != i3) || random.nextFloat() < 0.1f || !this.placeCoralBlock(level, random, mutableBlockPos, state)) {}
                }
            }
        }
        return true;
    }
}
