// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen.features;

import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;

public class EndFeatures
{
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_PLATFORM;
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_SPIKE;
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_GATEWAY_RETURN;
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_GATEWAY_DELAYED;
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHORUS_PLANT;
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_ISLAND;
    
    public static void bootstrap(final BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context, EndFeatures.END_PLATFORM, Feature.END_PLATFORM);
        FeatureUtils.register(context, EndFeatures.END_SPIKE, Feature.END_SPIKE, new SpikeConfiguration(false, (List<SpikeFeature.EndSpike>)ImmutableList.of(), (BlockPos)null));
        FeatureUtils.register(context, EndFeatures.END_GATEWAY_RETURN, Feature.END_GATEWAY, EndGatewayConfiguration.knownExit(ServerLevel.END_SPAWN_POINT, true));
        FeatureUtils.register(context, EndFeatures.END_GATEWAY_DELAYED, Feature.END_GATEWAY, EndGatewayConfiguration.delayedExitSearch());
        FeatureUtils.register(context, EndFeatures.CHORUS_PLANT, Feature.CHORUS_PLANT);
        FeatureUtils.register(context, EndFeatures.END_ISLAND, Feature.END_ISLAND);
    }
    
    static {
        END_PLATFORM = FeatureUtils.createKey("end_platform");
        END_SPIKE = FeatureUtils.createKey("end_spike");
        END_GATEWAY_RETURN = FeatureUtils.createKey("end_gateway_return");
        END_GATEWAY_DELAYED = FeatureUtils.createKey("end_gateway_delayed");
        CHORUS_PLANT = FeatureUtils.createKey("chorus_plant");
        END_ISLAND = FeatureUtils.createKey("end_island");
    }
}
