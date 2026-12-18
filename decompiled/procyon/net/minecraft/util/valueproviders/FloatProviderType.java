// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface FloatProviderType<P extends FloatProvider>
{
    public static final FloatProviderType<ConstantFloat> CONSTANT = register("constant", ConstantFloat.CODEC);
    public static final FloatProviderType<UniformFloat> UNIFORM = register("uniform", UniformFloat.CODEC);
    public static final FloatProviderType<ClampedNormalFloat> CLAMPED_NORMAL = register("clamped_normal", ClampedNormalFloat.CODEC);
    public static final FloatProviderType<TrapezoidFloat> TRAPEZOID = register("trapezoid", TrapezoidFloat.CODEC);
    
    MapCodec<P> codec();
    
    default <P extends FloatProvider> FloatProviderType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.FLOAT_PROVIDER_TYPE, name, () -> codec);
    }
}
