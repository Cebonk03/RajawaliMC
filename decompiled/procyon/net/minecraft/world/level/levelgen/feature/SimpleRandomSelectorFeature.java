// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;

public class SimpleRandomSelectorFeature extends Feature<SimpleRandomFeatureConfiguration>
{
    public SimpleRandomSelectorFeature(final Codec<SimpleRandomFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<SimpleRandomFeatureConfiguration> context) {
        final RandomSource randomSource = context.random();
        final SimpleRandomFeatureConfiguration simpleRandomFeatureConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final int randomInt = randomSource.nextInt(simpleRandomFeatureConfiguration.features.size());
        final PlacedFeature placedFeature = simpleRandomFeatureConfiguration.features.get(randomInt).value();
        return placedFeature.place(worldGenLevel, chunkGenerator, randomSource, blockPos);
    }
}
