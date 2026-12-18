// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.FixedPlacement;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class EndPlacements
{
    public static final ResourceKey<PlacedFeature> END_PLATFORM;
    public static final ResourceKey<PlacedFeature> END_SPIKE;
    public static final ResourceKey<PlacedFeature> END_GATEWAY_RETURN;
    public static final ResourceKey<PlacedFeature> CHORUS_PLANT;
    public static final ResourceKey<PlacedFeature> END_ISLAND_DECORATED;
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(EndFeatures.END_PLATFORM);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(EndFeatures.END_SPIKE);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(EndFeatures.END_GATEWAY_RETURN);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(EndFeatures.CHORUS_PLANT);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(EndFeatures.END_ISLAND);
        PlacementUtils.register(context, EndPlacements.END_PLATFORM, orThrow, FixedPlacement.of(ServerLevel.END_SPAWN_POINT.below()), BiomeFilter.biome());
        PlacementUtils.register(context, EndPlacements.END_SPIKE, orThrow2, BiomeFilter.biome());
        PlacementUtils.register(context, EndPlacements.END_GATEWAY_RETURN, orThrow3, RarityFilter.onAverageOnceEvery(700), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, RandomOffsetPlacement.vertical(UniformInt.of(3, 9)), BiomeFilter.biome());
        PlacementUtils.register(context, EndPlacements.CHORUS_PLANT, orThrow4, CountPlacement.of(UniformInt.of(0, 4)), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
        PlacementUtils.register(context, EndPlacements.END_ISLAND_DECORATED, orThrow5, RarityFilter.onAverageOnceEvery(14), PlacementUtils.countExtra(1, 0.25f, 1), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.absolute(55), VerticalAnchor.absolute(70)), BiomeFilter.biome());
    }
    
    static {
        END_PLATFORM = PlacementUtils.createKey("end_platform");
        END_SPIKE = PlacementUtils.createKey("end_spike");
        END_GATEWAY_RETURN = PlacementUtils.createKey("end_gateway_return");
        CHORUS_PLANT = PlacementUtils.createKey("chorus_plant");
        END_ISLAND_DECORATED = PlacementUtils.createKey("end_island_decorated");
    }
}
