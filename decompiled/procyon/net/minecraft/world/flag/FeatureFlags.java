// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.flag;

import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.Codec;

public class FeatureFlags
{
    public static final FeatureFlag VANILLA;
    public static final FeatureFlag TRADE_REBALANCE;
    public static final FeatureFlag REDSTONE_EXPERIMENTS;
    public static final FeatureFlag MINECART_IMPROVEMENTS;
    public static final FeatureFlagRegistry REGISTRY;
    public static final Codec<FeatureFlagSet> CODEC;
    public static final FeatureFlagSet VANILLA_SET;
    public static final FeatureFlagSet DEFAULT_FLAGS;
    
    public static String printMissingFlags(final FeatureFlagSet enabledFeatures, final FeatureFlagSet requestedFeatures) {
        return printMissingFlags(FeatureFlags.REGISTRY, enabledFeatures, requestedFeatures);
    }
    
    public static String printMissingFlags(final FeatureFlagRegistry registry, final FeatureFlagSet enabledFeatures, final FeatureFlagSet requestedFeatures) {
        final Set<Identifier> set = registry.toNames(requestedFeatures);
        final Set<Identifier> set2 = registry.toNames(enabledFeatures);
        return set.stream().filter(requestFeature -> !set1.contains(requestFeature)).map((Function<? super Object, ?>)Identifier::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
    }
    
    public static boolean isExperimental(final FeatureFlagSet set) {
        return !set.isSubsetOf(FeatureFlags.VANILLA_SET);
    }
    
    static {
        final FeatureFlagRegistry.Builder builder = new FeatureFlagRegistry.Builder("main");
        VANILLA = builder.createVanilla("vanilla");
        TRADE_REBALANCE = builder.createVanilla("trade_rebalance");
        REDSTONE_EXPERIMENTS = builder.createVanilla("redstone_experiments");
        MINECART_IMPROVEMENTS = builder.createVanilla("minecart_improvements");
        REGISTRY = builder.build();
        CODEC = FeatureFlags.REGISTRY.codec();
        VANILLA_SET = FeatureFlagSet.of(FeatureFlags.VANILLA);
        DEFAULT_FLAGS = FeatureFlags.VANILLA_SET;
    }
}
