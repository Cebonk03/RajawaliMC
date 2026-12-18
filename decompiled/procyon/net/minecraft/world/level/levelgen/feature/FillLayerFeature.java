// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;

public class FillLayerFeature extends Feature<LayerConfiguration>
{
    public FillLayerFeature(final Codec<LayerConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<LayerConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final LayerConfiguration layerConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16; ++i) {
            for (int i2 = 0; i2 < 16; ++i2) {
                final int i3 = blockPos.getX() + i;
                final int i4 = blockPos.getZ() + i2;
                final int i5 = worldGenLevel.getMinY() + layerConfiguration.height;
                mutableBlockPos.set(i3, i5, i4);
                if (worldGenLevel.getBlockState(mutableBlockPos).isAir()) {
                    worldGenLevel.setBlock(mutableBlockPos, layerConfiguration.state, 2);
                }
            }
        }
        return true;
    }
}
