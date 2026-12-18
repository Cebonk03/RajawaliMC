// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceBlockConfiguration;

public class ReplaceBlockFeature extends Feature<ReplaceBlockConfiguration>
{
    public ReplaceBlockFeature(final Codec<ReplaceBlockConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<ReplaceBlockConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final ReplaceBlockConfiguration replaceBlockConfiguration = context.config();
        for (final OreConfiguration.TargetBlockState targetBlockState : replaceBlockConfiguration.targetStates) {
            if (targetBlockState.target.test(worldGenLevel.getBlockState(blockPos), context.random())) {
                worldGenLevel.setBlock(blockPos, targetBlockState.state, 2);
                break;
            }
        }
        return true;
    }
}
