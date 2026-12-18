// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class UniformFloat extends FloatProvider
{
    public static final MapCodec<UniformFloat> CODEC;
    private final float minInclusive;
    private final float maxExclusive;
    
    private UniformFloat(final float minInclusive, final float maxExclusive) {
        this.minInclusive = minInclusive;
        this.maxExclusive = maxExclusive;
    }
    
    public static UniformFloat of(final float minInclusive, final float maxExclusive) {
        if (maxExclusive <= minInclusive) {
            throw new IllegalArgumentException("Max must exceed min");
        }
        return new UniformFloat(minInclusive, maxExclusive);
    }
    
    @Override
    public float sample(final RandomSource random) {
        return Mth.randomBetween(random, this.minInclusive, this.maxExclusive);
    }
    
    @Override
    public float getMinValue() {
        return this.minInclusive;
    }
    
    @Override
    public float getMaxValue() {
        return this.maxExclusive;
    }
    
    @Override
    public FloatProviderType<?> getType() {
        return FloatProviderType.UNIFORM;
    }
    
    @Override
    public String toString() {
        return "[" + this.minInclusive + "-" + this.maxExclusive;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("min_inclusive").forGetter(uniformFloat -> uniformFloat.minInclusive), Codec.FLOAT.fieldOf("max_exclusive").forGetter(uniformFloat -> uniformFloat.maxExclusive)).apply(instance, UniformFloat::new)).validate(uniformFloat -> (uniformFloat.maxExclusive <= uniformFloat.minInclusive) ? DataResult.error(() -> "Max must be larger than min, min_inclusive: " + uniformFloat.minInclusive + ", max_exclusive: " + uniformFloat.maxExclusive) : DataResult.success(uniformFloat));
    }
}
