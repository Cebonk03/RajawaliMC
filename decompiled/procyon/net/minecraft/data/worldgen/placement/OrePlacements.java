// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import java.util.List;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;

public class OrePlacements
{
    public static final ResourceKey<PlacedFeature> ORE_MAGMA;
    public static final ResourceKey<PlacedFeature> ORE_SOUL_SAND;
    public static final ResourceKey<PlacedFeature> ORE_GOLD_DELTAS;
    public static final ResourceKey<PlacedFeature> ORE_QUARTZ_DELTAS;
    public static final ResourceKey<PlacedFeature> ORE_GOLD_NETHER;
    public static final ResourceKey<PlacedFeature> ORE_QUARTZ_NETHER;
    public static final ResourceKey<PlacedFeature> ORE_GRAVEL_NETHER;
    public static final ResourceKey<PlacedFeature> ORE_BLACKSTONE;
    public static final ResourceKey<PlacedFeature> ORE_DIRT;
    public static final ResourceKey<PlacedFeature> ORE_GRAVEL;
    public static final ResourceKey<PlacedFeature> ORE_GRANITE_UPPER;
    public static final ResourceKey<PlacedFeature> ORE_GRANITE_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_DIORITE_UPPER;
    public static final ResourceKey<PlacedFeature> ORE_DIORITE_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_ANDESITE_UPPER;
    public static final ResourceKey<PlacedFeature> ORE_ANDESITE_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_TUFF;
    public static final ResourceKey<PlacedFeature> ORE_COAL_UPPER;
    public static final ResourceKey<PlacedFeature> ORE_COAL_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_IRON_UPPER;
    public static final ResourceKey<PlacedFeature> ORE_IRON_MIDDLE;
    public static final ResourceKey<PlacedFeature> ORE_IRON_SMALL;
    public static final ResourceKey<PlacedFeature> ORE_GOLD_EXTRA;
    public static final ResourceKey<PlacedFeature> ORE_GOLD;
    public static final ResourceKey<PlacedFeature> ORE_GOLD_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_REDSTONE;
    public static final ResourceKey<PlacedFeature> ORE_REDSTONE_LOWER;
    public static final ResourceKey<PlacedFeature> ORE_DIAMOND;
    public static final ResourceKey<PlacedFeature> ORE_DIAMOND_MEDIUM;
    public static final ResourceKey<PlacedFeature> ORE_DIAMOND_LARGE;
    public static final ResourceKey<PlacedFeature> ORE_DIAMOND_BURIED;
    public static final ResourceKey<PlacedFeature> ORE_LAPIS;
    public static final ResourceKey<PlacedFeature> ORE_LAPIS_BURIED;
    public static final ResourceKey<PlacedFeature> ORE_INFESTED;
    public static final ResourceKey<PlacedFeature> ORE_EMERALD;
    public static final ResourceKey<PlacedFeature> ORE_ANCIENT_DEBRIS_LARGE;
    public static final ResourceKey<PlacedFeature> ORE_ANCIENT_DEBRIS_SMALL;
    public static final ResourceKey<PlacedFeature> ORE_COPPER;
    public static final ResourceKey<PlacedFeature> ORE_COPPER_LARGE;
    public static final ResourceKey<PlacedFeature> ORE_CLAY;
    
    private static List<PlacementModifier> orePlacement(final PlacementModifier countPlacement, final PlacementModifier heightRange) {
        return List.of(countPlacement, InSquarePlacement.spread(), heightRange, BiomeFilter.biome());
    }
    
    private static List<PlacementModifier> commonOrePlacement(final int count, final PlacementModifier heightRange) {
        return orePlacement(CountPlacement.of(count), heightRange);
    }
    
