// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;

public class SeagrassFeature extends Feature<ProbabilityFeatureConfiguration>
{
    public SeagrassFeature(final Codec<ProbabilityFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<ProbabilityFeatureConfiguration> context) {
        boolean flag = false;
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final ProbabilityFeatureConfiguration probabilityFeatureConfiguration = context.config();
        final int i = randomSource.nextInt(8) - randomSource.nextInt(8);
        final int i2 = randomSource.nextInt(8) - randomSource.nextInt(8);
        final int height = worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR, blockPos.getX() + i, blockPos.getZ() + i2);
        final BlockPos blockPos2 = new BlockPos(blockPos.getX() + i, height, blockPos.getZ() + i2);
        if (worldGenLevel.getBlockState(blockPos2).is(Blocks.WATER)) {
            final boolean flag2 = randomSource.nextDouble() < probabilityFeatureConfiguration.probability;
            final BlockState blockState = flag2 ? Blocks.TALL_SEAGRASS.defaultBlockState() : Blocks.SEAGRASS.defaultBlockState();
            if (blockState.canSurvive(worldGenLevel, blockPos2)) {
                if (flag2) {
                    final BlockState blockState2 = ((StateHolder<O, BlockState>)blockState).setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.UPPER);
                    final BlockPos blockPos3 = blockPos2.above();
                    if (worldGenLevel.getBlockState(blockPos3).is(Blocks.WATER)) {
                        worldGenLevel.setBlock(blockPos2, blockState, 2);
                        worldGenLevel.setBlock(blockPos3, blockState2, 2);
                    }
                }
                else {
                    worldGenLevel.setBlock(blockPos2, blockState, 2);
                }
                flag = true;
            }
        }
        return flag;
    }
}
