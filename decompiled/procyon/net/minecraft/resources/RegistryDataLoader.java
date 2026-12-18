// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import java.util.function.BiConsumer;
import net.minecraft.core.MappedRegistry;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import net.minecraft.world.entity.animal.cow.CowVariant;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import net.minecraft.world.entity.animal.pig.PigVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.network.chat.ChatType;
import net.minecraft.world.level.biome.Biome;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Util;
import com.mojang.logging.LogUtils;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtOps;
import java.util.Iterator;
import net.minecraft.tags.TagLoader;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.registry.PaperRegistryAccess;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import com.mojang.serialization.DataResult;
import java.io.Reader;
import io.papermc.paper.registry.PaperRegistryListenerManager;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.StrictJsonParser;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.server.packs.resources.Resource;
import com.google.gson.JsonElement;
import com.mojang.serialization.Decoder;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import java.util.Locale;
import java.io.Writer;
import java.io.PrintWriter;
import java.io.StringWriter;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.WritableRegistry;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.mojang.serialization.Lifecycle;
import java.util.HashMap;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.core.Registry;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.ResourceManager;
import java.util.List;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.RegistrationInfo;
import java.util.Comparator;
import org.slf4j.Logger;

public class RegistryDataLoader
{
    private static final Logger LOGGER;
    private static final Comparator<ResourceKey<?>> ERROR_KEY_COMPARATOR;
    private static final RegistrationInfo NETWORK_REGISTRATION_INFO;
    private static final Function<Optional<KnownPack>, RegistrationInfo> REGISTRATION_INFO_CACHE;
    public static final List<RegistryData<?>> WORLDGEN_REGISTRIES;
    public static final List<RegistryData<?>> DIMENSION_REGISTRIES;
    public static final List<RegistryData<?>> SYNCHRONIZED_REGISTRIES;
    
    public static RegistryAccess.Frozen load(final ResourceManager resourceManager, final List<HolderLookup.RegistryLookup<?>> registryLookups, final List<RegistryData<?>> registryData) {
        return load((loader, infoLookup) -> loader.loadFromResources(resourceManager, infoLookup), registryLookups, registryData);
    }
    
    public static RegistryAccess.Frozen load(final Map<ResourceKey<? extends Registry<?>>, NetworkedRegistryData> elements, final ResourceProvider resourceProvider, final List<HolderLookup.RegistryLookup<?>> registryLookups, final List<RegistryData<?>> registryData) {
        return load((loader, infoLookup) -> loader.loadFromNetwork(elements, resourceProvider, infoLookup), registryLookups, registryData);
    }
    
    private static RegistryAccess.Frozen load(final LoadingFunction loadingFunction, final List<HolderLookup.RegistryLookup<?>> registryLookups, final List<RegistryData<?>> registryData) {
        final Map<ResourceKey<?>, Exception> map = new HashMap<ResourceKey<?>, Exception>();
        final List<Loader<?>> list = registryData.stream().map(registryData1 -> registryData1.create(Lifecycle.stable(), map)).collect((Collector<? super Object, ?, List<Loader<?>>>)Collectors.toUnmodifiableList());
        final RegistryOps.RegistryInfoLookup registryInfoLookup = createContext(registryLookups, list);
        list.forEach(loader -> loadingFunction.apply(loader, registryInfoLookup));
        list.forEach(loader -> {
            final Registry<?> registry = loader.registry();
            try {
                registry.freeze();
            }
            catch (final Exception var4x) {
                map.put(registry.key(), var4x);
            }
            if (loader.data.requiredNonEmpty && registry.size() == 0) {
                map.put(registry.key(), new IllegalStateException("Registry must be non-empty: " + String.valueOf(registry.key().identifier())));
            }
            return;
        });
        if (!map.isEmpty()) {
            throw logErrors(map);
        }
        return new RegistryAccess.ImmutableRegistryAccess((List<? extends Registry<?>>)list.stream().map((Function<? super Object, ?>)Loader::registry).toList()).freeze();
    }
    
