// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.core.RegistryAccess;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.WritableRegistry;
import java.util.List;
import net.minecraft.core.MappedRegistry;
import java.util.ArrayList;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.storage.PrimaryLevelData;
import java.util.stream.Collector;
import net.minecraft.world.level.Level;
import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.HolderLookup;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.resources.ResourceKey;
import java.util.Map;

record WorldDimensions(Map<ResourceKey<LevelStem>, LevelStem> dimensions) {
    public static final MapCodec<WorldDimensions> CODEC;
    private static final Set<ResourceKey<LevelStem>> BUILTIN_ORDER;
    private static final int VANILLA_DIMENSION_COUNT;
    
    public WorldDimensions {
        final LevelStem levelStem = dimensions.get(LevelStem.OVERWORLD);
        if (levelStem == null) {
            throw new IllegalStateException("Overworld settings missing");
        }
    }
    
    public WorldDimensions(final Registry<LevelStem> stemRegistry) {
        this((Map<ResourceKey<LevelStem>, LevelStem>)stemRegistry.listElements().collect(Collectors.toMap((Function<? super Holder.Reference<Object>, ?>)Holder.Reference::key, (Function<? super Holder.Reference<Object>, ?>)Holder.Reference::value)));
    }
    
    public static Stream<ResourceKey<LevelStem>> keysInOrder(final Stream<ResourceKey<LevelStem>> stemKeys) {
        return Stream.concat(WorldDimensions.BUILTIN_ORDER.stream(), (Stream<? extends ResourceKey<LevelStem>>)stemKeys.filter(resourceKey -> !WorldDimensions.BUILTIN_ORDER.contains(resourceKey)));
    }
    
    public WorldDimensions replaceOverworldGenerator(final HolderLookup.Provider registries, final ChunkGenerator chunkGenerator) {
        final HolderLookup<DimensionType> holderLookup = (HolderLookup<DimensionType>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.DIMENSION_TYPE);
        final Map<ResourceKey<LevelStem>, LevelStem> map = withOverworld(holderLookup, this.dimensions, chunkGenerator);
        return new WorldDimensions(map);
    }
    
    public static Map<ResourceKey<LevelStem>, LevelStem> withOverworld(final HolderLookup<DimensionType> dimensionTypeRegistry, final Map<ResourceKey<LevelStem>, LevelStem> dimensions, final ChunkGenerator chunkGenerator) {
        final LevelStem levelStem = dimensions.get(LevelStem.OVERWORLD);
        final Holder<DimensionType> holder = (levelStem == null) ? dimensionTypeRegistry.getOrThrow(BuiltinDimensionTypes.OVERWORLD) : levelStem.type();
        return withOverworld(dimensions, holder, chunkGenerator);
    }
    
    public static Map<ResourceKey<LevelStem>, LevelStem> withOverworld(final Map<ResourceKey<LevelStem>, LevelStem> stemMap, final Holder<DimensionType> dimensionType, final ChunkGenerator chunkGenerator) {
        final ImmutableMap.Builder<ResourceKey<LevelStem>, LevelStem> builder = ImmutableMap.builder();
        builder.putAll(stemMap);
        builder.put(LevelStem.OVERWORLD, new LevelStem(dimensionType, chunkGenerator));
        return builder.buildKeepingLast();
    }
    
    public ChunkGenerator overworld() {
        final LevelStem levelStem = this.dimensions.get(LevelStem.OVERWORLD);
        if (levelStem == null) {
            throw new IllegalStateException("Overworld settings missing");
        }
        return levelStem.generator();
    }
    
    public Optional<LevelStem> get(final ResourceKey<LevelStem> stemKey) {
        return Optional.ofNullable(this.dimensions.get(stemKey));
    }
    
    public ImmutableSet<ResourceKey<Level>> levels() {
        return this.dimensions().keySet().stream().map((Function<? super Object, ?>)Registries::levelStemToLevel).collect((Collector<? super Object, ?, ImmutableSet<ResourceKey<Level>>>)ImmutableSet.toImmutableSet());
    }
    
    public boolean isDebug() {
        return this.overworld() instanceof DebugLevelSource;
    }
    
    private static PrimaryLevelData.SpecialWorldProperty specialWorldProperty(final Registry<LevelStem> stemRegistry) {
        return stemRegistry.getOptional(LevelStem.OVERWORLD).map(levelStem -> {
            final ChunkGenerator chunkGenerator = levelStem.generator();
            if (chunkGenerator instanceof DebugLevelSource) {
                return PrimaryLevelData.SpecialWorldProperty.DEBUG;
            }
            else {
                return (chunkGenerator instanceof FlatLevelSource) ? PrimaryLevelData.SpecialWorldProperty.FLAT : PrimaryLevelData.SpecialWorldProperty.NONE;
            }
        }).orElse(PrimaryLevelData.SpecialWorldProperty.NONE);
    }
    
