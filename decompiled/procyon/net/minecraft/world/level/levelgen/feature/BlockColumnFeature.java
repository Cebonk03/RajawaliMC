// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiPredicate;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;

public class BlockColumnFeature extends Feature<BlockColumnConfiguration>
{
    public BlockColumnFeature(final Codec<BlockColumnConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<BlockColumnConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockColumnConfiguration blockColumnConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final int size = blockColumnConfiguration.layers().size();
        final int[] ints = new int[size];
        int i = 0;
        for (int i2 = 0; i2 < size; ++i2) {
            ints[i2] = blockColumnConfiguration.layers().get(i2).height().sample(randomSource);
            i += ints[i2];
        }
        if (i == 0) {
            return false;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = context.origin().mutable();
        final BlockPos.MutableBlockPos mutableBlockPos2 = mutableBlockPos.mutable().move(blockColumnConfiguration.direction());
        for (int i3 = 0; i3 < i; ++i3) {
            if (!((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)blockColumnConfiguration.allowedPlacement()).test(worldGenLevel, mutableBlockPos2)) {
                truncate(ints, i, i3, blockColumnConfiguration.prioritizeTip());
                break;
            }
            mutableBlockPos2.move(blockColumnConfiguration.direction());
        }
        for (int i3 = 0; i3 < size; ++i3) {
            final int i4 = ints[i3];
            if (i4 != 0) {
                final BlockColumnConfiguration.Layer layer = blockColumnConfiguration.layers().get(i3);
                for (int i5 = 0; i5 < i4; ++i5) {
                    worldGenLevel.setBlock(mutableBlockPos, layer.state().getState(randomSource, mutableBlockPos), 2);
                    mutableBlockPos.move(blockColumnConfiguration.direction());
                }
            }
        }
        return true;
    }
    
    private static void truncate(final int[] layerHeights, final int totalHeight, final int currentHeight, final boolean prioritizeTip) {
        int i = totalHeight - currentHeight;
        final int i2 = prioritizeTip ? 1 : -1;
        final int i3 = prioritizeTip ? 0 : (layerHeights.length - 1);
        int min;
        int n;
        for (int i4 = prioritizeTip ? layerHeights.length : -1, i5 = i3; i5 != i4 && i > 0; i -= min, n = i5, layerHeights[n] -= min, i5 += i2) {
            final int i6 = layerHeights[i5];
            min = Math.min(i6, i);
        }
    }
}
