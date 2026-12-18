// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import java.util.List;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class AquaticPlacements
{
    public static final ResourceKey<PlacedFeature> SEAGRASS_WARM;
    public static final ResourceKey<PlacedFeature> SEAGRASS_NORMAL;
    public static final ResourceKey<PlacedFeature> SEAGRASS_COLD;
    public static final ResourceKey<PlacedFeature> SEAGRASS_RIVER;
    public static final ResourceKey<PlacedFeature> SEAGRASS_SWAMP;
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_WARM;
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP;
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_COLD;
    public static final ResourceKey<PlacedFeature> SEA_PICKLE;
    public static final ResourceKey<PlacedFeature> KELP_COLD;
    public static final ResourceKey<PlacedFeature> KELP_WARM;
    public static final ResourceKey<PlacedFeature> WARM_OCEAN_VEGETATION;
    
    private static List<PlacementModifier> seagrassPlacement(final int count) {
        return List.of(InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, CountPlacement.of(count), BiomeFilter.biome());
    }
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(AquaticFeatures.SEAGRASS_SHORT);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(AquaticFeatures.SEAGRASS_SLIGHTLY_LESS_SHORT);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(AquaticFeatures.SEAGRASS_MID);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(AquaticFeatures.SEAGRASS_TALL);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(AquaticFeatures.SEA_PICKLE);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(AquaticFeatures.KELP);
        final Holder.Reference<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(AquaticFeatures.WARM_OCEAN_VEGETATION);
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_WARM, orThrow, seagrassPlacement(80));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_NORMAL, orThrow, seagrassPlacement(48));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_COLD, orThrow, seagrassPlacement(32));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_RIVER, orThrow2, seagrassPlacement(48));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_SWAMP, orThrow3, seagrassPlacement(64));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_DEEP_WARM, orThrow4, seagrassPlacement(80));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_DEEP, orThrow4, seagrassPlacement(48));
        PlacementUtils.register(context, AquaticPlacements.SEAGRASS_DEEP_COLD, orThrow4, seagrassPlacement(40));
        PlacementUtils.register(context, AquaticPlacements.SEA_PICKLE, orThrow5, RarityFilter.onAverageOnceEvery(16), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
        PlacementUtils.register(context, AquaticPlacements.KELP_COLD, orThrow6, NoiseBasedCountPlacement.of(120, 80.0, 0.0), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
        PlacementUtils.register(context, AquaticPlacements.KELP_WARM, orThrow6, NoiseBasedCountPlacement.of(80, 80.0, 0.0), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
        PlacementUtils.register(context, AquaticPlacements.WARM_OCEAN_VEGETATION, orThrow7, NoiseBasedCountPlacement.of(20, 400.0, 0.0), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
    }
    
    static {
        SEAGRASS_WARM = PlacementUtils.createKey("seagrass_warm");
        SEAGRASS_NORMAL = PlacementUtils.createKey("seagrass_normal");
        SEAGRASS_COLD = PlacementUtils.createKey("seagrass_cold");
        SEAGRASS_RIVER = PlacementUtils.createKey("seagrass_river");
        SEAGRASS_SWAMP = PlacementUtils.createKey("seagrass_swamp");
        SEAGRASS_DEEP_WARM = PlacementUtils.createKey("seagrass_deep_warm");
        SEAGRASS_DEEP = PlacementUtils.createKey("seagrass_deep");
        SEAGRASS_DEEP_COLD = PlacementUtils.createKey("seagrass_deep_cold");
        SEA_PICKLE = PlacementUtils.createKey("sea_pickle");
        KELP_COLD = PlacementUtils.createKey("kelp_cold");
        KELP_WARM = PlacementUtils.createKey("kelp_warm");
        WARM_OCEAN_VEGETATION = PlacementUtils.createKey("warm_ocean_vegetation");
    }
}
