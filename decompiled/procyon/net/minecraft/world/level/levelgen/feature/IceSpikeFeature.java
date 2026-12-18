// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class IceSpikeFeature extends Feature<NoneFeatureConfiguration>
{
    public IceSpikeFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        WorldGenLevel worldGenLevel;
        for (worldGenLevel = context.level(); worldGenLevel.isEmptyBlock(blockPos) && blockPos.getY() > worldGenLevel.getMinY() + 2; blockPos = blockPos.below()) {}
        if (!worldGenLevel.getBlockState(blockPos).is(Blocks.SNOW_BLOCK)) {
            return false;
        }
        blockPos = blockPos.above(randomSource.nextInt(4));
        final int i = randomSource.nextInt(4) + 7;
        final int i2 = i / 4 + randomSource.nextInt(2);
        if (i2 > 1 && randomSource.nextInt(60) == 0) {
            blockPos = blockPos.above(10 + randomSource.nextInt(30));
        }
        for (int i3 = 0; i3 < i; ++i3) {
            final float f = (1.0f - i3 / (float)i) * i2;
            for (int ceil = Mth.ceil(f), i4 = -ceil; i4 <= ceil; ++i4) {
                final float f2 = Mth.abs(i4) - 0.25f;
                for (int i5 = -ceil; i5 <= ceil; ++i5) {
                    final float f3 = Mth.abs(i5) - 0.25f;
                    if (((i4 == 0 && i5 == 0) || f2 * f2 + f3 * f3 <= f * f) && ((i4 != -ceil && i4 != ceil && i5 != -ceil && i5 != ceil) || randomSource.nextFloat() <= 0.75f)) {
                        BlockState blockState = worldGenLevel.getBlockState(blockPos.offset(i4, i3, i5));
                        if (blockState.isAir() || Feature.isDirt(blockState) || blockState.is(Blocks.SNOW_BLOCK) || blockState.is(Blocks.ICE)) {
                            this.setBlock(worldGenLevel, blockPos.offset(i4, i3, i5), Blocks.PACKED_ICE.defaultBlockState());
                        }
                        if (i3 != 0 && ceil > 1) {
                            blockState = worldGenLevel.getBlockState(blockPos.offset(i4, -i3, i5));
                            if (blockState.isAir() || Feature.isDirt(blockState) || blockState.is(Blocks.SNOW_BLOCK) || blockState.is(Blocks.ICE)) {
                                this.setBlock(worldGenLevel, blockPos.offset(i4, -i3, i5), Blocks.PACKED_ICE.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
        int i3 = i2 - 1;
        if (i3 < 0) {
            i3 = 0;
        }
        else if (i3 > 1) {
            i3 = 1;
        }
        for (int i6 = -i3; i6 <= i3; ++i6) {
            for (int ceil = -i3; ceil <= i3; ++ceil) {
                BlockPos blockPos2 = blockPos.offset(i6, -1, ceil);
                int i7 = 50;
                if (Math.abs(i6) == 1 && Math.abs(ceil) == 1) {
                    i7 = randomSource.nextInt(5);
                }
                while (blockPos2.getY() > 50) {
                    final BlockState blockState2 = worldGenLevel.getBlockState(blockPos2);
                    if (!blockState2.isAir() && !Feature.isDirt(blockState2) && !blockState2.is(Blocks.SNOW_BLOCK) && !blockState2.is(Blocks.ICE) && !blockState2.is(Blocks.PACKED_ICE)) {
                        break;
                    }
                    this.setBlock(worldGenLevel, blockPos2, Blocks.PACKED_ICE.defaultBlockState());
                    blockPos2 = blockPos2.below();
                    if (--i7 > 0) {
                        continue;
                    }
                    blockPos2 = blockPos2.below(randomSource.nextInt(5) + 1);
                    i7 = randomSource.nextInt(5);
                }
            }
        }
        return true;
    }
}
