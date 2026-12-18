// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class BlockBlobFeature extends Feature<BlockStateConfiguration>
{
    public BlockBlobFeature(final Codec<BlockStateConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<BlockStateConfiguration> context) {
        BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final BlockStateConfiguration blockStateConfiguration = context.config();
        while (blockPos.getY() > worldGenLevel.getMinY() + 3) {
            if (!worldGenLevel.isEmptyBlock(blockPos.below())) {
                final BlockState blockState = worldGenLevel.getBlockState(blockPos.below());
                if (Feature.isDirt(blockState)) {
                    break;
                }
                if (Feature.isStone(blockState)) {
                    break;
                }
            }
            blockPos = blockPos.below();
        }
        if (blockPos.getY() <= worldGenLevel.getMinY() + 3) {
            return false;
        }
        for (int i = 0; i < 3; ++i) {
            final int randomInt = randomSource.nextInt(2);
            final int randomInt2 = randomSource.nextInt(2);
            final int randomInt3 = randomSource.nextInt(2);
            final float f = (randomInt + randomInt2 + randomInt3) * 0.333f + 0.5f;
            for (final BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-randomInt, -randomInt2, -randomInt3), blockPos.offset(randomInt, randomInt2, randomInt3))) {
                if (blockPos2.distSqr(blockPos) <= f * f) {
                    worldGenLevel.setBlock(blockPos2, blockStateConfiguration.state, 3);
                }
            }
            blockPos = blockPos.offset(-1 + randomSource.nextInt(2), -randomSource.nextInt(2), -1 + randomSource.nextInt(2));
        }
        return true;
    }
}
