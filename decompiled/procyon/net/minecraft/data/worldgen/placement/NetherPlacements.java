// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import java.util.List;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.BiasedToBottomInt;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class NetherPlacements
{
    public static final ResourceKey<PlacedFeature> DELTA;
    public static final ResourceKey<PlacedFeature> SMALL_BASALT_COLUMNS;
    public static final ResourceKey<PlacedFeature> LARGE_BASALT_COLUMNS;
    public static final ResourceKey<PlacedFeature> BASALT_BLOBS;
    public static final ResourceKey<PlacedFeature> BLACKSTONE_BLOBS;
    public static final ResourceKey<PlacedFeature> GLOWSTONE_EXTRA;
    public static final ResourceKey<PlacedFeature> GLOWSTONE;
    public static final ResourceKey<PlacedFeature> CRIMSON_FOREST_VEGETATION;
    public static final ResourceKey<PlacedFeature> WARPED_FOREST_VEGETATION;
    public static final ResourceKey<PlacedFeature> NETHER_SPROUTS;
    public static final ResourceKey<PlacedFeature> TWISTING_VINES;
    public static final ResourceKey<PlacedFeature> WEEPING_VINES;
    public static final ResourceKey<PlacedFeature> PATCH_CRIMSON_ROOTS;
    public static final ResourceKey<PlacedFeature> BASALT_PILLAR;
    public static final ResourceKey<PlacedFeature> SPRING_DELTA;
    public static final ResourceKey<PlacedFeature> SPRING_CLOSED;
    public static final ResourceKey<PlacedFeature> SPRING_CLOSED_DOUBLE;
    public static final ResourceKey<PlacedFeature> SPRING_OPEN;
    public static final ResourceKey<PlacedFeature> PATCH_SOUL_FIRE;
    public static final ResourceKey<PlacedFeature> PATCH_FIRE;
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(NetherFeatures.DELTA);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(NetherFeatures.SMALL_BASALT_COLUMNS);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(NetherFeatures.LARGE_BASALT_COLUMNS);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(NetherFeatures.BASALT_BLOBS);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(NetherFeatures.BLACKSTONE_BLOBS);
        final Holder<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(NetherFeatures.GLOWSTONE_EXTRA);
        final Holder<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(NetherFeatures.CRIMSON_FOREST_VEGETATION);
        final Holder<ConfiguredFeature<?, ?>> orThrow8 = holderGetter.getOrThrow(NetherFeatures.WARPED_FOREST_VEGETION);
        final Holder<ConfiguredFeature<?, ?>> orThrow9 = holderGetter.getOrThrow(NetherFeatures.NETHER_SPROUTS);
        final Holder<ConfiguredFeature<?, ?>> orThrow10 = holderGetter.getOrThrow(NetherFeatures.TWISTING_VINES);
        final Holder<ConfiguredFeature<?, ?>> orThrow11 = holderGetter.getOrThrow(NetherFeatures.WEEPING_VINES);
        final Holder<ConfiguredFeature<?, ?>> orThrow12 = holderGetter.getOrThrow(NetherFeatures.PATCH_CRIMSON_ROOTS);
        final Holder<ConfiguredFeature<?, ?>> orThrow13 = holderGetter.getOrThrow(NetherFeatures.BASALT_PILLAR);
        final Holder<ConfiguredFeature<?, ?>> orThrow14 = holderGetter.getOrThrow(NetherFeatures.SPRING_LAVA_NETHER);
        final Holder<ConfiguredFeature<?, ?>> orThrow15 = holderGetter.getOrThrow(NetherFeatures.SPRING_NETHER_CLOSED);
        final Holder<ConfiguredFeature<?, ?>> orThrow16 = holderGetter.getOrThrow(NetherFeatures.SPRING_NETHER_OPEN);
        final Holder<ConfiguredFeature<?, ?>> orThrow17 = holderGetter.getOrThrow(NetherFeatures.PATCH_SOUL_FIRE);
        final Holder<ConfiguredFeature<?, ?>> orThrow18 = holderGetter.getOrThrow(NetherFeatures.PATCH_FIRE);
        PlacementUtils.register(context, NetherPlacements.DELTA, orThrow, CountOnEveryLayerPlacement.of(40), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.SMALL_BASALT_COLUMNS, orThrow2, CountOnEveryLayerPlacement.of(4), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.LARGE_BASALT_COLUMNS, orThrow3, CountOnEveryLayerPlacement.of(2), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.BASALT_BLOBS, orThrow4, CountPlacement.of(75), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.BLACKSTONE_BLOBS, orThrow5, CountPlacement.of(25), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.GLOWSTONE_EXTRA, orThrow6, CountPlacement.of(BiasedToBottomInt.of(0, 9)), InSquarePlacement.spread(), PlacementUtils.RANGE_4_4, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.GLOWSTONE, orThrow6, CountPlacement.of(10), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.CRIMSON_FOREST_VEGETATION, orThrow7, CountOnEveryLayerPlacement.of(6), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.WARPED_FOREST_VEGETATION, orThrow8, CountOnEveryLayerPlacement.of(5), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.NETHER_SPROUTS, orThrow9, CountOnEveryLayerPlacement.of(4), BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.TWISTING_VINES, orThrow10, CountPlacement.of(10), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.WEEPING_VINES, orThrow11, CountPlacement.of(10), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.PATCH_CRIMSON_ROOTS, orThrow12, PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.BASALT_PILLAR, orThrow13, CountPlacement.of(10), InSquarePlacement.spread(), PlacementUtils.FULL_RANGE, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.SPRING_DELTA, orThrow14, CountPlacement.of(16), InSquarePlacement.spread(), PlacementUtils.RANGE_4_4, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.SPRING_CLOSED, orThrow15, CountPlacement.of(16), InSquarePlacement.spread(), PlacementUtils.RANGE_10_10, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.SPRING_CLOSED_DOUBLE, orThrow15, CountPlacement.of(32), InSquarePlacement.spread(), PlacementUtils.RANGE_10_10, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.SPRING_OPEN, orThrow16, CountPlacement.of(8), InSquarePlacement.spread(), PlacementUtils.RANGE_4_4, BiomeFilter.biome());
        final List<PlacementModifier> list = List.of(CountPlacement.of(UniformInt.of(0, 5)), InSquarePlacement.spread(), PlacementUtils.RANGE_4_4, BiomeFilter.biome());
        PlacementUtils.register(context, NetherPlacements.PATCH_SOUL_FIRE, orThrow17, list);
        PlacementUtils.register(context, NetherPlacements.PATCH_FIRE, orThrow18, list);
    }
    
    static {
        DELTA = PlacementUtils.createKey("delta");
        SMALL_BASALT_COLUMNS = PlacementUtils.createKey("small_basalt_columns");
        LARGE_BASALT_COLUMNS = PlacementUtils.createKey("large_basalt_columns");
        BASALT_BLOBS = PlacementUtils.createKey("basalt_blobs");
        BLACKSTONE_BLOBS = PlacementUtils.createKey("blackstone_blobs");
        GLOWSTONE_EXTRA = PlacementUtils.createKey("glowstone_extra");
        GLOWSTONE = PlacementUtils.createKey("glowstone");
        CRIMSON_FOREST_VEGETATION = PlacementUtils.createKey("crimson_forest_vegetation");
        WARPED_FOREST_VEGETATION = PlacementUtils.createKey("warped_forest_vegetation");
        NETHER_SPROUTS = PlacementUtils.createKey("nether_sprouts");
        TWISTING_VINES = PlacementUtils.createKey("twisting_vines");
        WEEPING_VINES = PlacementUtils.createKey("weeping_vines");
        PATCH_CRIMSON_ROOTS = PlacementUtils.createKey("patch_crimson_roots");
        BASALT_PILLAR = PlacementUtils.createKey("basalt_pillar");
        SPRING_DELTA = PlacementUtils.createKey("spring_delta");
        SPRING_CLOSED = PlacementUtils.createKey("spring_closed");
        SPRING_CLOSED_DOUBLE = PlacementUtils.createKey("spring_closed_double");
        SPRING_OPEN = PlacementUtils.createKey("spring_open");
        PATCH_SOUL_FIRE = PlacementUtils.createKey("patch_soul_fire");
        PATCH_FIRE = PlacementUtils.createKey("patch_fire");
    }
}
