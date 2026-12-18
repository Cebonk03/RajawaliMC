// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface IntProviderType<P extends IntProvider>
{
    public static final IntProviderType<ConstantInt> CONSTANT = register("constant", ConstantInt.CODEC);
    public static final IntProviderType<UniformInt> UNIFORM = register("uniform", UniformInt.CODEC);
    public static final IntProviderType<BiasedToBottomInt> BIASED_TO_BOTTOM = register("biased_to_bottom", BiasedToBottomInt.CODEC);
    public static final IntProviderType<ClampedInt> CLAMPED = register("clamped", ClampedInt.CODEC);
    public static final IntProviderType<WeightedListInt> WEIGHTED_LIST = register("weighted_list", WeightedListInt.CODEC);
    public static final IntProviderType<ClampedNormalInt> CLAMPED_NORMAL = register("clamped_normal", ClampedNormalInt.CODEC);
    
    MapCodec<P> codec();
    
    default <P extends IntProvider> IntProviderType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.INT_PROVIDER_TYPE, name, () -> codec);
    }
}
