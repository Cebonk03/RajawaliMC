// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.featuresize;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public class FeatureSizeType<P extends FeatureSize>
{
    public static final FeatureSizeType<TwoLayersFeatureSize> TWO_LAYERS_FEATURE_SIZE;
    public static final FeatureSizeType<ThreeLayersFeatureSize> THREE_LAYERS_FEATURE_SIZE;
    private final MapCodec<P> codec;
    
    private static <P extends FeatureSize> FeatureSizeType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.FEATURE_SIZE_TYPE, name, new FeatureSizeType<P>(codec));
    }
    
    private FeatureSizeType(final MapCodec<P> codec) {
        this.codec = codec;
    }
    
    public MapCodec<P> codec() {
        return this.codec;
    }
    
    static {
        TWO_LAYERS_FEATURE_SIZE = register("two_layers_feature_size", TwoLayersFeatureSize.CODEC);
        THREE_LAYERS_FEATURE_SIZE = register("three_layers_feature_size", ThreeLayersFeatureSize.CODEC);
    }
}
