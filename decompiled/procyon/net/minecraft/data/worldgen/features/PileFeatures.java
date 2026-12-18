// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.RotatedBlockProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class PileFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> PILE_HAY;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PILE_MELON;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PILE_SNOW;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PILE_ICE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> PILE_PUMPKIN;
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context, PileFeatures.PILE_HAY, Feature.BLOCK_PILE, new BlockPileConfiguration(new RotatedBlockProvider(Blocks.HAY_BLOCK)));
        FeatureUtils.register(context, PileFeatures.PILE_MELON, Feature.BLOCK_PILE, new BlockPileConfiguration(BlockStateProvider.simple(Blocks.MELON)));
        FeatureUtils.register(context, PileFeatures.PILE_SNOW, Feature.BLOCK_PILE, new BlockPileConfiguration(BlockStateProvider.simple(Blocks.SNOW)));
        FeatureUtils.register(context, PileFeatures.PILE_ICE, Feature.BLOCK_PILE, new BlockPileConfiguration(new WeightedStateProvider(WeightedList.builder().add(Blocks.BLUE_ICE.defaultBlockState(), 1).add(Blocks.PACKED_ICE.defaultBlockState(), 5))));
        FeatureUtils.register(context, PileFeatures.PILE_PUMPKIN, Feature.BLOCK_PILE, new BlockPileConfiguration(new WeightedStateProvider(WeightedList.builder().add(Blocks.PUMPKIN.defaultBlockState(), 19).add(Blocks.JACK_O_LANTERN.defaultBlockState(), 1))));
    }
    
    static {
        PILE_HAY = FeatureUtils.createKey("pile_hay");
        PILE_MELON = FeatureUtils.createKey("pile_melon");
        PILE_SNOW = FeatureUtils.createKey("pile_snow");
        PILE_ICE = FeatureUtils.createKey("pile_ice");
        PILE_PUMPKIN = FeatureUtils.createKey("pile_pumpkin");
    }
}
