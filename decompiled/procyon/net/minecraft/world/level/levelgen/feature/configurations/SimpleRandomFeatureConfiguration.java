// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.Codec;

public class SimpleRandomFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<SimpleRandomFeatureConfiguration> CODEC;
    public final HolderSet<PlacedFeature> features;
    
    public SimpleRandomFeatureConfiguration(final HolderSet<PlacedFeature> features) {
        this.features = features;
    }
    
    @Override
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return this.features.stream().flatMap(holder -> holder.value().getFeatures());
    }
    
    static {
        CODEC = ExtraCodecs.nonEmptyHolderSet(PlacedFeature.LIST_CODEC).fieldOf("features").xmap((Function<? super HolderSet<PlacedFeature>, ? extends SimpleRandomFeatureConfiguration>)SimpleRandomFeatureConfiguration::new, config -> config.features).codec();
    }
}
