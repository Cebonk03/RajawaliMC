// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.feature.Feature;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.tags.BlockTags;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class OreFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_MAGMA;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_SOUL_SAND;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_NETHER_GOLD;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_QUARTZ;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GRAVEL_NETHER;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_BLACKSTONE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIRT;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GRAVEL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GRANITE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIORITE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_ANDESITE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_TUFF;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_COAL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_COAL_BURIED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_IRON;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_IRON_SMALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GOLD;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_GOLD_BURIED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_REDSTONE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIAMOND_SMALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIAMOND_MEDIUM;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIAMOND_LARGE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_DIAMOND_BURIED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LAPIS;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LAPIS_BURIED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_INFESTED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_EMERALD;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_ANCIENT_DEBRIS_LARGE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_ANCIENT_DEBRIS_SMALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_COPPPER_SMALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_COPPER_LARGE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_CLAY;
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        final RuleTest ruleTest = new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD);
        final RuleTest ruleTest2 = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        final RuleTest ruleTest3 = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        final RuleTest ruleTest4 = new BlockMatchTest(Blocks.NETHERRACK);
        final RuleTest ruleTest5 = new TagMatchTest(BlockTags.BASE_STONE_NETHER);
        final List<OreConfiguration.TargetBlockState> list = List.of(OreConfiguration.target(ruleTest2, Blocks.IRON_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_IRON_ORE.defaultBlockState()));
        final List<OreConfiguration.TargetBlockState> list2 = List.of(OreConfiguration.target(ruleTest2, Blocks.GOLD_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState()));
        final List<OreConfiguration.TargetBlockState> list3 = List.of(OreConfiguration.target(ruleTest2, Blocks.DIAMOND_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState()));
        final List<OreConfiguration.TargetBlockState> list4 = List.of(OreConfiguration.target(ruleTest2, Blocks.LAPIS_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState()));
        final List<OreConfiguration.TargetBlockState> list5 = List.of(OreConfiguration.target(ruleTest2, Blocks.COPPER_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState()));
        final List<OreConfiguration.TargetBlockState> list6 = List.of(OreConfiguration.target(ruleTest2, Blocks.COAL_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_COAL_ORE.defaultBlockState()));
        FeatureUtils.register(context, OreFeatures.ORE_MAGMA, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.MAGMA_BLOCK.defaultBlockState(), 33));
        FeatureUtils.register(context, OreFeatures.ORE_SOUL_SAND, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.SOUL_SAND.defaultBlockState(), 12));
        FeatureUtils.register(context, OreFeatures.ORE_NETHER_GOLD, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.NETHER_GOLD_ORE.defaultBlockState(), 10));
        FeatureUtils.register(context, OreFeatures.ORE_QUARTZ, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.NETHER_QUARTZ_ORE.defaultBlockState(), 14));
        FeatureUtils.register(context, OreFeatures.ORE_GRAVEL_NETHER, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.GRAVEL.defaultBlockState(), 33));
        FeatureUtils.register(context, OreFeatures.ORE_BLACKSTONE, Feature.ORE, new OreConfiguration(ruleTest4, Blocks.BLACKSTONE.defaultBlockState(), 33));
        FeatureUtils.register(context, OreFeatures.ORE_DIRT, Feature.ORE, new OreConfiguration(ruleTest, Blocks.DIRT.defaultBlockState(), 33));
        FeatureUtils.register(context, OreFeatures.ORE_GRAVEL, Feature.ORE, new OreConfiguration(ruleTest, Blocks.GRAVEL.defaultBlockState(), 33));
        FeatureUtils.register(context, OreFeatures.ORE_GRANITE, Feature.ORE, new OreConfiguration(ruleTest, Blocks.GRANITE.defaultBlockState(), 64));
        FeatureUtils.register(context, OreFeatures.ORE_DIORITE, Feature.ORE, new OreConfiguration(ruleTest, Blocks.DIORITE.defaultBlockState(), 64));
        FeatureUtils.register(context, OreFeatures.ORE_ANDESITE, Feature.ORE, new OreConfiguration(ruleTest, Blocks.ANDESITE.defaultBlockState(), 64));
        FeatureUtils.register(context, OreFeatures.ORE_TUFF, Feature.ORE, new OreConfiguration(ruleTest, Blocks.TUFF.defaultBlockState(), 64));
        FeatureUtils.register(context, OreFeatures.ORE_COAL, Feature.ORE, new OreConfiguration(list6, 17));
        FeatureUtils.register(context, OreFeatures.ORE_COAL_BURIED, Feature.ORE, new OreConfiguration(list6, 17, 0.5f));
        FeatureUtils.register(context, OreFeatures.ORE_IRON, Feature.ORE, new OreConfiguration(list, 9));
        FeatureUtils.register(context, OreFeatures.ORE_IRON_SMALL, Feature.ORE, new OreConfiguration(list, 4));
        FeatureUtils.register(context, OreFeatures.ORE_GOLD, Feature.ORE, new OreConfiguration(list2, 9));
        FeatureUtils.register(context, OreFeatures.ORE_GOLD_BURIED, Feature.ORE, new OreConfiguration(list2, 9, 0.5f));
        FeatureUtils.register(context, OreFeatures.ORE_REDSTONE, Feature.ORE, new OreConfiguration(List.of(OreConfiguration.target(ruleTest2, Blocks.REDSTONE_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState())), 8));
        FeatureUtils.register(context, OreFeatures.ORE_DIAMOND_SMALL, Feature.ORE, new OreConfiguration(list3, 4, 0.5f));
        FeatureUtils.register(context, OreFeatures.ORE_DIAMOND_LARGE, Feature.ORE, new OreConfiguration(list3, 12, 0.7f));
        FeatureUtils.register(context, OreFeatures.ORE_DIAMOND_BURIED, Feature.ORE, new OreConfiguration(list3, 8, 1.0f));
        FeatureUtils.register(context, OreFeatures.ORE_DIAMOND_MEDIUM, Feature.ORE, new OreConfiguration(list3, 8, 0.5f));
        FeatureUtils.register(context, OreFeatures.ORE_LAPIS, Feature.ORE, new OreConfiguration(list4, 7));
        FeatureUtils.register(context, OreFeatures.ORE_LAPIS_BURIED, Feature.ORE, new OreConfiguration(list4, 7, 1.0f));
        FeatureUtils.register(context, OreFeatures.ORE_INFESTED, Feature.ORE, new OreConfiguration(List.of(OreConfiguration.target(ruleTest2, Blocks.INFESTED_STONE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.INFESTED_DEEPSLATE.defaultBlockState())), 9));
        FeatureUtils.register(context, OreFeatures.ORE_EMERALD, Feature.ORE, new OreConfiguration(List.of(OreConfiguration.target(ruleTest2, Blocks.EMERALD_ORE.defaultBlockState()), OreConfiguration.target(ruleTest3, Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState())), 3));
        FeatureUtils.register(context, OreFeatures.ORE_ANCIENT_DEBRIS_LARGE, Feature.SCATTERED_ORE, new OreConfiguration(ruleTest5, Blocks.ANCIENT_DEBRIS.defaultBlockState(), 3, 1.0f));
        FeatureUtils.register(context, OreFeatures.ORE_ANCIENT_DEBRIS_SMALL, Feature.SCATTERED_ORE, new OreConfiguration(ruleTest5, Blocks.ANCIENT_DEBRIS.defaultBlockState(), 2, 1.0f));
        FeatureUtils.register(context, OreFeatures.ORE_COPPPER_SMALL, Feature.ORE, new OreConfiguration(list5, 10));
        FeatureUtils.register(context, OreFeatures.ORE_COPPER_LARGE, Feature.ORE, new OreConfiguration(list5, 20));
        FeatureUtils.register(context, OreFeatures.ORE_CLAY, Feature.ORE, new OreConfiguration(ruleTest, Blocks.CLAY.defaultBlockState(), 33));
    }
    
    static {
        ORE_MAGMA = FeatureUtils.createKey("ore_magma");
        ORE_SOUL_SAND = FeatureUtils.createKey("ore_soul_sand");
        ORE_NETHER_GOLD = FeatureUtils.createKey("ore_nether_gold");
        ORE_QUARTZ = FeatureUtils.createKey("ore_quartz");
        ORE_GRAVEL_NETHER = FeatureUtils.createKey("ore_gravel_nether");
        ORE_BLACKSTONE = FeatureUtils.createKey("ore_blackstone");
        ORE_DIRT = FeatureUtils.createKey("ore_dirt");
        ORE_GRAVEL = FeatureUtils.createKey("ore_gravel");
        ORE_GRANITE = FeatureUtils.createKey("ore_granite");
        ORE_DIORITE = FeatureUtils.createKey("ore_diorite");
        ORE_ANDESITE = FeatureUtils.createKey("ore_andesite");
        ORE_TUFF = FeatureUtils.createKey("ore_tuff");
        ORE_COAL = FeatureUtils.createKey("ore_coal");
        ORE_COAL_BURIED = FeatureUtils.createKey("ore_coal_buried");
        ORE_IRON = FeatureUtils.createKey("ore_iron");
        ORE_IRON_SMALL = FeatureUtils.createKey("ore_iron_small");
        ORE_GOLD = FeatureUtils.createKey("ore_gold");
        ORE_GOLD_BURIED = FeatureUtils.createKey("ore_gold_buried");
        ORE_REDSTONE = FeatureUtils.createKey("ore_redstone");
        ORE_DIAMOND_SMALL = FeatureUtils.createKey("ore_diamond_small");
        ORE_DIAMOND_MEDIUM = FeatureUtils.createKey("ore_diamond_medium");
        ORE_DIAMOND_LARGE = FeatureUtils.createKey("ore_diamond_large");
        ORE_DIAMOND_BURIED = FeatureUtils.createKey("ore_diamond_buried");
        ORE_LAPIS = FeatureUtils.createKey("ore_lapis");
        ORE_LAPIS_BURIED = FeatureUtils.createKey("ore_lapis_buried");
        ORE_INFESTED = FeatureUtils.createKey("ore_infested");
        ORE_EMERALD = FeatureUtils.createKey("ore_emerald");
        ORE_ANCIENT_DEBRIS_LARGE = FeatureUtils.createKey("ore_ancient_debris_large");
        ORE_ANCIENT_DEBRIS_SMALL = FeatureUtils.createKey("ore_ancient_debris_small");
        ORE_COPPPER_SMALL = FeatureUtils.createKey("ore_copper_small");
        ORE_COPPER_LARGE = FeatureUtils.createKey("ore_copper_large");
        ORE_CLAY = FeatureUtils.createKey("ore_clay");
    }
}
