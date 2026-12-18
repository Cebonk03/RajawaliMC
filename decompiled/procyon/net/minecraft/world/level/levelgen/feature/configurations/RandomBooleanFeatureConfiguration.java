// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class RandomBooleanFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<RandomBooleanFeatureConfiguration> CODEC;
    public final Holder<PlacedFeature> featureTrue;
    public final Holder<PlacedFeature> featureFalse;
    
    public RandomBooleanFeatureConfiguration(final Holder<PlacedFeature> featureTrue, final Holder<PlacedFeature> featureFalse) {
        this.featureTrue = featureTrue;
        this.featureFalse = featureFalse;
    }
    
    @Override
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat((Stream<? extends ConfiguredFeature<?, ?>>)this.featureTrue.value().getFeatures(), (Stream<? extends ConfiguredFeature<?, ?>>)this.featureFalse.value().getFeatures());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(PlacedFeature.CODEC.fieldOf("feature_true").forGetter(config -> config.featureTrue), PlacedFeature.CODEC.fieldOf("feature_false").forGetter(config -> config.featureFalse)).apply(instance, RandomBooleanFeatureConfiguration::new));
    }
}