    private static RegistryOps.RegistryInfoLookup createContext(final List<HolderLookup.RegistryLookup<?>> registryLookups, final List<Loader<?>> loaders) {
        final Map<ResourceKey<? extends Registry<?>>, RegistryOps.RegistryInfo<?>> map = new HashMap<ResourceKey<? extends Registry<?>>, RegistryOps.RegistryInfo<?>>();
        registryLookups.forEach(registryLookup -> map.put(registryLookup.key(), createInfoForContextRegistry((HolderLookup.RegistryLookup<Object>)registryLookup)));
        loaders.forEach(loader -> map.put(loader.registry.key(), createInfoForNewRegistry(loader.registry)));
        final HolderLookup.Provider providerForBuilders = HolderLookup.Provider.create(Stream.concat(registryLookups.stream(), loaders.stream().map((Function<? super Object, ? extends HolderLookup.RegistryLookup<?>>)Loader::registry)));
        return new RegistryOps.RegistryInfoLookup() {
            @Override
            public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return Optional.ofNullable((RegistryOps.RegistryInfo<T>)map.get(registryKey));
            }
            
            @Override
            public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                return providerForBuilders;
            }
        };
    }
    
    private static <T> RegistryOps.RegistryInfo<T> createInfoForNewRegistry(final WritableRegistry<T> registry) {
        return new RegistryOps.RegistryInfo<T>(registry, registry.createRegistrationLookup(), registry.registryLifecycle());
    }
    
    private static <T> RegistryOps.RegistryInfo<T> createInfoForContextRegistry(final HolderLookup.RegistryLookup<T> registryLookup) {
        return new RegistryOps.RegistryInfo<T>(registryLookup, registryLookup, registryLookup.registryLifecycle());
    }
    
    private static ReportedException logErrors(final Map<ResourceKey<?>, Exception> errors) {
        printFullDetailsToLog(errors);
        return createReportWithBriefInfo(errors);
    }
    
    private static void printFullDetailsToLog(final Map<ResourceKey<?>, Exception> errors) {
        final StringWriter stringWriter = new StringWriter();
        final PrintWriter printWriter = new PrintWriter(stringWriter);
        final Map<Identifier, Map<Identifier, Exception>> map = errors.entrySet().stream().collect((Collector<? super Object, ?, Map<Identifier, Map<Identifier, Exception>>>)Collectors.groupingBy(entry -> entry.getKey().registry(), Collectors.toMap(entry -> entry.getKey().identifier(), (Function<? super Object, ?>)Map.Entry::getValue)));
        map.entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByKey()).forEach(entry -> {
            printWriter.printf(Locale.ROOT, "> Errors in registry %s:%n", entry.getKey());
            entry.getValue().entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry1 -> {
                printWriter.printf(Locale.ROOT, ">> Errors in element %s:%n", entry1.getKey());
                entry1.getValue().printStackTrace(printWriter);
            });
            return;
        });
        printWriter.flush();
        RegistryDataLoader.LOGGER.error("Registry loading errors:\n{}", stringWriter);
    }
    
    private static ReportedException createReportWithBriefInfo(final Map<ResourceKey<?>, Exception> errors) {
        final CrashReport crashReport = CrashReport.forThrowable(new IllegalStateException("Failed to load registries due to errors"), "Registry Loading");
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Loading info");
        crashReportCategory.setDetail("Errors", () -> {
            final StringBuilder stringBuilder = new StringBuilder();
            errors.entrySet().stream().sorted(Map.Entry.comparingByKey((Comparator<? super Object>)RegistryDataLoader.ERROR_KEY_COMPARATOR)).forEach(entry -> stringBuilder.append("\n\t\t").append(entry.getKey().registry()).append("/").append(entry.getKey().identifier()).append(": ").append(entry.getValue().getMessage()));
            return stringBuilder.toString();
        });
        return new ReportedException(crashReport);
    }
    
    private static <E> void loadElementFromResource(final WritableRegistry<E> registry, final Decoder<E> codec, final RegistryOps<JsonElement> ops, final ResourceKey<E> resourceKey, final Resource resource, final RegistrationInfo registrationInfo, final Conversions conversions) throws IOException {
        try (final Reader reader = resource.openAsReader()) {
            final JsonElement jsonElement = StrictJsonParser.parse(reader);
            final DataResult<E> dataResult = codec.parse(ops, jsonElement);
            final E orThrow = dataResult.getOrThrow();
            PaperRegistryListenerManager.INSTANCE.registerWithListeners(registry, resourceKey, orThrow, registrationInfo, conversions);
        }
    }
    
    static <E> void loadContentsFromManager(final ResourceManager resourceManager, final RegistryOps.RegistryInfoLookup registryInfoLookup, final WritableRegistry<E> registry, final Decoder<E> codec, final Map<ResourceKey<?>, Exception> loadingErrors) {
        final FileToIdConverter fileToIdConverter = FileToIdConverter.registry(registry.key());
        final RegistryOps<JsonElement> registryOps = RegistryOps.create((DynamicOps<JsonElement>)JsonOps.INSTANCE, registryInfoLookup);
        final Conversions conversions = new Conversions(registryInfoLookup);
        for (final Map.Entry<Identifier, Resource> entry : fileToIdConverter.listMatchingResources(resourceManager).entrySet()) {
            final Identifier identifier = entry.getKey();
            final ResourceKey<E> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<E>>)registry.key(), fileToIdConverter.fileToId(identifier));
            final Resource resource = entry.getValue();
            final RegistrationInfo registrationInfo = RegistryDataLoader.REGISTRATION_INFO_CACHE.apply(resource.knownPackInfo());
            try {
                loadElementFromResource(registry, codec, registryOps, resourceKey, resource, registrationInfo, conversions);
            }
            catch (final Exception var14) {
                loadingErrors.put(resourceKey, new IllegalStateException(String.format(Locale.ROOT, "Failed to parse %s from pack %s", identifier, resource.sourcePackId()), var14));
            }
        }
        PaperRegistryAccess.instance().lockReferenceHolders(registry.key());
        PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.key(), conversions);
        TagLoader.loadTagsForRegistry(resourceManager, registry, ReloadableRegistrarEvent.Cause.INITIAL);
    }
    
    static <E> void loadContentsFromNetwork(final Map<ResourceKey<? extends Registry<?>>, NetworkedRegistryData> elements, final ResourceProvider resourceProvider, final RegistryOps.RegistryInfoLookup registryInfoLookup, final WritableRegistry<E> registry, final Decoder<E> codec, final Map<ResourceKey<?>, Exception> loadingErrors) {
        final NetworkedRegistryData networkedRegistryData = elements.get(registry.key());
        if (networkedRegistryData != null) {
            final RegistryOps<Tag> registryOps = RegistryOps.create((DynamicOps<Tag>)NbtOps.INSTANCE, registryInfoLookup);
            final RegistryOps<JsonElement> registryOps2 = RegistryOps.create((DynamicOps<JsonElement>)JsonOps.INSTANCE, registryInfoLookup);
            final FileToIdConverter fileToIdConverter = FileToIdConverter.registry(registry.key());
            final Conversions conversions = new Conversions(registryInfoLookup);
            for (final RegistrySynchronization.PackedRegistryEntry packedRegistryEntry : networkedRegistryData.elements) {
                final ResourceKey<E> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<E>>)registry.key(), packedRegistryEntry.id());
                final Optional<Tag> optional = packedRegistryEntry.data();
                if (optional.isPresent()) {
                    try {
                        final DataResult<E> dataResult = codec.parse(registryOps, optional.get());
                        final E orThrow = dataResult.getOrThrow();
                        registry.register(resourceKey, orThrow, RegistryDataLoader.NETWORK_REGISTRATION_INFO);
                    }
                    catch (final Exception var16) {
                        loadingErrors.put(resourceKey, new IllegalStateException(String.format(Locale.ROOT, "Failed to parse value %s from server", optional.get()), var16));
                    }
                }
                else {
                    final Identifier identifier = fileToIdConverter.idToFile(packedRegistryEntry.id());
                    try {
                        final Resource resourceOrThrow = resourceProvider.getResourceOrThrow(identifier);
                        loadElementFromResource(registry, codec, registryOps2, resourceKey, resourceOrThrow, RegistryDataLoader.NETWORK_REGISTRATION_INFO, conversions);
                    }
                    catch (final Exception var17) {
                        loadingErrors.put(resourceKey, new IllegalStateException("Failed to parse local data", var17));
                    }
                }
            }
            TagLoader.loadTagsFromNetwork(networkedRegistryData.tags, registry);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_KEY_COMPARATOR = Comparator.comparing((Function<? super ResourceKey<?>, ? extends Comparable>)ResourceKey::registry).thenComparing((Function<? super ResourceKey<?>, ? extends Comparable>)ResourceKey::identifier);
        NETWORK_REGISTRATION_INFO = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
        REGISTRATION_INFO_CACHE = Util.memoize(optional -> {
            final Lifecycle lifecycle = optional.map(KnownPack::isVanilla).map(_boolean -> Lifecycle.stable()).orElse(Lifecycle.experimental());
            return new RegistrationInfo(optional, lifecycle);
        });
        WORLDGEN_REGISTRIES = List.of((RegistryData[])new RegistryData[] { new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DIMENSION_TYPE, (Codec<T>)DimensionType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.BIOME, (Codec<T>)Biome.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CHAT_TYPE, (Codec<T>)ChatType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CONFIGURED_CARVER, (Codec<T>)ConfiguredWorldCarver.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CONFIGURED_FEATURE, (Codec<T>)ConfiguredFeature.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PLACED_FEATURE, (Codec<T>)PlacedFeature.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.STRUCTURE, (Codec<T>)Structure.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.STRUCTURE_SET, (Codec<T>)StructureSet.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PROCESSOR_LIST, (Codec<T>)StructureProcessorType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TEMPLATE_POOL, (Codec<T>)StructureTemplatePool.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.NOISE_SETTINGS, (Codec<T>)NoiseGeneratorSettings.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.NOISE, (Codec<T>)NormalNoise.NoiseParameters.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DENSITY_FUNCTION, (Codec<T>)DensityFunction.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.WORLD_PRESET, (Codec<T>)WorldPreset.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.FLAT_LEVEL_GENERATOR_PRESET, (Codec<T>)FlatLevelGeneratorPreset.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TRIM_PATTERN, (Codec<T>)TrimPattern.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TRIM_MATERIAL, (Codec<T>)TrimMaterial.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TRIAL_SPAWNER_CONFIG, (Codec<T>)TrialSpawnerConfig.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.WOLF_VARIANT, (Codec<T>)WolfVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.WOLF_SOUND_VARIANT, (Codec<T>)WolfSoundVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PIG_VARIANT, (Codec<T>)PigVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.FROG_VARIANT, (Codec<T>)FrogVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CAT_VARIANT, (Codec<T>)CatVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.COW_VARIANT, (Codec<T>)CowVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CHICKEN_VARIANT, (Codec<T>)ChickenVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.ZOMBIE_NAUTILUS_VARIANT, (Codec<T>)ZombieNautilusVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PAINTING_VARIANT, (Codec<T>)PaintingVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DAMAGE_TYPE, (Codec<T>)DamageType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, (Codec<T>)MultiNoiseBiomeSourceParameterList.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.BANNER_PATTERN, (Codec<T>)BannerPattern.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.ENCHANTMENT, (Codec<T>)Enchantment.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.ENCHANTMENT_PROVIDER, (Codec<T>)EnchantmentProvider.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.JUKEBOX_SONG, (Codec<T>)JukeboxSong.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.INSTRUMENT, (Codec<T>)Instrument.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TEST_ENVIRONMENT, (Codec<T>)TestEnvironmentDefinition.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TEST_INSTANCE, (Codec<T>)GameTestInstance.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DIALOG, (Codec<T>)Dialog.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TIMELINE, (Codec<T>)Timeline.DIRECT_CODEC) });
        DIMENSION_REGISTRIES = List.of((RegistryData<?>)new RegistryData<Object>(Registries.LEVEL_STEM, LevelStem.CODEC));
        SYNCHRONIZED_REGISTRIES = List.of((RegistryData[])new RegistryData[] { new RegistryData((ResourceKey<? extends Registry<T>>)Registries.BIOME, (Codec<T>)Biome.NETWORK_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CHAT_TYPE, (Codec<T>)ChatType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TRIM_PATTERN, (Codec<T>)TrimPattern.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TRIM_MATERIAL, (Codec<T>)TrimMaterial.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.WOLF_VARIANT, (Codec<T>)WolfVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.WOLF_SOUND_VARIANT, (Codec<T>)WolfSoundVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PIG_VARIANT, (Codec<T>)PigVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.FROG_VARIANT, (Codec<T>)FrogVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CAT_VARIANT, (Codec<T>)CatVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.COW_VARIANT, (Codec<T>)CowVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.CHICKEN_VARIANT, (Codec<T>)ChickenVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.ZOMBIE_NAUTILUS_VARIANT, (Codec<T>)ZombieNautilusVariant.NETWORK_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.PAINTING_VARIANT, (Codec<T>)PaintingVariant.DIRECT_CODEC, true), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DIMENSION_TYPE, (Codec<T>)DimensionType.NETWORK_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DAMAGE_TYPE, (Codec<T>)DamageType.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.BANNER_PATTERN, (Codec<T>)BannerPattern.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.ENCHANTMENT, (Codec<T>)Enchantment.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.JUKEBOX_SONG, (Codec<T>)JukeboxSong.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.INSTRUMENT, (Codec<T>)Instrument.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TEST_ENVIRONMENT, (Codec<T>)TestEnvironmentDefinition.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TEST_INSTANCE, (Codec<T>)GameTestInstance.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.DIALOG, (Codec<T>)Dialog.DIRECT_CODEC), new RegistryData((ResourceKey<? extends Registry<T>>)Registries.TIMELINE, (Codec<T>)Timeline.NETWORK_CODEC) });
    }
    
    record Loader<T>(RegistryData<T> data, WritableRegistry<T> registry, Map<ResourceKey<?>, Exception> loadingErrors) {
        public void loadFromResources(final ResourceManager resourceManager, final RegistryOps.RegistryInfoLookup registryInfoLookup) {
            RegistryDataLoader.loadContentsFromManager(resourceManager, registryInfoLookup, this.registry, this.data.elementCodec, this.loadingErrors);
        }
        
        public void loadFromNetwork(final Map<ResourceKey<? extends Registry<?>>, NetworkedRegistryData> elements, final ResourceProvider resourceProvider, final RegistryOps.RegistryInfoLookup registryInfoLookup) {
            RegistryDataLoader.loadContentsFromNetwork(elements, resourceProvider, registryInfoLookup, this.registry, this.data.elementCodec, this.loadingErrors);
        }
    }
    
    record NetworkedRegistryData(List<RegistrySynchronization.PackedRegistryEntry> elements, TagNetworkSerialization.NetworkPayload tags) {}
    
    record RegistryData<T>(ResourceKey<? extends Registry<T>> key, Codec<T> elementCodec, boolean requiredNonEmpty) {
        RegistryData(final ResourceKey<? extends Registry<T>> key, final Codec<T> elementCodec) {
            this(key, elementCodec, false);
        }
        
        Loader<T> create(final Lifecycle registryLifecycle, final Map<ResourceKey<?>, Exception> loadingErrors) {
            final WritableRegistry<T> writableRegistry = new MappedRegistry<T>(this.key, registryLifecycle);
            PaperRegistryAccess.instance().registerRegistry(writableRegistry);
            return new Loader<T>(this, writableRegistry, loadingErrors);
        }
        
        public void runWithArguments(final BiConsumer<ResourceKey<? extends Registry<T>>, Codec<T>> runner) {
            runner.accept(this.key, this.elementCodec);
        }
    }
    
    @FunctionalInterface
    interface LoadingFunction
    {
        void apply(final Loader<?> p0, final RegistryOps.RegistryInfoLookup p1);
    }
}
