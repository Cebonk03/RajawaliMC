// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class KelpFeature extends Feature<NoneFeatureConfiguration>
{
    public KelpFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        int i = 0;
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final int height = worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ());
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), height, blockPos.getZ());
        if (worldGenLevel.getBlockState(blockPos2).is(Blocks.WATER)) {
            final BlockState blockState = Blocks.KELP.defaultBlockState();
            final BlockState blockState2 = Blocks.KELP_PLANT.defaultBlockState();
            for (int i2 = 1 + randomSource.nextInt(10), i3 = 0; i3 <= i2; ++i3) {
                if (worldGenLevel.getBlockState(blockPos2).is(Blocks.WATER) && worldGenLevel.getBlockState(blockPos2.above()).is(Blocks.WATER) && blockState2.canSurvive(worldGenLevel, blockPos2)) {
                    if (i3 == i2) {
                        worldGenLevel.setBlock(blockPos2, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, randomSource.nextInt(4) + 20), 2);
                        ++i;
                    }
                    else {
                        worldGenLevel.setBlock(blockPos2, blockState2, 2);
                    }
                }
                else if (i3 > 0) {
                    final BlockPos blockPos3 = blockPos2.below();
                    if (blockState.canSurvive(worldGenLevel, blockPos3) && !worldGenLevel.getBlockState(blockPos3.below()).is(Blocks.KELP)) {
                        worldGenLevel.setBlock(blockPos3, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, randomSource.nextInt(4) + 20), 2);
                        ++i;
                        break;
                    }
                    break;
                }
                blockPos2 = blockPos2.above();
            }
        }
        return i > 0;
    }
}
