// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;

public class RandomSelectorFeature extends Feature<RandomFeatureConfiguration>
{
    public RandomSelectorFeature(final Codec<RandomFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<RandomFeatureConfiguration> context) {
        final RandomFeatureConfiguration randomFeatureConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final BlockPos blockPos = context.origin();
        for (final WeightedPlacedFeature weightedPlacedFeature : randomFeatureConfiguration.features) {
            if (randomSource.nextFloat() < weightedPlacedFeature.chance) {
                return weightedPlacedFeature.place(worldGenLevel, chunkGenerator, randomSource, blockPos);
            }
        }
        return randomFeatureConfiguration.defaultFeature.value().place(worldGenLevel, chunkGenerator, randomSource, blockPos);
    }
}
