/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class IceSpikeFeature
extends Feature<NoneFeatureConfiguration> {
    private static transient /* synthetic */ String XKDrCbCSzG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public IceSpikeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        int ceil;
        int i2;
        BlockPos blockPos = context.origin();
        RandomSource randomSource = context.random();
        WorldGenLevel worldGenLevel = context.level();
        while (worldGenLevel.isEmptyBlock(blockPos) && blockPos.getY() > worldGenLevel.getMinY() + 2) {
            blockPos = blockPos.below();
        }
        if (!worldGenLevel.getBlockState(blockPos).is(Blocks.SNOW_BLOCK)) {
            return false;
        }
        blockPos = blockPos.above(randomSource.nextInt(4));
        int i = randomSource.nextInt(4) + 7;
        int i1 = i / 4 + randomSource.nextInt(2);
        if (i1 > 1 && randomSource.nextInt(60) == 0) {
            blockPos = blockPos.above(10 + randomSource.nextInt(30));
        }
        for (i2 = 0; i2 < i; ++i2) {
            float f = (1.0f - (float)i2 / (float)i) * (float)i1;
            ceil = Mth.ceil(f);
            for (int i3 = -ceil; i3 <= ceil; ++i3) {
                float f1 = (float)Mth.abs(i3) - 0.25f;
                for (int i4 = -ceil; i4 <= ceil; ++i4) {
                    float f2 = (float)Mth.abs(i4) - 0.25f;
                    if ((i3 != 0 || i4 != 0) && f1 * f1 + f2 * f2 > f * f || (i3 == -ceil || i3 == ceil || i4 == -ceil || i4 == ceil) && randomSource.nextFloat() > 0.75f) continue;
                    BlockState blockState = worldGenLevel.getBlockState(blockPos.offset(i3, i2, i4));
                    if (blockState.isAir() || IceSpikeFeature.isDirt(blockState) || blockState.is(Blocks.SNOW_BLOCK) || blockState.is(Blocks.ICE)) {
                        this.setBlock(worldGenLevel, blockPos.offset(i3, i2, i4), Blocks.PACKED_ICE.defaultBlockState());
                    }
                    if (i2 == 0 || ceil <= 1 || !(blockState = worldGenLevel.getBlockState(blockPos.offset(i3, -i2, i4))).isAir() && !IceSpikeFeature.isDirt(blockState) && !blockState.is(Blocks.SNOW_BLOCK) && !blockState.is(Blocks.ICE)) continue;
                    this.setBlock(worldGenLevel, blockPos.offset(i3, -i2, i4), Blocks.PACKED_ICE.defaultBlockState());
                }
            }
        }
        i2 = i1 - 1;
        if (i2 < 0) {
            i2 = 0;
        } else if (i2 > 1) {
            i2 = 1;
        }
        for (int i5 = -i2; i5 <= i2; ++i5) {
            for (ceil = -i2; ceil <= i2; ++ceil) {
                BlockState blockState1;
                BlockPos blockPos1 = blockPos.offset(i5, -1, ceil);
                int i6 = 50;
                if (Math.abs(i5) == 1 && Math.abs(ceil) == 1) {
                    i6 = randomSource.nextInt(5);
                }
                while (blockPos1.getY() > 50 && ((blockState1 = worldGenLevel.getBlockState(blockPos1)).isAir() || IceSpikeFeature.isDirt(blockState1) || blockState1.is(Blocks.SNOW_BLOCK) || blockState1.is(Blocks.ICE) || blockState1.is(Blocks.PACKED_ICE))) {
                    this.setBlock(worldGenLevel, blockPos1, Blocks.PACKED_ICE.defaultBlockState());
                    blockPos1 = blockPos1.below();
                    if (--i6 > 0) continue;
                    blockPos1 = blockPos1.below(randomSource.nextInt(5) + 1);
                    i6 = randomSource.nextInt(5);
                }
            }
        }
        return true;
    }
}