    private static List<PlacementModifier> rareOrePlacement(final int chance, final PlacementModifier heightRange) {
        return orePlacement(RarityFilter.onAverageOnceEvery(chance), heightRange);
    }
    
    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(OreFeatures.ORE_MAGMA);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(OreFeatures.ORE_SOUL_SAND);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(OreFeatures.ORE_NETHER_GOLD);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(OreFeatures.ORE_QUARTZ);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(OreFeatures.ORE_GRAVEL_NETHER);
        final Holder<ConfiguredFeature<?, ?>> orThrow6 = holderGetter.getOrThrow(OreFeatures.ORE_BLACKSTONE);
        final Holder<ConfiguredFeature<?, ?>> orThrow7 = holderGetter.getOrThrow(OreFeatures.ORE_DIRT);
        final Holder<ConfiguredFeature<?, ?>> orThrow8 = holderGetter.getOrThrow(OreFeatures.ORE_GRAVEL);
        final Holder<ConfiguredFeature<?, ?>> orThrow9 = holderGetter.getOrThrow(OreFeatures.ORE_GRANITE);
        final Holder<ConfiguredFeature<?, ?>> orThrow10 = holderGetter.getOrThrow(OreFeatures.ORE_DIORITE);
        final Holder<ConfiguredFeature<?, ?>> orThrow11 = holderGetter.getOrThrow(OreFeatures.ORE_ANDESITE);
        final Holder<ConfiguredFeature<?, ?>> orThrow12 = holderGetter.getOrThrow(OreFeatures.ORE_TUFF);
        final Holder<ConfiguredFeature<?, ?>> orThrow13 = holderGetter.getOrThrow(OreFeatures.ORE_COAL);
        final Holder<ConfiguredFeature<?, ?>> orThrow14 = holderGetter.getOrThrow(OreFeatures.ORE_COAL_BURIED);
        final Holder<ConfiguredFeature<?, ?>> orThrow15 = holderGetter.getOrThrow(OreFeatures.ORE_IRON);
        final Holder<ConfiguredFeature<?, ?>> orThrow16 = holderGetter.getOrThrow(OreFeatures.ORE_IRON_SMALL);
        final Holder<ConfiguredFeature<?, ?>> orThrow17 = holderGetter.getOrThrow(OreFeatures.ORE_GOLD);
        final Holder<ConfiguredFeature<?, ?>> orThrow18 = holderGetter.getOrThrow(OreFeatures.ORE_GOLD_BURIED);
        final Holder<ConfiguredFeature<?, ?>> orThrow19 = holderGetter.getOrThrow(OreFeatures.ORE_REDSTONE);
        final Holder<ConfiguredFeature<?, ?>> orThrow20 = holderGetter.getOrThrow(OreFeatures.ORE_DIAMOND_SMALL);
        final Holder<ConfiguredFeature<?, ?>> orThrow21 = holderGetter.getOrThrow(OreFeatures.ORE_DIAMOND_MEDIUM);
        final Holder<ConfiguredFeature<?, ?>> orThrow22 = holderGetter.getOrThrow(OreFeatures.ORE_DIAMOND_LARGE);
        final Holder<ConfiguredFeature<?, ?>> orThrow23 = holderGetter.getOrThrow(OreFeatures.ORE_DIAMOND_BURIED);
        final Holder<ConfiguredFeature<?, ?>> orThrow24 = holderGetter.getOrThrow(OreFeatures.ORE_LAPIS);
        final Holder<ConfiguredFeature<?, ?>> orThrow25 = holderGetter.getOrThrow(OreFeatures.ORE_LAPIS_BURIED);
        final Holder<ConfiguredFeature<?, ?>> orThrow26 = holderGetter.getOrThrow(OreFeatures.ORE_INFESTED);
        final Holder<ConfiguredFeature<?, ?>> orThrow27 = holderGetter.getOrThrow(OreFeatures.ORE_EMERALD);
        final Holder<ConfiguredFeature<?, ?>> orThrow28 = holderGetter.getOrThrow(OreFeatures.ORE_ANCIENT_DEBRIS_LARGE);
        final Holder<ConfiguredFeature<?, ?>> orThrow29 = holderGetter.getOrThrow(OreFeatures.ORE_ANCIENT_DEBRIS_SMALL);
        final Holder<ConfiguredFeature<?, ?>> orThrow30 = holderGetter.getOrThrow(OreFeatures.ORE_COPPPER_SMALL);
        final Holder<ConfiguredFeature<?, ?>> orThrow31 = holderGetter.getOrThrow(OreFeatures.ORE_COPPER_LARGE);
        final Holder<ConfiguredFeature<?, ?>> orThrow32 = holderGetter.getOrThrow(OreFeatures.ORE_CLAY);
        PlacementUtils.register(context, OrePlacements.ORE_MAGMA, orThrow, commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.absolute(27), VerticalAnchor.absolute(36))));
        PlacementUtils.register(context, OrePlacements.ORE_SOUL_SAND, orThrow2, commonOrePlacement(12, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(31))));
        PlacementUtils.register(context, OrePlacements.ORE_GOLD_DELTAS, orThrow3, commonOrePlacement(20, PlacementUtils.RANGE_10_10));
        PlacementUtils.register(context, OrePlacements.ORE_QUARTZ_DELTAS, orThrow4, commonOrePlacement(32, PlacementUtils.RANGE_10_10));
        PlacementUtils.register(context, OrePlacements.ORE_GOLD_NETHER, orThrow3, commonOrePlacement(10, PlacementUtils.RANGE_10_10));
        PlacementUtils.register(context, OrePlacements.ORE_QUARTZ_NETHER, orThrow4, commonOrePlacement(16, PlacementUtils.RANGE_10_10));
        PlacementUtils.register(context, OrePlacements.ORE_GRAVEL_NETHER, orThrow5, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(5), VerticalAnchor.absolute(41))));
        PlacementUtils.register(context, OrePlacements.ORE_BLACKSTONE, orThrow6, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(5), VerticalAnchor.absolute(31))));
        PlacementUtils.register(context, OrePlacements.ORE_DIRT, orThrow7, commonOrePlacement(7, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(160))));
        PlacementUtils.register(context, OrePlacements.ORE_GRAVEL, orThrow8, commonOrePlacement(14, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.top())));
        PlacementUtils.register(context, OrePlacements.ORE_GRANITE_UPPER, orThrow9, rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128))));
        PlacementUtils.register(context, OrePlacements.ORE_GRANITE_LOWER, orThrow9, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60))));
        PlacementUtils.register(context, OrePlacements.ORE_DIORITE_UPPER, orThrow10, rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128))));
        PlacementUtils.register(context, OrePlacements.ORE_DIORITE_LOWER, orThrow10, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60))));
        PlacementUtils.register(context, OrePlacements.ORE_ANDESITE_UPPER, orThrow11, rareOrePlacement(6, HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128))));
        PlacementUtils.register(context, OrePlacements.ORE_ANDESITE_LOWER, orThrow11, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60))));
        PlacementUtils.register(context, OrePlacements.ORE_TUFF, orThrow12, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0))));
        PlacementUtils.register(context, OrePlacements.ORE_COAL_UPPER, orThrow13, commonOrePlacement(30, HeightRangePlacement.uniform(VerticalAnchor.absolute(136), VerticalAnchor.top())));
        PlacementUtils.register(context, OrePlacements.ORE_COAL_LOWER, orThrow14, commonOrePlacement(20, HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(192))));
        PlacementUtils.register(context, OrePlacements.ORE_IRON_UPPER, orThrow15, commonOrePlacement(90, HeightRangePlacement.triangle(VerticalAnchor.absolute(80), VerticalAnchor.absolute(384))));
        PlacementUtils.register(context, OrePlacements.ORE_IRON_MIDDLE, orThrow15, commonOrePlacement(10, HeightRangePlacement.triangle(VerticalAnchor.absolute(-24), VerticalAnchor.absolute(56))));
        PlacementUtils.register(context, OrePlacements.ORE_IRON_SMALL, orThrow16, commonOrePlacement(10, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(72))));
        PlacementUtils.register(context, OrePlacements.ORE_GOLD_EXTRA, orThrow17, commonOrePlacement(50, HeightRangePlacement.uniform(VerticalAnchor.absolute(32), VerticalAnchor.absolute(256))));
        PlacementUtils.register(context, OrePlacements.ORE_GOLD, orThrow18, commonOrePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(32))));
        PlacementUtils.register(context, OrePlacements.ORE_GOLD_LOWER, orThrow18, orePlacement(CountPlacement.of(UniformInt.of(0, 1)), HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48))));
        PlacementUtils.register(context, OrePlacements.ORE_REDSTONE, orThrow19, commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15))));
        PlacementUtils.register(context, OrePlacements.ORE_REDSTONE_LOWER, orThrow19, commonOrePlacement(8, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-32), VerticalAnchor.aboveBottom(32))));
        PlacementUtils.register(context, OrePlacements.ORE_DIAMOND, orThrow20, commonOrePlacement(7, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        PlacementUtils.register(context, OrePlacements.ORE_DIAMOND_MEDIUM, orThrow21, commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4))));
        PlacementUtils.register(context, OrePlacements.ORE_DIAMOND_LARGE, orThrow22, rareOrePlacement(9, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        PlacementUtils.register(context, OrePlacements.ORE_DIAMOND_BURIED, orThrow23, commonOrePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        PlacementUtils.register(context, OrePlacements.ORE_LAPIS, orThrow24, commonOrePlacement(2, HeightRangePlacement.triangle(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(32))));
        PlacementUtils.register(context, OrePlacements.ORE_LAPIS_BURIED, orThrow25, commonOrePlacement(4, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64))));
        PlacementUtils.register(context, OrePlacements.ORE_INFESTED, orThrow26, commonOrePlacement(14, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(63))));
        PlacementUtils.register(context, OrePlacements.ORE_EMERALD, orThrow27, commonOrePlacement(100, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(480))));
        PlacementUtils.register(context, OrePlacements.ORE_ANCIENT_DEBRIS_LARGE, orThrow28, InSquarePlacement.spread(), HeightRangePlacement.triangle(VerticalAnchor.absolute(8), VerticalAnchor.absolute(24)), BiomeFilter.biome());
        PlacementUtils.register(context, OrePlacements.ORE_ANCIENT_DEBRIS_SMALL, orThrow29, InSquarePlacement.spread(), PlacementUtils.RANGE_8_8, BiomeFilter.biome());
        PlacementUtils.register(context, OrePlacements.ORE_COPPER, orThrow30, commonOrePlacement(16, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(112))));
        PlacementUtils.register(context, OrePlacements.ORE_COPPER_LARGE, orThrow31, commonOrePlacement(16, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(112))));
        PlacementUtils.register(context, OrePlacements.ORE_CLAY, orThrow32, commonOrePlacement(46, PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT));
    }
    
    static {
        ORE_MAGMA = PlacementUtils.createKey("ore_magma");
        ORE_SOUL_SAND = PlacementUtils.createKey("ore_soul_sand");
        ORE_GOLD_DELTAS = PlacementUtils.createKey("ore_gold_deltas");
        ORE_QUARTZ_DELTAS = PlacementUtils.createKey("ore_quartz_deltas");
        ORE_GOLD_NETHER = PlacementUtils.createKey("ore_gold_nether");
        ORE_QUARTZ_NETHER = PlacementUtils.createKey("ore_quartz_nether");
        ORE_GRAVEL_NETHER = PlacementUtils.createKey("ore_gravel_nether");
        ORE_BLACKSTONE = PlacementUtils.createKey("ore_blackstone");
        ORE_DIRT = PlacementUtils.createKey("ore_dirt");
        ORE_GRAVEL = PlacementUtils.createKey("ore_gravel");
        ORE_GRANITE_UPPER = PlacementUtils.createKey("ore_granite_upper");
        ORE_GRANITE_LOWER = PlacementUtils.createKey("ore_granite_lower");
        ORE_DIORITE_UPPER = PlacementUtils.createKey("ore_diorite_upper");
        ORE_DIORITE_LOWER = PlacementUtils.createKey("ore_diorite_lower");
        ORE_ANDESITE_UPPER = PlacementUtils.createKey("ore_andesite_upper");
        ORE_ANDESITE_LOWER = PlacementUtils.createKey("ore_andesite_lower");
        ORE_TUFF = PlacementUtils.createKey("ore_tuff");
        ORE_COAL_UPPER = PlacementUtils.createKey("ore_coal_upper");
        ORE_COAL_LOWER = PlacementUtils.createKey("ore_coal_lower");
        ORE_IRON_UPPER = PlacementUtils.createKey("ore_iron_upper");
        ORE_IRON_MIDDLE = PlacementUtils.createKey("ore_iron_middle");
        ORE_IRON_SMALL = PlacementUtils.createKey("ore_iron_small");
        ORE_GOLD_EXTRA = PlacementUtils.createKey("ore_gold_extra");
        ORE_GOLD = PlacementUtils.createKey("ore_gold");
        ORE_GOLD_LOWER = PlacementUtils.createKey("ore_gold_lower");
        ORE_REDSTONE = PlacementUtils.createKey("ore_redstone");
        ORE_REDSTONE_LOWER = PlacementUtils.createKey("ore_redstone_lower");
        ORE_DIAMOND = PlacementUtils.createKey("ore_diamond");
        ORE_DIAMOND_MEDIUM = PlacementUtils.createKey("ore_diamond_medium");
        ORE_DIAMOND_LARGE = PlacementUtils.createKey("ore_diamond_large");
        ORE_DIAMOND_BURIED = PlacementUtils.createKey("ore_diamond_buried");
        ORE_LAPIS = PlacementUtils.createKey("ore_lapis");
        ORE_LAPIS_BURIED = PlacementUtils.createKey("ore_lapis_buried");
        ORE_INFESTED = PlacementUtils.createKey("ore_infested");
        ORE_EMERALD = PlacementUtils.createKey("ore_emerald");
        ORE_ANCIENT_DEBRIS_LARGE = PlacementUtils.createKey("ore_ancient_debris_large");
        ORE_ANCIENT_DEBRIS_SMALL = PlacementUtils.createKey("ore_debris_small");
        ORE_COPPER = PlacementUtils.createKey("ore_copper");
        ORE_COPPER_LARGE = PlacementUtils.createKey("ore_copper_large");
        ORE_CLAY = PlacementUtils.createKey("ore_clay");
    }
}
