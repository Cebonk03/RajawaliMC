// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.BlockTags;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;

@Deprecated
public class LakeFeature extends Feature<Configuration>
{
    private static final BlockState AIR;
    
    public LakeFeature(final Codec<Configuration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<Configuration> context) {
        BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final Configuration configuration = context.config();
        if (blockPos.getY() <= worldGenLevel.getMinY() + 4) {
            return false;
        }
        blockPos = blockPos.below(4);
        final boolean[] flags = new boolean[2048];
        for (int i = randomSource.nextInt(4) + 4, i2 = 0; i2 < i; ++i2) {
            final double d = randomSource.nextDouble() * 6.0 + 3.0;
            final double d2 = randomSource.nextDouble() * 4.0 + 2.0;
            final double d3 = randomSource.nextDouble() * 6.0 + 3.0;
            final double d4 = randomSource.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            final double d5 = randomSource.nextDouble() * (8.0 - d2 - 4.0) + 2.0 + d2 / 2.0;
            final double d6 = randomSource.nextDouble() * (16.0 - d3 - 2.0) + 1.0 + d3 / 2.0;
            for (int i3 = 1; i3 < 15; ++i3) {
                for (int i4 = 1; i4 < 15; ++i4) {
                    for (int i5 = 1; i5 < 7; ++i5) {
                        final double d7 = (i3 - d4) / (d / 2.0);
                        final double d8 = (i5 - d5) / (d2 / 2.0);
                        final double d9 = (i4 - d6) / (d3 / 2.0);
                        final double d10 = d7 * d7 + d8 * d8 + d9 * d9;
                        if (d10 < 1.0) {
                            flags[(i3 * 16 + i4) * 8 + i5] = true;
                        }
                    }
                }
            }
        }
        final BlockState state = configuration.fluid().getState(randomSource, blockPos);
        for (int i6 = 0; i6 < 16; ++i6) {
            for (int i7 = 0; i7 < 16; ++i7) {
                for (int i8 = 0; i8 < 8; ++i8) {
                    final boolean flag = !flags[(i6 * 16 + i7) * 8 + i8] && ((i6 < 15 && flags[((i6 + 1) * 16 + i7) * 8 + i8]) || (i6 > 0 && flags[((i6 - 1) * 16 + i7) * 8 + i8]) || (i7 < 15 && flags[(i6 * 16 + i7 + 1) * 8 + i8]) || (i7 > 0 && flags[(i6 * 16 + (i7 - 1)) * 8 + i8]) || (i8 < 7 && flags[(i6 * 16 + i7) * 8 + i8 + 1]) || (i8 > 0 && flags[(i6 * 16 + i7) * 8 + (i8 - 1)]));
                    if (flag) {
                        final BlockState blockState = worldGenLevel.getBlockState(blockPos.offset(i6, i8, i7));
                        if (i8 >= 4 && blockState.liquid()) {
                            return false;
                        }
                        if (i8 < 4 && !blockState.isSolid() && worldGenLevel.getBlockState(blockPos.offset(i6, i8, i7)) != state) {
                            return false;
                        }
                    }
                }
            }
        }
        for (int i6 = 0; i6 < 16; ++i6) {
            for (int i7 = 0; i7 < 16; ++i7) {
                for (int i7x = 0; i7x < 8; ++i7x) {
                    if (flags[(i6 * 16 + i7) * 8 + i7x]) {
                        final BlockPos blockPos2 = blockPos.offset(i6, i7x, i7);
                        if (this.canReplaceBlock(worldGenLevel.getBlockState(blockPos2))) {
                            final boolean flag2 = i7x >= 4;
                            worldGenLevel.setBlock(blockPos2, flag2 ? LakeFeature.AIR : state, 2);
                            if (flag2) {
                                worldGenLevel.scheduleTick(blockPos2, LakeFeature.AIR.getBlock(), 0);
                                this.markAboveForPostProcessing(worldGenLevel, blockPos2);
                            }
                        }
                    }
                }
            }
        }
        final BlockState state2 = configuration.barrier().getState(randomSource, blockPos);
        if (!state2.isAir()) {
            for (int i7 = 0; i7 < 16; ++i7) {
                for (int i7xx = 0; i7xx < 16; ++i7xx) {
                    for (int i9 = 0; i9 < 8; ++i9) {
                        final boolean flag2 = !flags[(i7 * 16 + i7xx) * 8 + i9] && ((i7 < 15 && flags[((i7 + 1) * 16 + i7xx) * 8 + i9]) || (i7 > 0 && flags[((i7 - 1) * 16 + i7xx) * 8 + i9]) || (i7xx < 15 && flags[(i7 * 16 + i7xx + 1) * 8 + i9]) || (i7xx > 0 && flags[(i7 * 16 + (i7xx - 1)) * 8 + i9]) || (i9 < 7 && flags[(i7 * 16 + i7xx) * 8 + i9 + 1]) || (i9 > 0 && flags[(i7 * 16 + i7xx) * 8 + (i9 - 1)]));
                        if (flag2 && (i9 < 4 || randomSource.nextInt(2) != 0)) {
                            final BlockState blockState2 = worldGenLevel.getBlockState(blockPos.offset(i7, i9, i7xx));
                            if (blockState2.isSolid() && !blockState2.is(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)) {
                                final BlockPos blockPos3 = blockPos.offset(i7, i9, i7xx);
                                worldGenLevel.setBlock(blockPos3, state2, 2);
                                this.markAboveForPostProcessing(worldGenLevel, blockPos3);
                            }
                        }
                    }
                }
            }
        }
        if (state.getFluidState().is(FluidTags.WATER)) {
            for (int i7 = 0; i7 < 16; ++i7) {
                for (int i7xx = 0; i7xx < 16; ++i7xx) {
                    final int i8x = 4;
                    final BlockPos blockPos4 = blockPos.offset(i7, 4, i7xx);
                    if (worldGenLevel.getBiome(blockPos4).value().shouldFreeze(worldGenLevel, blockPos4, false) && this.canReplaceBlock(worldGenLevel.getBlockState(blockPos4))) {
                        worldGenLevel.setBlock(blockPos4, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
    
    private boolean canReplaceBlock(final BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }
    
    static {
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
    
    record Configuration(BlockStateProvider fluid, BlockStateProvider barrier) implements FeatureConfiguration {
        public static final Codec<Configuration> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("fluid").forGetter(Configuration::fluid), BlockStateProvider.CODEC.fieldOf("barrier").forGetter(Configuration::barrier)).apply(instance, Configuration::new));
        }
    }
}
