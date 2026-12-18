/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

@Deprecated
public class LakeFeature
extends Feature<Configuration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();
    private static transient /* synthetic */ String qPdzlWEcZq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LakeFeature(Codec<Configuration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        int i6;
        int i5;
        BlockPos blockPos = context.origin();
        WorldGenLevel worldGenLevel = context.level();
        RandomSource randomSource = context.random();
        Configuration configuration = context.config();
        if (blockPos.getY() <= worldGenLevel.getMinY() + 4) {
            return false;
        }
        blockPos = blockPos.below(4);
        boolean[] flags = new boolean[2048];
        int i = randomSource.nextInt(4) + 4;
        for (int i1 = 0; i1 < i; ++i1) {
            double d = randomSource.nextDouble() * 6.0 + 3.0;
            double d1 = randomSource.nextDouble() * 4.0 + 2.0;
            double d2 = randomSource.nextDouble() * 6.0 + 3.0;
            double d3 = randomSource.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            double d4 = randomSource.nextDouble() * (8.0 - d1 - 4.0) + 2.0 + d1 / 2.0;
            double d5 = randomSource.nextDouble() * (16.0 - d2 - 2.0) + 1.0 + d2 / 2.0;
            for (int i2 = 1; i2 < 15; ++i2) {
                for (int i3 = 1; i3 < 15; ++i3) {
                    for (int i4 = 1; i4 < 7; ++i4) {
                        double d6 = ((double)i2 - d3) / (d / 2.0);
                        double d7 = ((double)i4 - d4) / (d1 / 2.0);
                        double d8 = ((double)i3 - d5) / (d2 / 2.0);
                        double d9 = d6 * d6 + d7 * d7 + d8 * d8;
                        if (!(d9 < 1.0)) continue;
                        flags[(i2 * 16 + i3) * 8 + i4] = true;
                    }
                }
            }
        }
        BlockState state = configuration.fluid().getState(randomSource, blockPos);
        for (i5 = 0; i5 < 16; ++i5) {
            for (i6 = 0; i6 < 16; ++i6) {
                for (int i7 = 0; i7 < 8; ++i7) {
                    boolean flag;
                    boolean bl = flag = !flags[(i5 * 16 + i6) * 8 + i7] && (i5 < 15 && flags[((i5 + 1) * 16 + i6) * 8 + i7] || i5 > 0 && flags[((i5 - 1) * 16 + i6) * 8 + i7] || i6 < 15 && flags[(i5 * 16 + i6 + 1) * 8 + i7] || i6 > 0 && flags[(i5 * 16 + (i6 - 1)) * 8 + i7] || i7 < 7 && flags[(i5 * 16 + i6) * 8 + i7 + 1] || i7 > 0 && flags[(i5 * 16 + i6) * 8 + (i7 - 1)]);
                    if (!flag) continue;
                    BlockState blockState = worldGenLevel.getBlockState(blockPos.offset(i5, i7, i6));
                    if (i7 >= 4 && blockState.liquid()) {
                        return false;
                    }
                    if (i7 >= 4 || blockState.isSolid() || worldGenLevel.getBlockState(blockPos.offset(i5, i7, i6)) == state) continue;
                    return false;
                }
            }
        }
        for (i5 = 0; i5 < 16; ++i5) {
            for (i6 = 0; i6 < 16; ++i6) {
                for (int i7x = 0; i7x < 8; ++i7x) {
                    BlockPos blockPos1;
                    if (!flags[(i5 * 16 + i6) * 8 + i7x] || !this.canReplaceBlock(worldGenLevel.getBlockState(blockPos1 = blockPos.offset(i5, i7x, i6)))) continue;
                    boolean flag1 = i7x >= 4;
                    worldGenLevel.setBlock(blockPos1, flag1 ? AIR : state, 2);
                    if (!flag1) continue;
                    worldGenLevel.scheduleTick(blockPos1, AIR.getBlock(), 0);
                    this.markAboveForPostProcessing(worldGenLevel, blockPos1);
                }
            }
        }
        BlockState state1 = configuration.barrier().getState(randomSource, blockPos);
        if (!state1.isAir()) {
            for (i6 = 0; i6 < 16; ++i6) {
                for (int i7xx = 0; i7xx < 16; ++i7xx) {
                    for (int i8 = 0; i8 < 8; ++i8) {
                        BlockState blockState1;
                        boolean flag1;
                        boolean bl = flag1 = !flags[(i6 * 16 + i7xx) * 8 + i8] && (i6 < 15 && flags[((i6 + 1) * 16 + i7xx) * 8 + i8] || i6 > 0 && flags[((i6 - 1) * 16 + i7xx) * 8 + i8] || i7xx < 15 && flags[(i6 * 16 + i7xx + 1) * 8 + i8] || i7xx > 0 && flags[(i6 * 16 + (i7xx - 1)) * 8 + i8] || i8 < 7 && flags[(i6 * 16 + i7xx) * 8 + i8 + 1] || i8 > 0 && flags[(i6 * 16 + i7xx) * 8 + (i8 - 1)]);
                        if (!flag1 || i8 >= 4 && randomSource.nextInt(2) == 0 || !(blockState1 = worldGenLevel.getBlockState(blockPos.offset(i6, i8, i7xx))).isSolid() || blockState1.is(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)) continue;
                        BlockPos blockPos2 = blockPos.offset(i6, i8, i7xx);
                        worldGenLevel.setBlock(blockPos2, state1, 2);
                        this.markAboveForPostProcessing(worldGenLevel, blockPos2);
                    }
                }
            }
        }
        if (state.getFluidState().is(FluidTags.WATER)) {
            for (i6 = 0; i6 < 16; ++i6) {
                for (int i7xx = 0; i7xx < 16; ++i7xx) {
                    int i8x = 4;
                    BlockPos blockPos3 = blockPos.offset(i6, 4, i7xx);
                    if (!worldGenLevel.getBiome(blockPos3).value().shouldFreeze(worldGenLevel, blockPos3, false) || !this.canReplaceBlock(worldGenLevel.getBlockState(blockPos3))) continue;
                    worldGenLevel.setBlock(blockPos3, Blocks.ICE.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }

    private boolean canReplaceBlock(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }

    public record Configuration(BlockStateProvider fluid, BlockStateProvider barrier) implements FeatureConfiguration
    {
        public static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("fluid")).forGetter(Configuration::fluid), ((MapCodec)BlockStateProvider.CODEC.fieldOf("barrier")).forGetter(Configuration::barrier)).apply((Applicative<Configuration, ?>)instance, Configuration::new));
        private static transient /* synthetic */ String gKvMKqtOtY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

