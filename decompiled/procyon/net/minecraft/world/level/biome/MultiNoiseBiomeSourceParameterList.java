// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import java.util.Optional;
import com.mojang.serialization.DataResult;
import java.util.stream.Stream;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import com.google.common.collect.ImmutableList;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryFileCodec;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class MultiNoiseBiomeSourceParameterList
{
    public static final Codec<MultiNoiseBiomeSourceParameterList> DIRECT_CODEC;
    public static final Codec<Holder<MultiNoiseBiomeSourceParameterList>> CODEC;
    private final Preset preset;
    private final Climate.ParameterList<Holder<Biome>> parameters;
    
    public MultiNoiseBiomeSourceParameterList(final Preset preset, final HolderGetter<Biome> biomes) {
        this.preset = preset;
        final Preset.SourceProvider provider = preset.provider;
        Objects.requireNonNull(biomes);
        this.parameters = (Climate.ParameterList<Holder<Biome>>)provider.apply(biomes::getOrThrow);
    }
    
    public Climate.ParameterList<Holder<Biome>> parameters() {
        return this.parameters;
    }
    
    public static Map<Preset, Climate.ParameterList<ResourceKey<Biome>>> knownPresets() {
        return Preset.BY_NAME.values().stream().collect(Collectors.toMap(preset -> preset, preset -> preset.provider().apply(biomeKey -> biomeKey)));
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Preset.CODEC.fieldOf("preset").forGetter(parameterList -> parameterList.preset), RegistryOps.retrieveGetter((ResourceKey<? extends Registry<?>>)Registries.BIOME)).apply(instance, MultiNoiseBiomeSourceParameterList::new));
        CODEC = RegistryFileCodec.create(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, MultiNoiseBiomeSourceParameterList.DIRECT_CODEC);
    }
    
    record Preset(Identifier id, SourceProvider provider) {
        public static final Preset NETHER;
        public static final Preset OVERWORLD;
        static final Map<Identifier, Preset> BY_NAME;
        public static final Codec<Preset> CODEC;
        
        static <T> Climate.ParameterList<T> generateOverworldBiomes(final Function<ResourceKey<Biome>, T> valueGetter) {
            final ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
            new OverworldBiomeBuilder().addBiomes(pair -> builder.add(pair.mapSecond(valueGetter)));
            return new Climate.ParameterList<T>(builder.build());
        }
        
        public Stream<ResourceKey<Biome>> usedBiomes() {
            return this.provider.apply(biomeKey -> biomeKey).values().stream().map((Function<? super Object, ? extends ResourceKey<Biome>>)Pair::getSecond).distinct();
        }
        
        static {
            NETHER = new Preset(Identifier.withDefaultNamespace("nether"), new SourceProvider() {
                @Override
                public <T> Climate.ParameterList<T> apply(final Function<ResourceKey<Biome>, T> valueGetter) {
                    return new Climate.ParameterList<T>((List<Pair<Climate.ParameterPoint, T>>)List.of((Pair<Climate.ParameterPoint, T>)Pair.of(Climate.parameters(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f), valueGetter.apply(Biomes.NETHER_WASTES)), (Pair<Climate.ParameterPoint, T>)Pair.of(Climate.parameters(0.0f, -0.5f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f), valueGetter.apply(Biomes.SOUL_SAND_VALLEY)), (Pair<Climate.ParameterPoint, T>)Pair.of(Climate.parameters(0.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f), valueGetter.apply(Biomes.CRIMSON_FOREST)), (Pair<Climate.ParameterPoint, T>)Pair.of(Climate.parameters(0.0f, 0.5f, 0.0f, 0.0f, 0.0f, 0.0f, 0.375f), valueGetter.apply(Biomes.WARPED_FOREST)), (Pair<Climate.ParameterPoint, T>)Pair.of(Climate.parameters(-0.5f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.175f), valueGetter.apply(Biomes.BASALT_DELTAS))));
                }
            });
            OVERWORLD = new Preset(Identifier.withDefaultNamespace("overworld"), new SourceProvider() {
                @Override
                public <T> Climate.ParameterList<T> apply(final Function<ResourceKey<Biome>, T> valueGetter) {
                    return Preset.generateOverworldBiomes(valueGetter);
                }
            });
            BY_NAME = Stream.of(new Preset[] { Preset.NETHER, Preset.OVERWORLD }).collect(Collectors.toMap((Function<? super Preset, ? extends Identifier>)Preset::id, preset -> preset));
            CODEC = Identifier.CODEC.flatXmap(resourceName -> Optional.ofNullable(Preset.BY_NAME.get(resourceName)).map((Function<? super Preset, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown preset: " + String.valueOf(resourceName))), preset -> DataResult.success(preset.id));
        }
        
        @FunctionalInterface
        interface SourceProvider
        {
             <T> Climate.ParameterList<T> apply(final Function<ResourceKey<Biome>, T> p0);
        }
    }
}
