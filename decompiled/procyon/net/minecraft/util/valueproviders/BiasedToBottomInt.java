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
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class BiasedToBottomInt extends IntProvider
{
    public static final MapCodec<BiasedToBottomInt> CODEC;
    private final int minInclusive;
    private final int maxInclusive;
    
    private BiasedToBottomInt(final int minInclusive, final int maxInclusive) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    public static BiasedToBottomInt of(final int minInclusive, final int maxInclusive) {
        return new BiasedToBottomInt(minInclusive, maxInclusive);
    }
    
    @Override
    public int sample(final RandomSource random) {
        return this.minInclusive + random.nextInt(random.nextInt(this.maxInclusive - this.minInclusive + 1) + 1);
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
        return IntProviderType.BIASED_TO_BOTTOM;
    }
    
    @Override
    public String toString() {
        return "[" + this.minInclusive + "-" + this.maxInclusive;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("min_inclusive").forGetter(biasedToBottomInt -> biasedToBottomInt.minInclusive), Codec.INT.fieldOf("max_inclusive").forGetter(biasedToBottomInt -> biasedToBottomInt.maxInclusive)).apply(instance, BiasedToBottomInt::new)).validate(biasedToBottomInt -> (biasedToBottomInt.maxInclusive < biasedToBottomInt.minInclusive) ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + biasedToBottomInt.minInclusive + ", max_inclusive: " + biasedToBottomInt.maxInclusive) : DataResult.success(biasedToBottomInt));
    }
}
