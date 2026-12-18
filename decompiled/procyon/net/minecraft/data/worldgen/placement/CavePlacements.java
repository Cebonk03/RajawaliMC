// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.util.valueproviders.ClampedNormalInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class CavePlacements
{
    public static final ResourceKey<PlacedFeature> MONSTER_ROOM;
    public static final ResourceKey<PlacedFeature> MONSTER_ROOM_DEEP;
    public static final ResourceKey<PlacedFeature> FOSSIL_UPPER;
    public static final ResourceKey<PlacedFeature> FOSSIL_LOWER;
    public static final ResourceKey<PlacedFeature> DRIPSTONE_CLUSTER;
    public static final ResourceKey<PlacedFeature> LARGE_DRIPSTONE;
    public static final ResourceKey<PlacedFeature> POINTED_DRIPSTONE;
    public static final ResourceKey<PlacedFeature> UNDERWATER_MAGMA;
    public static final ResourceKey<PlacedFeature> GLOW_LICHEN;
    public static final ResourceKey<PlacedFeature> ROOTED_AZALEA_TREE;
    public static final ResourceKey<PlacedFeature> CAVE_VINES;
    public static final ResourceKey<PlacedFeature> LUSH_CAVES_VEGETATION;
    public static final ResourceKey<PlacedFeature> LUSH_CAVES_CLAY;
    public static final ResourceKey<PlacedFeature> LUSH_CAVES_CEILING_VEGETATION;
    public static final ResourceKey<PlacedFeature> SPORE_BLOSSOM;
    public static final ResourceKey<PlacedFeature> CLASSIC_VINES;
    public static final ResourceKey<PlacedFeature> AMETHYST_GEODE;
    public static final ResourceKey<PlacedFeature> SCULK_PATCH_DEEP_DARK;
    public static final ResourceKey<PlacedFeature> SCULK_PATCH_ANCIENT_CITY;
    public static final ResourceKey<PlacedFeature> SCULK_VEIN;
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(CaveFeatures.MONSTER_ROOM);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(CaveFeatures.FOSSIL_COAL);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(CaveFeatures.FOSSIL_DIAMONDS);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(CaveFeatures.DRIPSTONE_CLUSTER);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(CaveFeatures.LARGE_DRIPSTONE);
        final Holder<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(CaveFeatures.POINTED_DRIPSTONE);
        final Holder<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(CaveFeatures.UNDERWATER_MAGMA);
        final Holder<ConfiguredFeature<?, ?>> orThrow8 = holderGetter.getOrThrow(CaveFeatures.GLOW_LICHEN);
        final Holder<ConfiguredFeature<?, ?>> orThrow9 = holderGetter.getOrThrow(CaveFeatures.ROOTED_AZALEA_TREE);
        final Holder<ConfiguredFeature<?, ?>> orThrow10 = holderGetter.getOrThrow(CaveFeatures.CAVE_VINE);
        final Holder<ConfiguredFeature<?, ?>> orThrow11 = holderGetter.getOrThrow(CaveFeatures.MOSS_PATCH);
        final Holder<ConfiguredFeature<?, ?>> orThrow12 = holderGetter.getOrThrow(CaveFeatures.LUSH_CAVES_CLAY);
        final Holder<ConfiguredFeature<?, ?>> orThrow13 = holderGetter.getOrThrow(CaveFeatures.MOSS_PATCH_CEILING);
        final Holder<ConfiguredFeature<?, ?>> orThrow14 = holderGetter.getOrThrow(CaveFeatures.SPORE_BLOSSOM);
        final Holder<ConfiguredFeature<?, ?>> orThrow15 = holderGetter.getOrThrow(VegetationFeatures.VINES);
        final Holder<ConfiguredFeature<?, ?>> orThrow16 = holderGetter.getOrThrow(CaveFeatures.AMETHYST_GEODE);
        final Holder<ConfiguredFeature<?, ?>> orThrow17 = holderGetter.getOrThrow(CaveFeatures.SCULK_PATCH_DEEP_DARK);
        final Holder<ConfiguredFeature<?, ?>> orThrow18 = holderGetter.getOrThrow(CaveFeatures.SCULK_PATCH_ANCIENT_CITY);
        final Holder<ConfiguredFeature<?, ?>> orThrow19 = holderGetter.getOrThrow(CaveFeatures.SCULK_VEIN);
        PlacementUtils.register(context, CavePlacements.MONSTER_ROOM, orThrow, CountPlacement.of(10), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.top()), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.MONSTER_ROOM_DEEP, orThrow, CountPlacement.of(4), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(6), VerticalAnchor.absolute(-1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.FOSSIL_UPPER, orThrow2, RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.top()), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.FOSSIL_LOWER, orThrow3, RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(-8)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.DRIPSTONE_CLUSTER, orThrow4, CountPlacement.of(UniformInt.of(48, 96)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.LARGE_DRIPSTONE, orThrow5, CountPlacement.of(UniformInt.of(10, 48)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.POINTED_DRIPSTONE, orThrow6, CountPlacement.of(UniformInt.of(192, 256)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, CountPlacement.of(UniformInt.of(1, 5)), RandomOffsetPlacement.of(ClampedNormalInt.of(0.0f, 3.0f, -10, 10), ClampedNormalInt.of(0.0f, 0.6f, -2, 2)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.UNDERWATER_MAGMA, orThrow7, CountPlacement.of(UniformInt.of(44, 52)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, Integer.MIN_VALUE, -2), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.GLOW_LICHEN, orThrow8, CountPlacement.of(UniformInt.of(104, 157)), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, InSquarePlacement.spread(), SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, Integer.MIN_VALUE, -13), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.ROOTED_AZALEA_TREE, orThrow9, CountPlacement.of(UniformInt.of(1, 2)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.CAVE_VINES, orThrow10, CountPlacement.of(188), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.hasSturdyFace(Direction.DOWN), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.LUSH_CAVES_VEGETATION, orThrow11, CountPlacement.of(125), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.LUSH_CAVES_CLAY, orThrow12, CountPlacement.of(62), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.LUSH_CAVES_CEILING_VEGETATION, orThrow13, CountPlacement.of(125), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.SPORE_BLOSSOM, orThrow14, CountPlacement.of(25), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12), RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.CLASSIC_VINES, orThrow15, CountPlacement.of(256), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.AMETHYST_GEODE, orThrow16, RarityFilter.onAverageOnceEvery(24), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(6), VerticalAnchor.absolute(30)), BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.SCULK_PATCH_DEEP_DARK, orThrow17, CountPlacement.of(ConstantInt.of(256)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
        PlacementUtils.register(context, CavePlacements.SCULK_PATCH_ANCIENT_CITY, orThrow18, new PlacementModifier[0]);
        PlacementUtils.register(context, CavePlacements.SCULK_VEIN, orThrow19, CountPlacement.of(UniformInt.of(204, 250)), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT, BiomeFilter.biome());
    }
    
    static {
        MONSTER_ROOM = PlacementUtils.createKey("monster_room");
        MONSTER_ROOM_DEEP = PlacementUtils.createKey("monster_room_deep");
        FOSSIL_UPPER = PlacementUtils.createKey("fossil_upper");
        FOSSIL_LOWER = PlacementUtils.createKey("fossil_lower");
        DRIPSTONE_CLUSTER = PlacementUtils.createKey("dripstone_cluster");
        LARGE_DRIPSTONE = PlacementUtils.createKey("large_dripstone");
        POINTED_DRIPSTONE = PlacementUtils.createKey("pointed_dripstone");
        UNDERWATER_MAGMA = PlacementUtils.createKey("underwater_magma");
        GLOW_LICHEN = PlacementUtils.createKey("glow_lichen");
        ROOTED_AZALEA_TREE = PlacementUtils.createKey("rooted_azalea_tree");
        CAVE_VINES = PlacementUtils.createKey("cave_vines");
        LUSH_CAVES_VEGETATION = PlacementUtils.createKey("lush_caves_vegetation");
        LUSH_CAVES_CLAY = PlacementUtils.createKey("lush_caves_clay");
        LUSH_CAVES_CEILING_VEGETATION = PlacementUtils.createKey("lush_caves_ceiling_vegetation");
        SPORE_BLOSSOM = PlacementUtils.createKey("spore_blossom");
        CLASSIC_VINES = PlacementUtils.createKey("classic_vines_cave_feature");
        AMETHYST_GEODE = PlacementUtils.createKey("amethyst_geode");
        SCULK_PATCH_DEEP_DARK = PlacementUtils.createKey("sculk_patch_deep_dark");
        SCULK_PATCH_ANCIENT_CITY = PlacementUtils.createKey("sculk_patch_ancient_city");
        SCULK_VEIN = PlacementUtils.createKey("sculk_vein");
    }
}
