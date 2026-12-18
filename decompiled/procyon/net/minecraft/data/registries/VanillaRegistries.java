// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.registries;

import net.minecraft.world.timeline.Timelines;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.world.entity.animal.feline.CatVariants;
import net.minecraft.world.entity.animal.frog.FrogVariants;
import net.minecraft.gametest.framework.GameTestInstances;
import net.minecraft.gametest.framework.GameTestEnvironments;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariants;
import net.minecraft.world.entity.animal.chicken.ChickenVariants;
import net.minecraft.world.entity.animal.cow.CowVariants;
import net.minecraft.world.entity.animal.pig.PigVariants;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.JukeboxSongs;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.animal.wolf.WolfVariants;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfigs;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.network.chat.ChatType;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPresets;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.data.worldgen.biome.BiomeData;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.data.worldgen.StructureSets;
import net.minecraft.data.worldgen.Structures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.DimensionTypes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.util.Util;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;

public class VanillaRegistries
{
    private static final RegistrySetBuilder BUILDER;
    
    private static void validateThatAllBiomeFeaturesHaveBiomeFilter(final HolderLookup.Provider provider) {
        validateThatAllBiomeFeaturesHaveBiomeFilter((HolderGetter<PlacedFeature>)provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.PLACED_FEATURE), (HolderLookup<Biome>)provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME));
    }
    
    public static void validateThatAllBiomeFeaturesHaveBiomeFilter(final HolderGetter<PlacedFeature> features, final HolderLookup<Biome> biomes) {
        biomes.listElements().forEach(reference -> {
            final Identifier identifier = reference.key().identifier();
            final List<HolderSet<PlacedFeature>> list = reference.value().getGenerationSettings().features();
            list.stream().flatMap((Function<? super Object, ? extends Stream<?>>)HolderSet::stream).forEach(holder -> holder.unwrap().ifLeft(resourceKey -> {
                final Holder.Reference<PlacedFeature> orThrow = features.getOrThrow(resourceKey);
                if (!validatePlacedFeature(orThrow.value())) {
                    Util.logAndPauseIfInIde("Placed feature " + String.valueOf(resourceKey.identifier()) + " in biome " + String.valueOf(identifier) + " is missing BiomeFilter.biome()");
                }
            }).ifRight(placedFeature -> {
                if (!validatePlacedFeature(placedFeature)) {
                    Util.logAndPauseIfInIde("Placed inline feature in biome " + String.valueOf(reference) + " is missing BiomeFilter.biome()");
                }
            }));
        });
    }
    
    private static boolean validatePlacedFeature(final PlacedFeature feature) {
        return feature.placement().contains(BiomeFilter.biome());
    }
    
    public static HolderLookup.Provider createLookup() {
        final RegistryAccess.Frozen frozen = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        final HolderLookup.Provider provider = VanillaRegistries.BUILDER.build(frozen);
        validateThatAllBiomeFeaturesHaveBiomeFilter(provider);
        return provider;
    }
    
    static {
        BUILDER = new RegistrySetBuilder().add((ResourceKey<? extends Registry<Object>>)Registries.DIMENSION_TYPE, DimensionTypes::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_CARVER, Carvers::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_FEATURE, FeatureUtils::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.PLACED_FEATURE, PlacementUtils::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE, Structures::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE_SET, StructureSets::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.PROCESSOR_LIST, ProcessorLists::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TEMPLATE_POOL, Pools::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.BIOME, BiomeData::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, MultiNoiseBiomeSourceParameterLists::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.NOISE, NoiseData::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.DENSITY_FUNCTION, NoiseRouterData::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.NOISE_SETTINGS, NoiseGeneratorSettings::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.WORLD_PRESET, WorldPresets::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.FLAT_LEVEL_GENERATOR_PRESET, FlatLevelGeneratorPresets::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.CHAT_TYPE, ChatType::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TRIM_PATTERN, TrimPatterns::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TRIM_MATERIAL, TrimMaterials::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TRIAL_SPAWNER_CONFIG, TrialSpawnerConfigs::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.WOLF_VARIANT, WolfVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.WOLF_SOUND_VARIANT, WolfSoundVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.PAINTING_VARIANT, PaintingVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE, DamageTypes::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.BANNER_PATTERN, BannerPatterns::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT, Enchantments::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT_PROVIDER, VanillaEnchantmentProviders::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.JUKEBOX_SONG, JukeboxSongs::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.INSTRUMENT, Instruments::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.PIG_VARIANT, PigVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.COW_VARIANT, CowVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.CHICKEN_VARIANT, ChickenVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.ZOMBIE_NAUTILUS_VARIANT, ZombieNautilusVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TEST_ENVIRONMENT, GameTestEnvironments::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TEST_INSTANCE, GameTestInstances::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.FROG_VARIANT, FrogVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.CAT_VARIANT, CatVariants::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.DIALOG, Dialogs::bootstrap).add((ResourceKey<? extends Registry<Object>>)Registries.TIMELINE, Timelines::bootstrap);
    }
}
