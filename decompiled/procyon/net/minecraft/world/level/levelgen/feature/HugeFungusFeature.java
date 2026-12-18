// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;

public class HugeFungusFeature extends Feature<HugeFungusConfiguration>
{
    private static final float HUGE_PROBABILITY = 0.06f;
    
    public HugeFungusFeature(final Codec<HugeFungusConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<HugeFungusConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final HugeFungusConfiguration hugeFungusConfiguration = context.config();
        final Block block = hugeFungusConfiguration.validBaseState.getBlock();
        BlockPos blockPos2 = null;
        final BlockState blockState = worldGenLevel.getBlockState(blockPos.below());
        if (blockState.is(block)) {
            blockPos2 = blockPos;
        }
        if (blockPos2 == null) {
            return false;
        }
        int randomInt = Mth.nextInt(randomSource, 4, 13);
        if (randomSource.nextInt(12) == 0) {
            randomInt *= 2;
        }
        if (!hugeFungusConfiguration.planted) {
            final int genDepth = chunkGenerator.getGenDepth();
            if (blockPos2.getY() + randomInt + 1 >= genDepth) {
                return false;
            }
        }
        final boolean flag = !hugeFungusConfiguration.planted && randomSource.nextFloat() < 0.06f;
        worldGenLevel.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 260);
        this.placeStem(worldGenLevel, randomSource, hugeFungusConfiguration, blockPos2, randomInt, flag);
        this.placeHat(worldGenLevel, randomSource, hugeFungusConfiguration, blockPos2, randomInt, flag);
        return true;
    }
    
    private static boolean isReplaceable(final WorldGenLevel level, final BlockPos pos, final HugeFungusConfiguration config, final boolean checkConfig) {
        return level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::canBeReplaced) || (checkConfig && config.replaceableBlocks.test(level, pos));
    }
    
    private void placeStem(final WorldGenLevel level, final RandomSource random, final HugeFungusConfiguration config, final BlockPos pos, final int height, final boolean huge) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final BlockState blockState = config.stemState;
        for (int i = huge ? 1 : 0, i2 = -i; i2 <= i; ++i2) {
            for (int i3 = -i; i3 <= i; ++i3) {
                final boolean flag = huge && Mth.abs(i2) == i && Mth.abs(i3) == i;
                for (int i4 = 0; i4 < height; ++i4) {
                    mutableBlockPos.setWithOffset(pos, i2, i4, i3);
                    if (isReplaceable(level, mutableBlockPos, config, true)) {
                        if (config.planted) {
                            if (!level.getBlockState(mutableBlockPos.below()).isAir()) {
                                level.destroyBlock(mutableBlockPos, true);
                            }
                            level.setBlock(mutableBlockPos, blockState, 3);
                        }
                        else if (flag) {
                            if (random.nextFloat() < 0.1f) {
                                this.setBlock(level, mutableBlockPos, blockState);
                            }
                        }
                        else {
                            this.setBlock(level, mutableBlockPos, blockState);
                        }
                    }
                }
            }
        }
    }
    
    private void placeHat(final WorldGenLevel level, final RandomSource random, final HugeFungusConfiguration config, final BlockPos pos, final int height, final boolean huge) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final boolean isNetherWartBlock = config.hatState.is(Blocks.NETHER_WART_BLOCK);
        final int min = Math.min(random.nextInt(1 + height / 3) + 5, height);
        int i2;
        for (int i = i2 = height - min; i2 <= height; ++i2) {
            int i3 = (i2 < height - random.nextInt(3)) ? 2 : 1;
            if (min > 8 && i2 < i + 4) {
                i3 = 3;
            }
            if (huge) {
                ++i3;
            }
            for (int i4 = -i3; i4 <= i3; ++i4) {
                for (int i5 = -i3; i5 <= i3; ++i5) {
                    final boolean flag = i4 == -i3 || i4 == i3;
                    final boolean flag2 = i5 == -i3 || i5 == i3;
                    final boolean flag3 = !flag && !flag2 && i2 != height;
                    final boolean flag4 = flag && flag2;
                    final boolean flag5 = i2 < i + 3;
                    mutableBlockPos.setWithOffset(pos, i4, i2, i5);
                    if (isReplaceable(level, mutableBlockPos, config, false)) {
                        if (config.planted && !level.getBlockState(mutableBlockPos.below()).isAir()) {
                            level.destroyBlock(mutableBlockPos, true);
                        }
                        if (flag5) {
                            if (!flag3) {
                                this.placeHatDropBlock(level, random, mutableBlockPos, config.hatState, isNetherWartBlock);
                            }
                        }
                        else if (flag3) {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 0.1f, 0.2f, isNetherWartBlock ? 0.1f : 0.0f);
                        }
                        else if (flag4) {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 0.01f, 0.7f, isNetherWartBlock ? 0.083f : 0.0f);
                        }
                        else {
                            this.placeHatBlock(level, random, config, mutableBlockPos, 5.0E-4f, 0.98f, isNetherWartBlock ? 0.07f : 0.0f);
                        }
                    }
                }
            }
        }
    }
    
    private void placeHatBlock(final LevelAccessor level, final RandomSource random, final HugeFungusConfiguration config, final BlockPos.MutableBlockPos pos, final float decorationChance, final float hatChance, final float weepingVineChance) {
        if (random.nextFloat() < decorationChance) {
            this.setBlock(level, pos, config.decorState);
        }
        else if (random.nextFloat() < hatChance) {
            this.setBlock(level, pos, config.hatState);
            if (random.nextFloat() < weepingVineChance) {
                tryPlaceWeepingVines(pos, level, random);
            }
        }
    }
    
    private void placeHatDropBlock(final LevelAccessor level, final RandomSource random, final BlockPos pos, final BlockState state, final boolean weepingVines) {
        if (level.getBlockState(pos.below()).is(state.getBlock())) {
            this.setBlock(level, pos, state);
        }
        else if (random.nextFloat() < 0.15) {
            this.setBlock(level, pos, state);
            if (weepingVines && random.nextInt(11) == 0) {
                tryPlaceWeepingVines(pos, level, random);
            }
        }
    }
    
    private static void tryPlaceWeepingVines(final BlockPos pos, final LevelAccessor level, final RandomSource random) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.DOWN);
        if (level.isEmptyBlock(mutableBlockPos)) {
            int randomInt = Mth.nextInt(random, 1, 5);
            if (random.nextInt(7) == 0) {
                randomInt *= 2;
            }
            final int i = 23;
            final int i2 = 25;
            WeepingVinesFeature.placeWeepingVinesColumn(level, random, mutableBlockPos, randomInt, 23, 25);
        }
    }
}
