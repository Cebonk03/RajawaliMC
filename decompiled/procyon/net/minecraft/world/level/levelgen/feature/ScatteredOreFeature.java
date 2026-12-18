// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.Vec3i;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class ScatteredOreFeature extends Feature<OreConfiguration>
{
    private static final int MAX_DIST_FROM_ORIGIN = 7;
    
    ScatteredOreFeature(final Codec<OreConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<OreConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final OreConfiguration oreConfiguration = context.config();
        final BlockPos blockPos = context.origin();
        final int randomInt = randomSource.nextInt(oreConfiguration.size + 1);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < randomInt; ++i) {
            this.offsetTargetPos(mutableBlockPos, randomSource, blockPos, Math.min(i, 7));
            final BlockState blockState = worldGenLevel.getBlockState(mutableBlockPos);
            for (final OreConfiguration.TargetBlockState targetBlockState : oreConfiguration.targetStates) {
                final BlockState state = blockState;
                final WorldGenLevel obj = worldGenLevel;
                Objects.requireNonNull(obj);
                if (OreFeature.canPlaceOre(state, obj::getBlockState, randomSource, oreConfiguration, targetBlockState, mutableBlockPos)) {
                    worldGenLevel.setBlock(mutableBlockPos, targetBlockState.state, 2);
                    break;
                }
            }
        }
        return true;
    }
    
    private void offsetTargetPos(final BlockPos.MutableBlockPos mutablePos, final RandomSource random, final BlockPos pos, final int magnitude) {
        final int randomPlacementInOneAxisRelativeToOrigin = this.getRandomPlacementInOneAxisRelativeToOrigin(random, magnitude);
        final int randomPlacementInOneAxisRelativeToOrigin2 = this.getRandomPlacementInOneAxisRelativeToOrigin(random, magnitude);
        final int randomPlacementInOneAxisRelativeToOrigin3 = this.getRandomPlacementInOneAxisRelativeToOrigin(random, magnitude);
        mutablePos.setWithOffset(pos, randomPlacementInOneAxisRelativeToOrigin, randomPlacementInOneAxisRelativeToOrigin2, randomPlacementInOneAxisRelativeToOrigin3);
    }
    
    private int getRandomPlacementInOneAxisRelativeToOrigin(final RandomSource random, final int magnitude) {
        return Math.round((random.nextFloat() - random.nextFloat()) * magnitude);
    }
}
