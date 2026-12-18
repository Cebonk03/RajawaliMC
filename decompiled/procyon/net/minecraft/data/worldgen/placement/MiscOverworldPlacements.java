// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.heightproviders.VeryBiasedToBottomHeight;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class MiscOverworldPlacements
{
    public static final ResourceKey<PlacedFeature> ICE_SPIKE;
    public static final ResourceKey<PlacedFeature> ICE_PATCH;
    public static final ResourceKey<PlacedFeature> FOREST_ROCK;
    public static final ResourceKey<PlacedFeature> ICEBERG_PACKED;
    public static final ResourceKey<PlacedFeature> ICEBERG_BLUE;
    public static final ResourceKey<PlacedFeature> BLUE_ICE;
    public static final ResourceKey<PlacedFeature> LAKE_LAVA_UNDERGROUND;
    public static final ResourceKey<PlacedFeature> LAKE_LAVA_SURFACE;
    public static final ResourceKey<PlacedFeature> DISK_CLAY;
    public static final ResourceKey<PlacedFeature> DISK_GRAVEL;
    public static final ResourceKey<PlacedFeature> DISK_SAND;
    public static final ResourceKey<PlacedFeature> DISK_GRASS;
    public static final ResourceKey<PlacedFeature> FREEZE_TOP_LAYER;
    public static final ResourceKey<PlacedFeature> VOID_START_PLATFORM;
    public static final ResourceKey<PlacedFeature> DESERT_WELL;
    public static final ResourceKey<PlacedFeature> SPRING_LAVA;
    public static final ResourceKey<PlacedFeature> SPRING_LAVA_FROZEN;
    public static final ResourceKey<PlacedFeature> SPRING_WATER;
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(MiscOverworldFeatures.ICE_SPIKE);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(MiscOverworldFeatures.ICE_PATCH);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(MiscOverworldFeatures.FOREST_ROCK);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(MiscOverworldFeatures.ICEBERG_PACKED);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(MiscOverworldFeatures.ICEBERG_BLUE);
        final Holder<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(MiscOverworldFeatures.BLUE_ICE);
        final Holder<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(MiscOverworldFeatures.LAKE_LAVA);
        final Holder<ConfiguredFeature<?, ?>> orThrow8 = holderGetter.getOrThrow(MiscOverworldFeatures.DISK_CLAY);
        final Holder<ConfiguredFeature<?, ?>> orThrow9 = holderGetter.getOrThrow(MiscOverworldFeatures.DISK_GRAVEL);
        final Holder<ConfiguredFeature<?, ?>> orThrow10 = holderGetter.getOrThrow(MiscOverworldFeatures.DISK_SAND);
        final Holder<ConfiguredFeature<?, ?>> orThrow11 = holderGetter.getOrThrow(MiscOverworldFeatures.DISK_GRASS);
        final Holder<ConfiguredFeature<?, ?>> orThrow12 = holderGetter.getOrThrow(MiscOverworldFeatures.FREEZE_TOP_LAYER);
        final Holder<ConfiguredFeature<?, ?>> orThrow13 = holderGetter.getOrThrow(MiscOverworldFeatures.VOID_START_PLATFORM);
        final Holder<ConfiguredFeature<?, ?>> orThrow14 = holderGetter.getOrThrow(MiscOverworldFeatures.DESERT_WELL);
        final Holder<ConfiguredFeature<?, ?>> orThrow15 = holderGetter.getOrThrow(MiscOverworldFeatures.SPRING_LAVA_OVERWORLD);
        final Holder<ConfiguredFeature<?, ?>> orThrow16 = holderGetter.getOrThrow(MiscOverworldFeatures.SPRING_LAVA_FROZEN);
        final Holder<ConfiguredFeature<?, ?>> orThrow17 = holderGetter.getOrThrow(MiscOverworldFeatures.SPRING_WATER);
        PlacementUtils.register(context, MiscOverworldPlacements.ICE_SPIKE, orThrow, CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.ICE_PATCH, orThrow2, CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.SNOW_BLOCK)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.FOREST_ROCK, orThrow3, CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.ICEBERG_BLUE, orThrow5, RarityFilter.onAverageOnceEvery(200), InSquarePlacement.spread(), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.ICEBERG_PACKED, orThrow4, RarityFilter.onAverageOnceEvery(16), InSquarePlacement.spread(), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.BLUE_ICE, orThrow6, CountPlacement.of(UniformInt.of(0, 19)), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.absolute(30), VerticalAnchor.absolute(61)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND, orThrow7, RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(), HeightRangePlacement.of(UniformHeight.of(VerticalAnchor.absolute(0), VerticalAnchor.top())), EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.allOf(BlockPredicate.not(BlockPredicate.ONLY_IN_AIR_PREDICATE), BlockPredicate.insideWorld(new BlockPos(0, -5, 0))), 32), SurfaceRelativeThresholdFilter.of(Heightmap.Types.OCEAN_FLOOR_WG, Integer.MIN_VALUE, -5), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.LAKE_LAVA_SURFACE, orThrow7, RarityFilter.onAverageOnceEvery(200), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.DISK_CLAY, orThrow8, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BlockPredicateFilter.forPredicate(BlockPredicate.matchesFluids(Fluids.WATER)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.DISK_GRAVEL, orThrow9, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BlockPredicateFilter.forPredicate(BlockPredicate.matchesFluids(Fluids.WATER)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.DISK_SAND, orThrow10, CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BlockPredicateFilter.forPredicate(BlockPredicate.matchesFluids(Fluids.WATER)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.DISK_GRASS, orThrow11, CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, RandomOffsetPlacement.vertical(ConstantInt.of(-1)), BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.MUD)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.FREEZE_TOP_LAYER, orThrow12, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.VOID_START_PLATFORM, orThrow13, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.DESERT_WELL, orThrow14, RarityFilter.onAverageOnceEvery(1000), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.SPRING_LAVA, orThrow15, CountPlacement.of(20), InSquarePlacement.spread(), HeightRangePlacement.of(VeryBiasedToBottomHeight.of(VerticalAnchor.bottom(), VerticalAnchor.belowTop(8), 8)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.SPRING_LAVA_FROZEN, orThrow16, CountPlacement.of(20), InSquarePlacement.spread(), HeightRangePlacement.of(VeryBiasedToBottomHeight.of(VerticalAnchor.bottom(), VerticalAnchor.belowTop(8), 8)), BiomeFilter.biome());
        PlacementUtils.register(context, MiscOverworldPlacements.SPRING_WATER, orThrow17, CountPlacement.of(25), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(192)), BiomeFilter.biome());
    }
    
    static {
        ICE_SPIKE = PlacementUtils.createKey("ice_spike");
        ICE_PATCH = PlacementUtils.createKey("ice_patch");
        FOREST_ROCK = PlacementUtils.createKey("forest_rock");
        ICEBERG_PACKED = PlacementUtils.createKey("iceberg_packed");
        ICEBERG_BLUE = PlacementUtils.createKey("iceberg_blue");
        BLUE_ICE = PlacementUtils.createKey("blue_ice");
        LAKE_LAVA_UNDERGROUND = PlacementUtils.createKey("lake_lava_underground");
        LAKE_LAVA_SURFACE = PlacementUtils.createKey("lake_lava_surface");
        DISK_CLAY = PlacementUtils.createKey("disk_clay");
        DISK_GRAVEL = PlacementUtils.createKey("disk_gravel");
        DISK_SAND = PlacementUtils.createKey("disk_sand");
        DISK_GRASS = PlacementUtils.createKey("disk_grass");
        FREEZE_TOP_LAYER = PlacementUtils.createKey("freeze_top_layer");
        VOID_START_PLATFORM = PlacementUtils.createKey("void_start_platform");
        DESERT_WELL = PlacementUtils.createKey("desert_well");
        SPRING_LAVA = PlacementUtils.createKey("spring_lava");
        SPRING_LAVA_FROZEN = PlacementUtils.createKey("spring_lava_frozen");
        SPRING_WATER = PlacementUtils.createKey("spring_water");
    }
}
