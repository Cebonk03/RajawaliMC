// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;

public class RandomBooleanSelectorFeature extends Feature<RandomBooleanFeatureConfiguration>
{
    public RandomBooleanSelectorFeature(final Codec<RandomBooleanFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<RandomBooleanFeatureConfiguration> context) {
        final RandomSource randomSource = context.random();
        final RandomBooleanFeatureConfiguration randomBooleanFeatureConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final BlockPos blockPos = context.origin();
        final boolean randomBoolean = randomSource.nextBoolean();
        return (randomBoolean ? randomBooleanFeatureConfiguration.featureTrue : randomBooleanFeatureConfiguration.featureFalse).value().place(worldGenLevel, chunkGenerator, randomSource, blockPos);
    }
}
