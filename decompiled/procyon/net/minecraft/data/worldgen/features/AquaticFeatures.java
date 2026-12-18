// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class AquaticFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEAGRASS_SHORT;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEAGRASS_SLIGHTLY_LESS_SHORT;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEAGRASS_MID;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEAGRASS_TALL;
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEA_PICKLE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> KELP;
    public static final ResourceKey<ConfiguredFeature<?, ?>> WARM_OCEAN_VEGETATION;
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context, AquaticFeatures.SEAGRASS_SHORT, Feature.SEAGRASS, new ProbabilityFeatureConfiguration(0.3f));
        FeatureUtils.register(context, AquaticFeatures.SEAGRASS_SLIGHTLY_LESS_SHORT, Feature.SEAGRASS, new ProbabilityFeatureConfiguration(0.4f));
        FeatureUtils.register(context, AquaticFeatures.SEAGRASS_MID, Feature.SEAGRASS, new ProbabilityFeatureConfiguration(0.6f));
        FeatureUtils.register(context, AquaticFeatures.SEAGRASS_TALL, Feature.SEAGRASS, new ProbabilityFeatureConfiguration(0.8f));
        FeatureUtils.register(context, AquaticFeatures.SEA_PICKLE, Feature.SEA_PICKLE, new CountConfiguration(20));
        FeatureUtils.register(context, AquaticFeatures.KELP, Feature.KELP);
        FeatureUtils.register(context, AquaticFeatures.WARM_OCEAN_VEGETATION, Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration((HolderSet<PlacedFeature>)HolderSet.direct(PlacementUtils.inlinePlaced(Feature.CORAL_TREE, FeatureConfiguration.NONE, new PlacementModifier[0]), PlacementUtils.inlinePlaced(Feature.CORAL_CLAW, FeatureConfiguration.NONE, new PlacementModifier[0]), PlacementUtils.inlinePlaced(Feature.CORAL_MUSHROOM, FeatureConfiguration.NONE, new PlacementModifier[0]))));
    }
    
    static {
        SEAGRASS_SHORT = FeatureUtils.createKey("seagrass_short");
        SEAGRASS_SLIGHTLY_LESS_SHORT = FeatureUtils.createKey("seagrass_slightly_less_short");
        SEAGRASS_MID = FeatureUtils.createKey("seagrass_mid");
        SEAGRASS_TALL = FeatureUtils.createKey("seagrass_tall");
        SEA_PICKLE = FeatureUtils.createKey("sea_pickle");
        KELP = FeatureUtils.createKey("kelp");
        WARM_OCEAN_VEGETATION = FeatureUtils.createKey("warm_ocean_vegetation");
    }
}
