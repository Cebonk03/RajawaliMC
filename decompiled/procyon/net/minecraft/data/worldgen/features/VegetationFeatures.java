// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.stateproviders.DualNoiseProvider;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseThresholdProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.util.valueproviders.BiasedToBottomInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class VegetationFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_NO_PODZOL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_SOME_PODZOL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> VINES;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BROWN_MUSHROOM;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_RED_MUSHROOM;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SUNFLOWER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_PUMPKIN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BERRY_BUSH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_TAIGA_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GRASS_MEADOW;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_GRASS_JUNGLE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SINGLE_PIECE_OF_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_DEAD_BUSH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_DRY_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_MELON;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_WATERLILY;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_TALL_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_LARGE_FERN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_BUSH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_LEAF_LITTER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_FIREFLY_BUSH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_CACTUS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PATCH_SUGAR_CANE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_DEFAULT;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_FLOWER_FOREST;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_SWAMP;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_PLAIN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_MEADOW;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_CHERRY;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_PALE_GARDEN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILDFLOWERS_BIRCH_FOREST;
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILDFLOWERS_MEADOW;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_FLOWERS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_FOREST_FLOWERS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_FOREST_VEGETATION;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_GARDEN_VEGETATION;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_VEGETATION;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH_BONEMEAL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_FLOWER_FOREST;
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEADOW_TREES;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_TAIGA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_BADLANDS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_GROVE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_SAVANNA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_SNOWY;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_BIRCH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_TALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_WINDSWEPT_HILLS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_WATER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_BIRCH_AND_OAK_LEAF_LITTER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_PLAINS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_SPARSE_JUNGLE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_OLD_GROWTH_SPRUCE_TAIGA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_OLD_GROWTH_PINE_TAIGA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_JUNGLE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_VEGETATION;
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_ISLAND_VEGETATION;
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_VEGETATION;
    private static final float FALLEN_TREE_ONE_IN_CHANCE = 80.0f;
    
    private static RandomPatchConfiguration grassPatch(final BlockStateProvider stateProvider, final int tries) {
        return FeatureUtils.simpleRandomPatchConfiguration(tries, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(stateProvider)));
    }
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        final HolderGetter<ConfiguredFeature<?, ?>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        final Holder<ConfiguredFeature<?, ?>> orThrow = holderGetter.getOrThrow(TreeFeatures.HUGE_BROWN_MUSHROOM);
        final Holder<ConfiguredFeature<?, ?>> orThrow2 = holderGetter.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM);
        final Holder<ConfiguredFeature<?, ?>> orThrow3 = holderGetter.getOrThrow(TreeFeatures.FANCY_OAK_BEES_005);
        final Holder<ConfiguredFeature<?, ?>> orThrow4 = holderGetter.getOrThrow(TreeFeatures.OAK_BEES_005);
        final Holder<ConfiguredFeature<?, ?>> orThrow5 = holderGetter.getOrThrow(VegetationFeatures.PATCH_GRASS_JUNGLE);
        final HolderGetter<PlacedFeature> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends PlacedFeature>>)Registries.PLACED_FEATURE);
        final Holder<PlacedFeature> orThrow6 = holderGetter2.getOrThrow(TreePlacements.PALE_OAK_CHECKED);
        final Holder<PlacedFeature> orThrow7 = holderGetter2.getOrThrow(TreePlacements.PALE_OAK_CREAKING_CHECKED);
        final Holder<PlacedFeature> orThrow8 = holderGetter2.getOrThrow(TreePlacements.FANCY_OAK_CHECKED);
        final Holder<PlacedFeature> orThrow9 = holderGetter2.getOrThrow(TreePlacements.BIRCH_BEES_002);
        final Holder<PlacedFeature> orThrow10 = holderGetter2.getOrThrow(TreePlacements.FANCY_OAK_BEES_002);
        final Holder<PlacedFeature> orThrow11 = holderGetter2.getOrThrow(TreePlacements.FANCY_OAK_BEES);
        final Holder<PlacedFeature> orThrow12 = holderGetter2.getOrThrow(TreePlacements.PINE_CHECKED);
        final Holder<PlacedFeature> orThrow13 = holderGetter2.getOrThrow(TreePlacements.SPRUCE_CHECKED);
        final Holder<PlacedFeature> orThrow14 = holderGetter2.getOrThrow(TreePlacements.PINE_ON_SNOW);
        final Holder<PlacedFeature> orThrow15 = holderGetter2.getOrThrow(TreePlacements.ACACIA_CHECKED);
        final Holder<PlacedFeature> orThrow16 = holderGetter2.getOrThrow(TreePlacements.SUPER_BIRCH_BEES_0002);
        final Holder<PlacedFeature> orThrow17 = holderGetter2.getOrThrow(TreePlacements.BIRCH_BEES_0002_PLACED);
        final Holder<PlacedFeature> orThrow18 = holderGetter2.getOrThrow(TreePlacements.BIRCH_BEES_0002_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow19 = holderGetter2.getOrThrow(TreePlacements.FANCY_OAK_BEES_0002_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow20 = holderGetter2.getOrThrow(TreePlacements.JUNGLE_BUSH);
        final Holder<PlacedFeature> orThrow21 = holderGetter2.getOrThrow(TreePlacements.MEGA_SPRUCE_CHECKED);
        final Holder<PlacedFeature> orThrow22 = holderGetter2.getOrThrow(TreePlacements.MEGA_PINE_CHECKED);
        final Holder<PlacedFeature> orThrow23 = holderGetter2.getOrThrow(TreePlacements.MEGA_JUNGLE_TREE_CHECKED);
        final Holder<PlacedFeature> orThrow24 = holderGetter2.getOrThrow(TreePlacements.TALL_MANGROVE_CHECKED);
        final Holder<PlacedFeature> orThrow25 = holderGetter2.getOrThrow(TreePlacements.OAK_CHECKED);
        final Holder<PlacedFeature> orThrow26 = holderGetter2.getOrThrow(TreePlacements.OAK_BEES_002);
        final Holder<PlacedFeature> orThrow27 = holderGetter2.getOrThrow(TreePlacements.SUPER_BIRCH_BEES);
        final Holder<PlacedFeature> orThrow28 = holderGetter2.getOrThrow(TreePlacements.SPRUCE_ON_SNOW);
        final Holder<PlacedFeature> orThrow29 = holderGetter2.getOrThrow(TreePlacements.OAK_BEES_0002_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow30 = holderGetter2.getOrThrow(TreePlacements.JUNGLE_TREE_CHECKED);
        final Holder<PlacedFeature> orThrow31 = holderGetter2.getOrThrow(TreePlacements.MANGROVE_CHECKED);
        final Holder<PlacedFeature> orThrow32 = holderGetter2.getOrThrow(TreePlacements.OAK_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow33 = holderGetter2.getOrThrow(TreePlacements.DARK_OAK_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow34 = holderGetter2.getOrThrow(TreePlacements.BIRCH_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow35 = holderGetter2.getOrThrow(TreePlacements.FANCY_OAK_LEAF_LITTER);
        final Holder<PlacedFeature> orThrow36 = holderGetter2.getOrThrow(TreePlacements.FALLEN_OAK_TREE);
        final Holder<PlacedFeature> orThrow37 = holderGetter2.getOrThrow(TreePlacements.FALLEN_BIRCH_TREE);
        final Holder<PlacedFeature> orThrow38 = holderGetter2.getOrThrow(TreePlacements.FALLEN_SUPER_BIRCH_TREE);
        final Holder<PlacedFeature> orThrow39 = holderGetter2.getOrThrow(TreePlacements.FALLEN_JUNGLE_TREE);
        final Holder<PlacedFeature> orThrow40 = holderGetter2.getOrThrow(TreePlacements.FALLEN_SPRUCE_TREE);
        FeatureUtils.register(context, VegetationFeatures.BAMBOO_NO_PODZOL, Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.0f));
        FeatureUtils.register(context, VegetationFeatures.BAMBOO_SOME_PODZOL, Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.2f));
        FeatureUtils.register(context, VegetationFeatures.VINES, Feature.VINES);
        FeatureUtils.register(context, VegetationFeatures.PATCH_BROWN_MUSHROOM, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.BROWN_MUSHROOM))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_RED_MUSHROOM, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.RED_MUSHROOM))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_SUNFLOWER, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SUNFLOWER))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_PUMPKIN, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.PUMPKIN)), List.of(Blocks.GRASS_BLOCK)));
        FeatureUtils.register(context, VegetationFeatures.PATCH_BERRY_BUSH, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(((StateHolder<O, BlockState>)Blocks.SWEET_BERRY_BUSH.defaultBlockState()).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 3))), List.of(Blocks.GRASS_BLOCK)));
        FeatureUtils.register(context, VegetationFeatures.PATCH_TAIGA_GRASS, Feature.RANDOM_PATCH, grassPatch(new WeightedStateProvider(WeightedList.builder().add(Blocks.SHORT_GRASS.defaultBlockState(), 1).add(Blocks.FERN.defaultBlockState(), 4)), 32));
        FeatureUtils.register(context, VegetationFeatures.PATCH_GRASS, Feature.RANDOM_PATCH, grassPatch(BlockStateProvider.simple(Blocks.SHORT_GRASS), 32));
        FeatureUtils.register(context, VegetationFeatures.PATCH_GRASS_MEADOW, Feature.RANDOM_PATCH, grassPatch(BlockStateProvider.simple(Blocks.SHORT_GRASS), 16));
        FeatureUtils.register(context, VegetationFeatures.PATCH_LEAF_LITTER, Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(32, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(leafLitterPatchBuilder(1, 3))), BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.GRASS_BLOCK)))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_GRASS_JUNGLE, Feature.RANDOM_PATCH, new RandomPatchConfiguration(32, 7, 3, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.builder().add(Blocks.SHORT_GRASS.defaultBlockState(), 3).add(Blocks.FERN.defaultBlockState(), 1))), BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.not(BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.PODZOL))))));
        FeatureUtils.register(context, VegetationFeatures.SINGLE_PIECE_OF_GRASS, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SHORT_GRASS.defaultBlockState())));
        FeatureUtils.register(context, VegetationFeatures.PATCH_DEAD_BUSH, Feature.RANDOM_PATCH, grassPatch(BlockStateProvider.simple(Blocks.DEAD_BUSH), 4));
        FeatureUtils.register(context, VegetationFeatures.PATCH_DRY_GRASS, Feature.RANDOM_PATCH, grassPatch(new WeightedStateProvider(WeightedList.builder().add(Blocks.SHORT_DRY_GRASS.defaultBlockState(), 1).add(Blocks.TALL_DRY_GRASS.defaultBlockState(), 1)), 64));
        FeatureUtils.register(context, VegetationFeatures.PATCH_MELON, Feature.RANDOM_PATCH, new RandomPatchConfiguration(64, 7, 3, PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MELON)), BlockPredicate.allOf(BlockPredicate.replaceable(), BlockPredicate.noFluid(), BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.GRASS_BLOCK)))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_WATERLILY, Feature.RANDOM_PATCH, new RandomPatchConfiguration(10, 7, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILY_PAD)))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_TALL_GRASS, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.TALL_GRASS))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_LARGE_FERN, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LARGE_FERN))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_BUSH, Feature.RANDOM_PATCH, new RandomPatchConfiguration(24, 5, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.BUSH)))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_CACTUS, Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(10, PlacementUtils.inlinePlaced(Feature.BLOCK_COLUMN, new BlockColumnConfiguration(List.of(BlockColumnConfiguration.layer(BiasedToBottomInt.of(1, 3), BlockStateProvider.simple(Blocks.CACTUS)), BlockColumnConfiguration.layer(new WeightedListInt((WeightedList<IntProvider>)WeightedList.builder().add(ConstantInt.of(0), 3).add(ConstantInt.of(1), 1).build()), BlockStateProvider.simple(Blocks.CACTUS_FLOWER))), Direction.UP, BlockPredicate.ONLY_IN_AIR_PREDICATE, false), BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(Blocks.CACTUS.defaultBlockState(), BlockPos.ZERO))))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_SUGAR_CANE, Feature.RANDOM_PATCH, new RandomPatchConfiguration(20, 4, 0, PlacementUtils.inlinePlaced(Feature.BLOCK_COLUMN, BlockColumnConfiguration.simple(BiasedToBottomInt.of(2, 4), BlockStateProvider.simple(Blocks.SUGAR_CANE)), nearWaterPredicate(Blocks.SUGAR_CANE))));
        FeatureUtils.register(context, VegetationFeatures.PATCH_FIREFLY_BUSH, Feature.RANDOM_PATCH, new RandomPatchConfiguration(20, 4, 3, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.FIREFLY_BUSH)))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_DEFAULT, Feature.FLOWER, grassPatch(new WeightedStateProvider(WeightedList.builder().add(Blocks.POPPY.defaultBlockState(), 2).add(Blocks.DANDELION.defaultBlockState(), 1)), 64));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_FLOWER_FOREST, Feature.FLOWER, new RandomPatchConfiguration(96, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new NoiseProvider(2345L, new NormalNoise.NoiseParameters(0, 1.0, new double[0]), 0.020833334f, List.of(new BlockState[] { Blocks.DANDELION.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.ALLIUM.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.RED_TULIP.defaultBlockState(), Blocks.ORANGE_TULIP.defaultBlockState(), Blocks.WHITE_TULIP.defaultBlockState(), Blocks.PINK_TULIP.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState() }))))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_SWAMP, Feature.FLOWER, new RandomPatchConfiguration(64, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.BLUE_ORCHID)))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_PLAIN, Feature.FLOWER, new RandomPatchConfiguration(64, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new NoiseThresholdProvider(2345L, new NormalNoise.NoiseParameters(0, 1.0, new double[0]), 0.005f, -0.8f, 0.33333334f, Blocks.DANDELION.defaultBlockState(), List.of(Blocks.ORANGE_TULIP.defaultBlockState(), Blocks.RED_TULIP.defaultBlockState(), Blocks.PINK_TULIP.defaultBlockState(), Blocks.WHITE_TULIP.defaultBlockState()), List.of(Blocks.POPPY.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState()))))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_MEADOW, Feature.FLOWER, new RandomPatchConfiguration(96, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new DualNoiseProvider(new InclusiveRange<Integer>(1, 3), new NormalNoise.NoiseParameters(-10, 1.0, new double[0]), 1.0f, 2345L, new NormalNoise.NoiseParameters(-3, 1.0, new double[0]), 1.0f, List.of(Blocks.TALL_GRASS.defaultBlockState(), Blocks.ALLIUM.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.DANDELION.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.SHORT_GRASS.defaultBlockState()))))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_CHERRY, Feature.FLOWER, new RandomPatchConfiguration(96, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(flowerBedPatchBuilder(Blocks.PINK_PETALS))))));
        FeatureUtils.register(context, VegetationFeatures.WILDFLOWERS_BIRCH_FOREST, Feature.FLOWER, new RandomPatchConfiguration(64, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(flowerBedPatchBuilder(Blocks.WILDFLOWERS))))));
        FeatureUtils.register(context, VegetationFeatures.WILDFLOWERS_MEADOW, Feature.FLOWER, new RandomPatchConfiguration(8, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(flowerBedPatchBuilder(Blocks.WILDFLOWERS))))));
        FeatureUtils.register(context, VegetationFeatures.FLOWER_PALE_GARDEN, Feature.FLOWER, new RandomPatchConfiguration(1, 0, 0, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.CLOSED_EYEBLOSSOM), true))));
        FeatureUtils.register(context, VegetationFeatures.FOREST_FLOWERS, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration((HolderSet<PlacedFeature>)HolderSet.direct(PlacementUtils.inlinePlaced(Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILAC))), new PlacementModifier[0]), PlacementUtils.inlinePlaced(Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.ROSE_BUSH))), new PlacementModifier[0]), PlacementUtils.inlinePlaced(Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.PEONY))), new PlacementModifier[0]), PlacementUtils.inlinePlaced(Feature.NO_BONEMEAL_FLOWER, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.LILY_OF_THE_VALLEY))), new PlacementModifier[0]))));
        FeatureUtils.register(context, VegetationFeatures.PALE_FOREST_FLOWERS, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.CLOSED_EYEBLOSSOM), true)));
        FeatureUtils.register(context, VegetationFeatures.DARK_FOREST_VEGETATION, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(PlacementUtils.inlinePlaced(orThrow, new PlacementModifier[0]), 0.025f), new WeightedPlacedFeature(PlacementUtils.inlinePlaced(orThrow2, new PlacementModifier[0]), 0.05f), new WeightedPlacedFeature(orThrow33, 0.6666667f), new WeightedPlacedFeature(orThrow37, 0.0025f), new WeightedPlacedFeature(orThrow34, 0.2f), new WeightedPlacedFeature(orThrow36, 0.0125f), new WeightedPlacedFeature(orThrow35, 0.1f)), orThrow32));
        FeatureUtils.register(context, VegetationFeatures.PALE_GARDEN_VEGETATION, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow7, 0.1f), new WeightedPlacedFeature(orThrow6, 0.9f)), orThrow6));
        FeatureUtils.register(context, VegetationFeatures.PALE_MOSS_VEGETATION, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.builder().add(Blocks.PALE_MOSS_CARPET.defaultBlockState(), 25).add(Blocks.SHORT_GRASS.defaultBlockState(), 25).add(Blocks.TALL_GRASS.defaultBlockState(), 10))));
        FeatureUtils.register(context, VegetationFeatures.PALE_MOSS_PATCH, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(BlockTags.MOSS_REPLACEABLE, BlockStateProvider.simple(Blocks.PALE_MOSS_BLOCK), PlacementUtils.inlinePlaced((Holder<ConfiguredFeature<?, ?>>)holderGetter.getOrThrow(VegetationFeatures.PALE_MOSS_VEGETATION), new PlacementModifier[0]), CaveSurface.FLOOR, ConstantInt.of(1), 0.0f, 5, 0.3f, UniformInt.of(2, 4), 0.75f));
        FeatureUtils.register(context, VegetationFeatures.PALE_MOSS_PATCH_BONEMEAL, Feature.VEGETATION_PATCH, new VegetationPatchConfiguration(BlockTags.MOSS_REPLACEABLE, BlockStateProvider.simple(Blocks.PALE_MOSS_BLOCK), PlacementUtils.inlinePlaced((Holder<ConfiguredFeature<?, ?>>)holderGetter.getOrThrow(VegetationFeatures.PALE_MOSS_VEGETATION), new PlacementModifier[0]), CaveSurface.FLOOR, ConstantInt.of(1), 0.0f, 5, 0.6f, UniformInt.of(1, 2), 0.75f));
        FeatureUtils.register(context, VegetationFeatures.TREES_FLOWER_FOREST, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow37, 0.0025f), new WeightedPlacedFeature(orThrow9, 0.2f), new WeightedPlacedFeature(orThrow10, 0.1f)), orThrow26));
        FeatureUtils.register(context, VegetationFeatures.MEADOW_TREES, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow11, 0.5f)), orThrow27));
        FeatureUtils.register(context, VegetationFeatures.TREES_TAIGA, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow12, 0.33333334f), new WeightedPlacedFeature(orThrow40, 0.0125f)), orThrow13));
        FeatureUtils.register(context, VegetationFeatures.TREES_BADLANDS, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow36, 0.0125f)), orThrow32));
        FeatureUtils.register(context, VegetationFeatures.TREES_GROVE, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow14, 0.33333334f)), orThrow28));
        FeatureUtils.register(context, VegetationFeatures.TREES_SAVANNA, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow15, 0.8f), new WeightedPlacedFeature(orThrow36, 0.0125f)), orThrow25));
        FeatureUtils.register(context, VegetationFeatures.TREES_SNOWY, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow40, 0.0125f)), orThrow13));
        FeatureUtils.register(context, VegetationFeatures.TREES_BIRCH, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow37, 0.0125f)), orThrow17));
        FeatureUtils.register(context, VegetationFeatures.BIRCH_TALL, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow38, 0.00625f), new WeightedPlacedFeature(orThrow16, 0.5f), new WeightedPlacedFeature(orThrow37, 0.0125f)), orThrow17));
        FeatureUtils.register(context, VegetationFeatures.TREES_WINDSWEPT_HILLS, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow40, 0.008325f), new WeightedPlacedFeature(orThrow13, 0.666f), new WeightedPlacedFeature(orThrow8, 0.1f), new WeightedPlacedFeature(orThrow36, 0.0125f)), orThrow25));
        FeatureUtils.register(context, VegetationFeatures.TREES_WATER, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow8, 0.1f)), orThrow25));
        FeatureUtils.register(context, VegetationFeatures.TREES_BIRCH_AND_OAK_LEAF_LITTER, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow37, 0.0025f), new WeightedPlacedFeature(orThrow18, 0.2f), new WeightedPlacedFeature(orThrow19, 0.1f), new WeightedPlacedFeature(orThrow36, 0.0125f)), orThrow29));
        FeatureUtils.register(context, VegetationFeatures.TREES_PLAINS, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(PlacementUtils.inlinePlaced(orThrow3, new PlacementModifier[0]), 0.33333334f), new WeightedPlacedFeature(orThrow36, 0.0125f)), PlacementUtils.inlinePlaced(orThrow4, new PlacementModifier[0])));
        FeatureUtils.register(context, VegetationFeatures.TREES_SPARSE_JUNGLE, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow8, 0.1f), new WeightedPlacedFeature(orThrow20, 0.5f), new WeightedPlacedFeature(orThrow39, 0.0125f)), orThrow30));
        FeatureUtils.register(context, VegetationFeatures.TREES_OLD_GROWTH_SPRUCE_TAIGA, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow21, 0.33333334f), new WeightedPlacedFeature(orThrow12, 0.33333334f), new WeightedPlacedFeature(orThrow40, 0.0125f)), orThrow13));
        FeatureUtils.register(context, VegetationFeatures.TREES_OLD_GROWTH_PINE_TAIGA, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow21, 0.025641026f), new WeightedPlacedFeature(orThrow22, 0.30769232f), new WeightedPlacedFeature(orThrow12, 0.33333334f), new WeightedPlacedFeature(orThrow40, 0.0125f)), orThrow13));
        FeatureUtils.register(context, VegetationFeatures.TREES_JUNGLE, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow8, 0.1f), new WeightedPlacedFeature(orThrow20, 0.5f), new WeightedPlacedFeature(orThrow23, 0.33333334f), new WeightedPlacedFeature(orThrow39, 0.0125f)), orThrow30));
        FeatureUtils.register(context, VegetationFeatures.BAMBOO_VEGETATION, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow8, 0.05f), new WeightedPlacedFeature(orThrow20, 0.15f), new WeightedPlacedFeature(orThrow23, 0.7f)), PlacementUtils.inlinePlaced(orThrow5, new PlacementModifier[0])));
        FeatureUtils.register(context, VegetationFeatures.MUSHROOM_ISLAND_VEGETATION, Feature.RANDOM_BOOLEAN_SELECTOR, new RandomBooleanFeatureConfiguration(PlacementUtils.inlinePlaced(orThrow2, new PlacementModifier[0]), PlacementUtils.inlinePlaced(orThrow, new PlacementModifier[0])));
        FeatureUtils.register(context, VegetationFeatures.MANGROVE_VEGETATION, Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(orThrow24, 0.85f)), orThrow31));
    }
    
    private static WeightedList.Builder<BlockState> flowerBedPatchBuilder(final Block block) {
        return segmentedBlockPatchBuilder(block, 1, 4, FlowerBedBlock.AMOUNT, FlowerBedBlock.FACING);
    }
    
    public static WeightedList.Builder<BlockState> leafLitterPatchBuilder(final int minAmount, final int maxAmount) {
        return segmentedBlockPatchBuilder(Blocks.LEAF_LITTER, minAmount, maxAmount, LeafLitterBlock.AMOUNT, LeafLitterBlock.FACING);
    }
    
    private static WeightedList.Builder<BlockState> segmentedBlockPatchBuilder(final Block block, final int minAmount, final int maxAmount, final IntegerProperty amountProperty, final EnumProperty<Direction> directionProperty) {
        final WeightedList.Builder<BlockState> builder = WeightedList.builder();
        for (int i = minAmount; i <= maxAmount; ++i) {
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                builder.add(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)block.defaultBlockState()).setValue((Property<Comparable>)amountProperty, i)).setValue(directionProperty, direction), 1);
            }
        }
        return builder;
    }
    
    public static BlockPredicateFilter nearWaterPredicate(final Block block) {
        return BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(block.defaultBlockState(), BlockPos.ZERO), BlockPredicate.anyOf(BlockPredicate.matchesFluids(new BlockPos(1, -1, 0), Fluids.WATER, Fluids.FLOWING_WATER), BlockPredicate.matchesFluids(new BlockPos(-1, -1, 0), Fluids.WATER, Fluids.FLOWING_WATER), BlockPredicate.matchesFluids(new BlockPos(0, -1, 1), Fluids.WATER, Fluids.FLOWING_WATER), BlockPredicate.matchesFluids(new BlockPos(0, -1, -1), Fluids.WATER, Fluids.FLOWING_WATER))));
    }
    
    static {
        BAMBOO_NO_PODZOL = FeatureUtils.createKey("bamboo_no_podzol");
        BAMBOO_SOME_PODZOL = FeatureUtils.createKey("bamboo_some_podzol");
        VINES = FeatureUtils.createKey("vines");
        PATCH_BROWN_MUSHROOM = FeatureUtils.createKey("patch_brown_mushroom");
        PATCH_RED_MUSHROOM = FeatureUtils.createKey("patch_red_mushroom");
        PATCH_SUNFLOWER = FeatureUtils.createKey("patch_sunflower");
        PATCH_PUMPKIN = FeatureUtils.createKey("patch_pumpkin");
        PATCH_BERRY_BUSH = FeatureUtils.createKey("patch_berry_bush");
        PATCH_TAIGA_GRASS = FeatureUtils.createKey("patch_taiga_grass");
        PATCH_GRASS = FeatureUtils.createKey("patch_grass");
        PATCH_GRASS_MEADOW = FeatureUtils.createKey("patch_grass_meadow");
        PATCH_GRASS_JUNGLE = FeatureUtils.createKey("patch_grass_jungle");
        SINGLE_PIECE_OF_GRASS = FeatureUtils.createKey("single_piece_of_grass");
        PATCH_DEAD_BUSH = FeatureUtils.createKey("patch_dead_bush");
        PATCH_DRY_GRASS = FeatureUtils.createKey("patch_dry_grass");
        PATCH_MELON = FeatureUtils.createKey("patch_melon");
        PATCH_WATERLILY = FeatureUtils.createKey("patch_waterlily");
        PATCH_TALL_GRASS = FeatureUtils.createKey("patch_tall_grass");
        PATCH_LARGE_FERN = FeatureUtils.createKey("patch_large_fern");
        PATCH_BUSH = FeatureUtils.createKey("patch_bush");
        PATCH_LEAF_LITTER = FeatureUtils.createKey("patch_leaf_litter");
        PATCH_FIREFLY_BUSH = FeatureUtils.createKey("patch_firefly_bush");
        PATCH_CACTUS = FeatureUtils.createKey("patch_cactus");
        PATCH_SUGAR_CANE = FeatureUtils.createKey("patch_sugar_cane");
        FLOWER_DEFAULT = FeatureUtils.createKey("flower_default");
        FLOWER_FLOWER_FOREST = FeatureUtils.createKey("flower_flower_forest");
        FLOWER_SWAMP = FeatureUtils.createKey("flower_swamp");
        FLOWER_PLAIN = FeatureUtils.createKey("flower_plain");
        FLOWER_MEADOW = FeatureUtils.createKey("flower_meadow");
        FLOWER_CHERRY = FeatureUtils.createKey("flower_cherry");
        FLOWER_PALE_GARDEN = FeatureUtils.createKey("flower_pale_garden");
        WILDFLOWERS_BIRCH_FOREST = FeatureUtils.createKey("wildflowers_birch_forest");
        WILDFLOWERS_MEADOW = FeatureUtils.createKey("wildflowers_meadow");
        FOREST_FLOWERS = FeatureUtils.createKey("forest_flowers");
        PALE_FOREST_FLOWERS = FeatureUtils.createKey("pale_forest_flowers");
        DARK_FOREST_VEGETATION = FeatureUtils.createKey("dark_forest_vegetation");
        PALE_GARDEN_VEGETATION = FeatureUtils.createKey("pale_garden_vegetation");
        PALE_MOSS_VEGETATION = FeatureUtils.createKey("pale_moss_vegetation");
        PALE_MOSS_PATCH = FeatureUtils.createKey("pale_moss_patch");
        PALE_MOSS_PATCH_BONEMEAL = FeatureUtils.createKey("pale_moss_patch_bonemeal");
        TREES_FLOWER_FOREST = FeatureUtils.createKey("trees_flower_forest");
        MEADOW_TREES = FeatureUtils.createKey("meadow_trees");
        TREES_TAIGA = FeatureUtils.createKey("trees_taiga");
        TREES_BADLANDS = FeatureUtils.createKey("trees_badlands");
        TREES_GROVE = FeatureUtils.createKey("trees_grove");
        TREES_SAVANNA = FeatureUtils.createKey("trees_savanna");
        TREES_SNOWY = FeatureUtils.createKey("trees_snowy");
        TREES_BIRCH = FeatureUtils.createKey("trees_birch");
        BIRCH_TALL = FeatureUtils.createKey("birch_tall");
        TREES_WINDSWEPT_HILLS = FeatureUtils.createKey("trees_windswept_hills");
        TREES_WATER = FeatureUtils.createKey("trees_water");
        TREES_BIRCH_AND_OAK_LEAF_LITTER = FeatureUtils.createKey("trees_birch_and_oak_leaf_litter");
        TREES_PLAINS = FeatureUtils.createKey("trees_plains");
        TREES_SPARSE_JUNGLE = FeatureUtils.createKey("trees_sparse_jungle");
        TREES_OLD_GROWTH_SPRUCE_TAIGA = FeatureUtils.createKey("trees_old_growth_spruce_taiga");
        TREES_OLD_GROWTH_PINE_TAIGA = FeatureUtils.createKey("trees_old_growth_pine_taiga");
        TREES_JUNGLE = FeatureUtils.createKey("trees_jungle");
        BAMBOO_VEGETATION = FeatureUtils.createKey("bamboo_vegetation");
        MUSHROOM_ISLAND_VEGETATION = FeatureUtils.createKey("mushroom_island_vegetation");
        MANGROVE_VEGETATION = FeatureUtils.createKey("mangrove_vegetation");
    }
}
