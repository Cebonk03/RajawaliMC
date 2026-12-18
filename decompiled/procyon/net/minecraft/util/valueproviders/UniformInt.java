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

public class UniformInt extends IntProvider
{
    public static final MapCodec<UniformInt> CODEC;
    private final int minInclusive;
    private final int maxInclusive;
    
    private UniformInt(final int minInclusive, final int maxInclusive) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    public static UniformInt of(final int minInclusive, final int maxInclusive) {
        return new UniformInt(minInclusive, maxInclusive);
    }
    
    @Override
    public int sample(final RandomSource random) {
        return Mth.randomBetweenInclusive(random, this.minInclusive, this.maxInclusive);
    }
    
    @Override
    public int getMinValue() {
        return this.minInclusive;
    }
    
    @Override
    public int getMaxValue() {
        return this.maxInclusive;
    }
    
    @Override
    public IntProviderType<?> getType() {
        return IntProviderType.UNIFORM;
    }
    
    @Override
    public String toString() {
        return "[" + this.minInclusive + "-" + this.maxInclusive;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("min_inclusive").forGetter(uniformInt -> uniformInt.minInclusive), Codec.INT.fieldOf("max_inclusive").forGetter(uniformInt -> uniformInt.maxInclusive)).apply(instance, UniformInt::new)).validate(uniformInt -> (uniformInt.maxInclusive < uniformInt.minInclusive) ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + uniformInt.minInclusive + ", max_inclusive: " + uniformInt.maxInclusive) : DataResult.success(uniformInt));
    }
}
