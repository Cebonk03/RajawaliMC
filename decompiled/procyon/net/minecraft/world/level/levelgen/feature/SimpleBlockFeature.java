// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.MossyCarpetBlock;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.LevelReader;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

public class SimpleBlockFeature extends Feature<SimpleBlockConfiguration>
{
    public SimpleBlockFeature(final Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<SimpleBlockConfiguration> context) {
        final SimpleBlockConfiguration simpleBlockConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final BlockState state = simpleBlockConfiguration.toPlace().getState(context.random(), blockPos);
        if (state.canSurvive(worldGenLevel, blockPos)) {
            if (state.getBlock() instanceof DoublePlantBlock) {
                if (!worldGenLevel.isEmptyBlock(blockPos.above())) {
                    return false;
                }
                DoublePlantBlock.placeAt(worldGenLevel, state, blockPos, 2);
            }
            else if (state.getBlock() instanceof MossyCarpetBlock) {
                MossyCarpetBlock.placeAt(worldGenLevel, blockPos, worldGenLevel.getRandom(), 2);
            }
            else {
                worldGenLevel.setBlock(blockPos, state, 2);
            }
            if (simpleBlockConfiguration.scheduleTick()) {
                worldGenLevel.scheduleTick(blockPos, worldGenLevel.getBlockState(blockPos).getBlock(), 1);
            }
            return true;
        }
        return false;
    }
}
