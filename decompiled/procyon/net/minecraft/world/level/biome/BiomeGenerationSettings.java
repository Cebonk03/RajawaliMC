// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.core.HolderGetter;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.Util;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Collectors;
import com.google.common.base.Suppliers;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.Holder;
import java.util.function.Function;
import java.util.Set;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.List;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class BiomeGenerationSettings
{
    private static final Logger LOGGER;
    public static final BiomeGenerationSettings EMPTY;
    public static final MapCodec<BiomeGenerationSettings> CODEC;
    private final HolderSet<ConfiguredWorldCarver<?>> carvers;
    private final List<HolderSet<PlacedFeature>> features;
    private final Supplier<List<ConfiguredFeature<?, ?>>> flowerFeatures;
    private final Supplier<Set<PlacedFeature>> featureSet;
    
    BiomeGenerationSettings(final HolderSet<ConfiguredWorldCarver<?>> carvers, final List<HolderSet<PlacedFeature>> features) {
        this.carvers = carvers;
        this.features = features;
        this.flowerFeatures = (Supplier<List<ConfiguredFeature<?, ?>>>)Suppliers.memoize(() -> features.stream().flatMap(HolderSet::stream).map(Holder::value).flatMap(PlacedFeature::getFeatures).filter(features1 -> features1.feature() == Feature.FLOWER).collect(ImmutableList.toImmutableList()));
        this.featureSet = (Supplier<Set<PlacedFeature>>)Suppliers.memoize(() -> features.stream().flatMap(HolderSet::stream).map(Holder::value).collect(Collectors.toSet()));
    }
    
    public Iterable<Holder<ConfiguredWorldCarver<?>>> getCarvers() {
        return this.carvers;
    }
    
    public List<ConfiguredFeature<?, ?>> getFlowerFeatures() {
        return this.flowerFeatures.get();
    }
    
    public List<HolderSet<PlacedFeature>> features() {
        return this.features;
    }
    
    public boolean hasFeature(final PlacedFeature feature) {
        return this.featureSet.get().contains(feature);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY = new BiomeGenerationSettings((HolderSet<ConfiguredWorldCarver<?>>)HolderSet.direct((Holder<Object>[])new Holder[0]), List.of());
        CODEC = RecordCodecBuilder.mapCodec(instance -> {
            final Codec<HolderSet<ConfiguredWorldCarver<?>>> list_CODEC = ConfiguredWorldCarver.LIST_CODEC;
            final Logger logger = BiomeGenerationSettings.LOGGER;
            Objects.requireNonNull(logger);
            final String prefix;
            list_CODEC.promotePartial(Util.prefix(prefix, logger::error)).fieldOf("carvers").forGetter(biomeGenerationSettings -> biomeGenerationSettings.carvers);
            final Codec<List<HolderSet<PlacedFeature>>> list_OF_LISTS_CODEC = PlacedFeature.LIST_OF_LISTS_CODEC;
            final Logger logger2 = BiomeGenerationSettings.LOGGER;
            Objects.requireNonNull(logger2);
            final App t1;
            final String prefix2;
            return instance.group(t1, list_OF_LISTS_CODEC.promotePartial(Util.prefix(prefix2, logger2::error)).fieldOf("features").forGetter(settings -> settings.features)).apply(instance, BiomeGenerationSettings::new);
        });
    }
    
    public static class Builder extends PlainBuilder
    {
        private final HolderGetter<PlacedFeature> placedFeatures;
        private final HolderGetter<ConfiguredWorldCarver<?>> worldCarvers;
        
        public Builder(final HolderGetter<PlacedFeature> placedFeatures, final HolderGetter<ConfiguredWorldCarver<?>> worldCarvers) {
            this.placedFeatures = placedFeatures;
            this.worldCarvers = worldCarvers;
        }
        
        public Builder addFeature(final GenerationStep.Decoration decoration, final ResourceKey<PlacedFeature> feature) {
            this.addFeature(decoration.ordinal(), this.placedFeatures.getOrThrow(feature));
            return this;
        }
        
        public Builder addCarver(final ResourceKey<ConfiguredWorldCarver<?>> carver) {
            this.addCarver(this.worldCarvers.getOrThrow(carver));
            return this;
        }
    }
    
    public static class PlainBuilder
    {
        private final List<Holder<ConfiguredWorldCarver<?>>> carvers;
        private final List<List<Holder<PlacedFeature>>> features;
        
        public PlainBuilder() {
            this.carvers = new ArrayList<Holder<ConfiguredWorldCarver<?>>>();
            this.features = new ArrayList<List<Holder<PlacedFeature>>>();
        }
        
        public PlainBuilder addFeature(final GenerationStep.Decoration decoration, final Holder<PlacedFeature> feature) {
            return this.addFeature(decoration.ordinal(), feature);
        }
        
        public PlainBuilder addFeature(final int step, final Holder<PlacedFeature> feature) {
            this.addFeatureStepsUpTo(step);
            this.features.get(step).add(feature);
            return this;
        }
        
        public PlainBuilder addCarver(final Holder<ConfiguredWorldCarver<?>> carver) {
            this.carvers.add(carver);
            return this;
        }
        
        private void addFeatureStepsUpTo(final int step) {
            while (this.features.size() <= step) {
                this.features.add((List<Holder<PlacedFeature>>)Lists.newArrayList());
            }
        }
        
        public BiomeGenerationSettings build() {
            return new BiomeGenerationSettings((HolderSet<ConfiguredWorldCarver<?>>)HolderSet.direct((List<? extends Holder<Object>>)this.carvers), (List<HolderSet<PlacedFeature>>)this.features.stream().map((Function<? super Object, ?>)HolderSet::direct).collect((Collector<? super Object, ?, ImmutableList<? super Object>>)ImmutableList.toImmutableList()));
        }
    }
}
