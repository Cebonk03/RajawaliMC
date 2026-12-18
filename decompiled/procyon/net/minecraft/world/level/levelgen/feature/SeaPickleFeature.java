// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;

public class SeaPickleFeature extends Feature<CountConfiguration>
{
    public SeaPickleFeature(final Codec<CountConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<CountConfiguration> context) {
        int i = 0;
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        for (int i2 = context.config().count().sample(randomSource), i3 = 0; i3 < i2; ++i3) {
            final int i4 = randomSource.nextInt(8) - randomSource.nextInt(8);
            final int i5 = randomSource.nextInt(8) - randomSource.nextInt(8);
            final int height = worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX() + i4, blockPos.getZ() + i5);
            final BlockPos blockPos2 = new BlockPos(blockPos.getX() + i4, height, blockPos.getZ() + i5);
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.SEA_PICKLE.defaultBlockState()).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, randomSource.nextInt(4) + 1);
            if (worldGenLevel.getBlockState(blockPos2).is(Blocks.WATER) && blockState.canSurvive(worldGenLevel, blockPos2)) {
                worldGenLevel.setBlock(blockPos2, blockState, 2);
                ++i;
            }
        }
        return i > 0;
    }
}
