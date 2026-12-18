// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.BlockTags;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;

public class NetherForestVegetationFeature extends Feature<NetherForestVegetationConfig>
{
    public NetherForestVegetationFeature(final Codec<NetherForestVegetationConfig> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NetherForestVegetationConfig> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final BlockState blockState = worldGenLevel.getBlockState(blockPos.below());
        final NetherForestVegetationConfig netherForestVegetationConfig = context.config();
        final RandomSource randomSource = context.random();
        if (!blockState.is(BlockTags.NYLIUM)) {
            return false;
        }
        final int y = blockPos.getY();
        if (y >= worldGenLevel.getMinY() + 1 && y + 1 <= worldGenLevel.getMaxY()) {
            int i = 0;
            for (int i2 = 0; i2 < netherForestVegetationConfig.spreadWidth * netherForestVegetationConfig.spreadWidth; ++i2) {
                final BlockPos blockPos2 = blockPos.offset(randomSource.nextInt(netherForestVegetationConfig.spreadWidth) - randomSource.nextInt(netherForestVegetationConfig.spreadWidth), randomSource.nextInt(netherForestVegetationConfig.spreadHeight) - randomSource.nextInt(netherForestVegetationConfig.spreadHeight), randomSource.nextInt(netherForestVegetationConfig.spreadWidth) - randomSource.nextInt(netherForestVegetationConfig.spreadWidth));
                final BlockState state = netherForestVegetationConfig.stateProvider.getState(randomSource, blockPos2);
                if (worldGenLevel.isEmptyBlock(blockPos2) && blockPos2.getY() > worldGenLevel.getMinY() && state.canSurvive(worldGenLevel, blockPos2)) {
                    worldGenLevel.setBlock(blockPos2, state, 2);
                    ++i;
                }
            }
            return i > 0;
        }
        return false;
    }
}
