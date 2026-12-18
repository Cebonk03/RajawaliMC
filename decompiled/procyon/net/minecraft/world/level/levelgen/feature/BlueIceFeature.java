// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BlueIceFeature extends Feature<NoneFeatureConfiguration>
{
    public BlueIceFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        if (blockPos.getY() > worldGenLevel.getSeaLevel() - 1) {
            return false;
        }
        if (!worldGenLevel.getBlockState(blockPos).is(Blocks.WATER) && !worldGenLevel.getBlockState(blockPos.below()).is(Blocks.WATER)) {
            return false;
        }
        boolean flag = false;
        for (final Direction direction : Direction.VALUES) {
            if (direction != Direction.DOWN && worldGenLevel.getBlockState(blockPos.relative(direction)).is(Blocks.PACKED_ICE)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            return false;
        }
        worldGenLevel.setBlock(blockPos, Blocks.BLUE_ICE.defaultBlockState(), 2);
        for (int i = 0; i < 200; ++i) {
            final int i2 = randomSource.nextInt(5) - randomSource.nextInt(6);
            int i3 = 3;
            if (i2 < 2) {
                i3 += i2 / 2;
            }
            if (i3 >= 1) {
                final BlockPos blockPos2 = blockPos.offset(randomSource.nextInt(i3) - randomSource.nextInt(i3), i2, randomSource.nextInt(i3) - randomSource.nextInt(i3));
                final BlockState blockState = worldGenLevel.getBlockState(blockPos2);
                if (blockState.isAir() || blockState.is(Blocks.WATER) || blockState.is(Blocks.PACKED_ICE) || blockState.is(Blocks.ICE)) {
                    for (final Direction direction2 : Direction.VALUES) {
                        final BlockState blockState2 = worldGenLevel.getBlockState(blockPos2.relative(direction2));
                        if (blockState2.is(Blocks.BLUE_ICE)) {
                            worldGenLevel.setBlock(blockPos2, Blocks.BLUE_ICE.defaultBlockState(), 2);
                            break;
                        }
                    }
                }
            }
        }
        return true;
    }
}
