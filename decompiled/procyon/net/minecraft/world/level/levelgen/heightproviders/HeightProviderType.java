// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface HeightProviderType<P extends HeightProvider>
{
    public static final HeightProviderType<ConstantHeight> CONSTANT = register("constant", ConstantHeight.CODEC);
    public static final HeightProviderType<UniformHeight> UNIFORM = register("uniform", UniformHeight.CODEC);
    public static final HeightProviderType<BiasedToBottomHeight> BIASED_TO_BOTTOM = register("biased_to_bottom", BiasedToBottomHeight.CODEC);
    public static final HeightProviderType<VeryBiasedToBottomHeight> VERY_BIASED_TO_BOTTOM = register("very_biased_to_bottom", VeryBiasedToBottomHeight.CODEC);
    public static final HeightProviderType<TrapezoidHeight> TRAPEZOID = register("trapezoid", TrapezoidHeight.CODEC);
    public static final HeightProviderType<WeightedListHeight> WEIGHTED_LIST = register("weighted_list", WeightedListHeight.CODEC);
    
    MapCodec<P> codec();
    
    default <P extends HeightProvider> HeightProviderType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.HEIGHT_PROVIDER_TYPE, name, () -> codec);
    }
}
