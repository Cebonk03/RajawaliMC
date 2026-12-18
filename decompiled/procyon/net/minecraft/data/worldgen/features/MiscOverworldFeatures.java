// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class MiscOverworldFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> ICE_SPIKE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ICE_PATCH;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_ROCK;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ICEBERG_PACKED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ICEBERG_BLUE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_ICE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAKE_LAVA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_CLAY;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_GRAVEL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_SAND;
    public static final ResourceKey<ConfiguredFeature<?, ?>> FREEZE_TOP_LAYER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_GRASS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> BONUS_CHEST;
    public static final ResourceKey<ConfiguredFeature<?, ?>> VOID_START_PLATFORM;
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_WELL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPRING_LAVA_OVERWORLD;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPRING_LAVA_FROZEN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPRING_WATER;
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context, MiscOverworldFeatures.ICE_SPIKE, Feature.ICE_SPIKE);
        FeatureUtils.register(context, MiscOverworldFeatures.ICE_PATCH, Feature.DISK, new DiskConfiguration(RuleBasedBlockStateProvider.simple(Blocks.PACKED_ICE), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.MYCELIUM, Blocks.SNOW_BLOCK, Blocks.ICE)), UniformInt.of(2, 3), 1));
        FeatureUtils.register(context, MiscOverworldFeatures.FOREST_ROCK, Feature.FOREST_ROCK, new BlockStateConfiguration(Blocks.MOSSY_COBBLESTONE.defaultBlockState()));
        FeatureUtils.register(context, MiscOverworldFeatures.ICEBERG_PACKED, Feature.ICEBERG, new BlockStateConfiguration(Blocks.PACKED_ICE.defaultBlockState()));
        FeatureUtils.register(context, MiscOverworldFeatures.ICEBERG_BLUE, Feature.ICEBERG, new BlockStateConfiguration(Blocks.BLUE_ICE.defaultBlockState()));
        FeatureUtils.register(context, MiscOverworldFeatures.BLUE_ICE, Feature.BLUE_ICE);
        FeatureUtils.register(context, MiscOverworldFeatures.LAKE_LAVA, Feature.LAKE, new LakeFeature.Configuration(BlockStateProvider.simple(Blocks.LAVA.defaultBlockState()), BlockStateProvider.simple(Blocks.STONE.defaultBlockState())));
        FeatureUtils.register(context, MiscOverworldFeatures.DISK_CLAY, Feature.DISK, new DiskConfiguration(RuleBasedBlockStateProvider.simple(Blocks.CLAY), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.CLAY)), UniformInt.of(2, 3), 1));
        FeatureUtils.register(context, MiscOverworldFeatures.DISK_GRAVEL, Feature.DISK, new DiskConfiguration(RuleBasedBlockStateProvider.simple(Blocks.GRAVEL), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK)), UniformInt.of(2, 5), 2));
        FeatureUtils.register(context, MiscOverworldFeatures.DISK_SAND, Feature.DISK, new DiskConfiguration(new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.SAND), List.of(new RuleBasedBlockStateProvider.Rule(BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.AIR), BlockStateProvider.simple(Blocks.SANDSTONE)))), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.GRASS_BLOCK)), UniformInt.of(2, 6), 2));
        FeatureUtils.register(context, MiscOverworldFeatures.FREEZE_TOP_LAYER, Feature.FREEZE_TOP_LAYER);
        FeatureUtils.register(context, MiscOverworldFeatures.DISK_GRASS, Feature.DISK, new DiskConfiguration(new RuleBasedBlockStateProvider(BlockStateProvider.simple(Blocks.DIRT), List.of(new RuleBasedBlockStateProvider.Rule(BlockPredicate.not(BlockPredicate.anyOf(BlockPredicate.solid(Direction.UP.getUnitVec3i()), BlockPredicate.matchesFluids(Direction.UP.getUnitVec3i(), Fluids.WATER))), BlockStateProvider.simple(Blocks.GRASS_BLOCK)))), BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.MUD)), UniformInt.of(2, 6), 2));
        FeatureUtils.register(context, MiscOverworldFeatures.BONUS_CHEST, Feature.BONUS_CHEST);
        FeatureUtils.register(context, MiscOverworldFeatures.VOID_START_PLATFORM, Feature.VOID_START_PLATFORM);
        FeatureUtils.register(context, MiscOverworldFeatures.DESERT_WELL, Feature.DESERT_WELL);
        FeatureUtils.register(context, MiscOverworldFeatures.SPRING_LAVA_OVERWORLD, Feature.SPRING, new SpringConfiguration(Fluids.LAVA.defaultFluidState(), true, 4, 1, (HolderSet<Block>)HolderSet.direct((Function<Block, Holder<Object>>)Block::builtInRegistryHolder, Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.CALCITE, Blocks.DIRT)));
        FeatureUtils.register(context, MiscOverworldFeatures.SPRING_LAVA_FROZEN, Feature.SPRING, new SpringConfiguration(Fluids.LAVA.defaultFluidState(), true, 4, 1, (HolderSet<Block>)HolderSet.direct((Function<Block, Holder<Object>>)Block::builtInRegistryHolder, Blocks.SNOW_BLOCK, Blocks.POWDER_SNOW, Blocks.PACKED_ICE)));
        FeatureUtils.register(context, MiscOverworldFeatures.SPRING_WATER, Feature.SPRING, new SpringConfiguration(Fluids.WATER.defaultFluidState(), true, 4, 1, (HolderSet<Block>)HolderSet.direct((Function<Block, Holder<Object>>)Block::builtInRegistryHolder, Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.CALCITE, Blocks.DIRT, Blocks.SNOW_BLOCK, Blocks.POWDER_SNOW, Blocks.PACKED_ICE)));
    }
    
    static {
        ICE_SPIKE = FeatureUtils.createKey("ice_spike");
        ICE_PATCH = FeatureUtils.createKey("ice_patch");
        FOREST_ROCK = FeatureUtils.createKey("forest_rock");
        ICEBERG_PACKED = FeatureUtils.createKey("iceberg_packed");
        ICEBERG_BLUE = FeatureUtils.createKey("iceberg_blue");
        BLUE_ICE = FeatureUtils.createKey("blue_ice");
        LAKE_LAVA = FeatureUtils.createKey("lake_lava");
        DISK_CLAY = FeatureUtils.createKey("disk_clay");
        DISK_GRAVEL = FeatureUtils.createKey("disk_gravel");
        DISK_SAND = FeatureUtils.createKey("disk_sand");
        FREEZE_TOP_LAYER = FeatureUtils.createKey("freeze_top_layer");
        DISK_GRASS = FeatureUtils.createKey("disk_grass");
        BONUS_CHEST = FeatureUtils.createKey("bonus_chest");
        VOID_START_PLATFORM = FeatureUtils.createKey("void_start_platform");
        DESERT_WELL = FeatureUtils.createKey("desert_well");
        SPRING_LAVA_OVERWORLD = FeatureUtils.createKey("spring_lava_overworld");
        SPRING_LAVA_FROZEN = FeatureUtils.createKey("spring_lava_frozen");
        SPRING_WATER = FeatureUtils.createKey("spring_water");
    }
}
