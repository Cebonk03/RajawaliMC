// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public abstract class FloatProvider implements SampledFloat
{
    private static final Codec<Either<Float, FloatProvider>> CONSTANT_OR_DISPATCH_CODEC;
    public static final Codec<FloatProvider> CODEC;
    
    public static Codec<FloatProvider> codec(final float minInclusive, final float maxInclusive) {
        return FloatProvider.CODEC.validate(floatProvider -> {
            if (floatProvider.getMinValue() < minInclusive) {
                return DataResult.error(() -> "Value provider too low: " + minInclusive + " [" + floatProvider.getMinValue() + "-" + floatProvider.getMaxValue());
            }
            else {
                return (DataResult<Object>)((floatProvider.getMaxValue() > maxInclusive) ? DataResult.error(() -> "Value provider too high: " + maxInclusive + " [" + floatProvider.getMinValue() + "-" + floatProvider.getMaxValue()) : DataResult.success(floatProvider));
            }
        });
    }
    
    public abstract float getMinValue();
    
    public abstract float getMaxValue();
    
    public abstract FloatProviderType<?> getType();
    
    static {
        CONSTANT_OR_DISPATCH_CODEC = Codec.either(Codec.FLOAT, BuiltInRegistries.FLOAT_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super FloatProvider, ? extends FloatProviderType<?>>)FloatProvider::getType, (Function<? super FloatProviderType<?>, ? extends MapCodec<? extends FloatProvider>>)FloatProviderType::codec));
        CODEC = FloatProvider.CONSTANT_OR_DISPATCH_CODEC.xmap(either -> either.map(ConstantFloat::of, floatProvider -> floatProvider), floatProvider -> (floatProvider.getType() == FloatProviderType.CONSTANT) ? Either.left(((ConstantFloat)floatProvider).getValue()) : Either.right(floatProvider));
    }
}