    static Lifecycle checkStability(final ResourceKey<LevelStem> key, final LevelStem stem) {
        return isVanillaLike(key, stem) ? Lifecycle.stable() : Lifecycle.experimental();
    }
    
    private static boolean isVanillaLike(final ResourceKey<LevelStem> key, final LevelStem stem) {
        if (key == LevelStem.OVERWORLD) {
            return isStableOverworld(stem);
        }
        return (key == LevelStem.NETHER) ? isStableNether(stem) : (key == LevelStem.END && isStableEnd(stem));
    }
    
    private static boolean isStableOverworld(final LevelStem levelStem) {
        final Holder<DimensionType> holder = levelStem.type();
        if (holder.is(BuiltinDimensionTypes.OVERWORLD) || holder.is(BuiltinDimensionTypes.OVERWORLD_CAVES)) {
            final BiomeSource biomeSource = levelStem.generator().getBiomeSource();
            if (biomeSource instanceof final MultiNoiseBiomeSource multiNoiseBiomeSource) {
                if (!multiNoiseBiomeSource.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    private static boolean isStableNether(final LevelStem levelStem) {
        if (levelStem.type().is(BuiltinDimensionTypes.NETHER)) {
            final ChunkGenerator generator = levelStem.generator();
            if (generator instanceof final NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
                if (noiseBasedChunkGenerator.stable(NoiseGeneratorSettings.NETHER)) {
                    final BiomeSource biomeSource = noiseBasedChunkGenerator.getBiomeSource();
                    if (biomeSource instanceof final MultiNoiseBiomeSource multiNoiseBiomeSource) {
                        if (multiNoiseBiomeSource.stable(MultiNoiseBiomeSourceParameterLists.NETHER)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    
    private static boolean isStableEnd(final LevelStem levelStem) {
        if (levelStem.type().is(BuiltinDimensionTypes.END)) {
            final ChunkGenerator generator = levelStem.generator();
            if (generator instanceof final NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
                if (noiseBasedChunkGenerator.stable(NoiseGeneratorSettings.END) && noiseBasedChunkGenerator.getBiomeSource() instanceof TheEndBiomeSource) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public Complete bake(final Registry<LevelStem> stemRegistry) {
        final Stream<ResourceKey<LevelStem>> stream = Stream.concat(stemRegistry.registryKeySet().stream(), this.dimensions.keySet().stream()).distinct();
        record Entry(ResourceKey<LevelStem> key, LevelStem value) {
            RegistrationInfo registrationInfo() {
                return new RegistrationInfo(Optional.empty(), WorldDimensions.checkStability(this.key, this.value));
            }
        }
        final List<Entry> list = new ArrayList<Entry>();
        keysInOrder(stream).forEach(resourceKey -> stemRegistry.getOptional(resourceKey).or(() -> Optional.ofNullable(this.dimensions.get(resourceKey))).ifPresent(levelStem -> list.add(new Entry(resourceKey, levelStem))));
        final Lifecycle lifecycle = (list.size() == WorldDimensions.VANILLA_DIMENSION_COUNT) ? Lifecycle.stable() : Lifecycle.experimental();
        final WritableRegistry<LevelStem> writableRegistry = new MappedRegistry<LevelStem>(Registries.LEVEL_STEM, lifecycle);
        list.forEach(entry -> writableRegistry.register(entry.key, entry.value, entry.registrationInfo()));
        final Registry<LevelStem> frozen = writableRegistry.freeze();
        final PrimaryLevelData.SpecialWorldProperty specialWorldProperty = specialWorldProperty(frozen);
        return new Complete(frozen.freeze(), specialWorldProperty);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.unboundedMap(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.LEVEL_STEM), LevelStem.CODEC).fieldOf("dimensions").forGetter(WorldDimensions::dimensions)).apply(instance, instance.stable(WorldDimensions::new)));
        BUILTIN_ORDER = ImmutableSet.of(LevelStem.OVERWORLD, LevelStem.NETHER, LevelStem.END);
        VANILLA_DIMENSION_COUNT = WorldDimensions.BUILTIN_ORDER.size();
    }
    
    record Complete(Registry<LevelStem> dimensions, PrimaryLevelData.SpecialWorldProperty specialWorldProperty) {
        public Lifecycle lifecycle() {
            return this.dimensions.registryLifecycle();
        }
        
        public RegistryAccess.Frozen dimensionsRegistryAccess() {
            return new RegistryAccess.ImmutableRegistryAccess(List.of(this.dimensions)).freeze();
        }
    }
}
