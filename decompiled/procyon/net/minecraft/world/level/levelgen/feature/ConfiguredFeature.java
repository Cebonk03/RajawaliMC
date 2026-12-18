// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

record ConfiguredFeature<FC extends FeatureConfiguration, F extends Feature<FC>>(F feature, FC config) {
    public static final Codec<ConfiguredFeature<?, ?>> DIRECT_CODEC;
    public static final Codec<Holder<ConfiguredFeature<?, ?>>> CODEC;
    public static final Codec<HolderSet<ConfiguredFeature<?, ?>>> LIST_CODEC;
    
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
        return this.feature.place(this.config, level, chunkGenerator, random, pos);
    }
    
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat((Stream<? extends ConfiguredFeature<?, ?>>)Stream.of(this), (Stream<? extends ConfiguredFeature<?, ?>>)this.config.getFeatures());
    }
    
    @Override
    public String toString() {
        return "Configured: " + String.valueOf(this.feature) + ": " + String.valueOf(this.config);
    }
    
    static {
        DIRECT_CODEC = BuiltInRegistries.FEATURE.byNameCodec().dispatch(configuredFeature -> configuredFeature.feature, (Function<? super Feature<?>, ? extends MapCodec<? extends ConfiguredFeature<?, ?>>>)Feature::configuredCodec);
        CODEC = RegistryFileCodec.create(Registries.CONFIGURED_FEATURE, ConfiguredFeature.DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registries.CONFIGURED_FEATURE, ConfiguredFeature.DIRECT_CODEC);
    }
}
