// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public abstract class IntProvider
{
    private static final Codec<Either<Integer, IntProvider>> CONSTANT_OR_DISPATCH_CODEC;
    public static final Codec<IntProvider> CODEC;
    public static final Codec<IntProvider> NON_NEGATIVE_CODEC;
    public static final Codec<IntProvider> POSITIVE_CODEC;
    
    public static Codec<IntProvider> codec(final int minInclusive, final int maxInclusive) {
        return validateCodec(minInclusive, maxInclusive, IntProvider.CODEC);
    }
    
    public static <T extends IntProvider> Codec<T> validateCodec(final int min, final int max, final Codec<T> codec) {
        return codec.validate(intProvider -> validate(min, max, intProvider));
    }
    
    private static <T extends IntProvider> DataResult<T> validate(final int min, final int max, final T provider) {
        if (provider.getMinValue() < min) {
            return DataResult.error(() -> "Value provider too low: " + min + " [" + provider.getMinValue() + "-" + provider.getMaxValue());
        }
        return (provider.getMaxValue() > max) ? DataResult.error(() -> "Value provider too high: " + max + " [" + provider.getMinValue() + "-" + provider.getMaxValue()) : DataResult.success(provider);
    }
    
    public abstract int sample(final RandomSource p0);
    
    public abstract int getMinValue();
    
    public abstract int getMaxValue();
    
    public abstract IntProviderType<?> getType();
    
    static {
        CONSTANT_OR_DISPATCH_CODEC = Codec.either(Codec.INT, BuiltInRegistries.INT_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super IntProvider, ? extends IntProviderType<?>>)IntProvider::getType, (Function<? super IntProviderType<?>, ? extends MapCodec<? extends IntProvider>>)IntProviderType::codec));
        CODEC = IntProvider.CONSTANT_OR_DISPATCH_CODEC.xmap(either -> either.map(ConstantInt::of, intProvider -> intProvider), intProvider -> (intProvider.getType() == IntProviderType.CONSTANT) ? Either.left(((ConstantInt)intProvider).getValue()) : Either.right(intProvider));
        NON_NEGATIVE_CODEC = codec(0, Integer.MAX_VALUE);
        POSITIVE_CODEC = codec(1, Integer.MAX_VALUE);
    }
}
