// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceSphereConfiguration;

public class ReplaceBlobsFeature extends Feature<ReplaceSphereConfiguration>
{
    public ReplaceBlobsFeature(final Codec<ReplaceSphereConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<ReplaceSphereConfiguration> context) {
        final ReplaceSphereConfiguration replaceSphereConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final Block block = replaceSphereConfiguration.targetState.getBlock();
        final BlockPos blockPos = findTarget(worldGenLevel, context.origin().mutable().clamp(Direction.Axis.Y, worldGenLevel.getMinY() + 1, worldGenLevel.getMaxY()), block);
        if (blockPos == null) {
            return false;
        }
        final int i = replaceSphereConfiguration.radius().sample(randomSource);
        final int i2 = replaceSphereConfiguration.radius().sample(randomSource);
        final int i3 = replaceSphereConfiguration.radius().sample(randomSource);
        final int max = Math.max(i, Math.max(i2, i3));
        boolean flag = false;
        for (final BlockPos blockPos2 : BlockPos.withinManhattan(blockPos, i, i2, i3)) {
            if (blockPos2.distManhattan(blockPos) > max) {
                break;
            }
            final BlockState blockState = worldGenLevel.getBlockState(blockPos2);
            if (!blockState.is(block)) {
                continue;
            }
            this.setBlock(worldGenLevel, blockPos2, replaceSphereConfiguration.replaceState);
            flag = true;
        }
        return flag;
    }
    
    private static BlockPos findTarget(final LevelAccessor level, final BlockPos.MutableBlockPos topPos, final Block block) {
        while (topPos.getY() > level.getMinY() + 1) {
            final BlockState blockState = level.getBlockState(topPos);
            if (blockState.is(block)) {
                return topPos;
            }
            topPos.move(Direction.DOWN);
        }
        return null;
    }
}
