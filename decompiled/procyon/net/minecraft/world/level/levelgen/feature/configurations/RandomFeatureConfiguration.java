// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import java.util.List;
import com.mojang.serialization.Codec;

public class RandomFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<RandomFeatureConfiguration> CODEC;
    public final List<WeightedPlacedFeature> features;
    public final Holder<PlacedFeature> defaultFeature;
    
    public RandomFeatureConfiguration(final List<WeightedPlacedFeature> features, final Holder<PlacedFeature> defaultFeature) {
        this.features = features;
        this.defaultFeature = defaultFeature;
    }
    
    @Override
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(this.features.stream().flatMap(weightedPlacedFeature -> weightedPlacedFeature.feature.value().getFeatures()), (Stream<? extends ConfiguredFeature<?, ?>>)this.defaultFeature.value().getFeatures());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.apply2(RandomFeatureConfiguration::new, WeightedPlacedFeature.CODEC.listOf().fieldOf("features").forGetter(config -> config.features), PlacedFeature.CODEC.fieldOf("default").forGetter(config -> config.defaultFeature)));
    }
}
