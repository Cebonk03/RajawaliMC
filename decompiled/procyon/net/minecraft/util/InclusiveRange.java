// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;

record InclusiveRange<T extends Comparable<T>>(T minInclusive, T maxInclusive) {
    public static final Codec<InclusiveRange<Integer>> INT;
    
    public InclusiveRange {
        if (minInclusive.compareTo(maxInclusive) > 0) {
            throw new IllegalArgumentException("min_inclusive must be less than or equal to max_inclusive");
        }
    }
    
    public InclusiveRange(final T value) {
        this(value, value);
    }
    
    public static <T extends Comparable<T>> Codec<InclusiveRange<T>> codec(final Codec<T> codec) {
        return ExtraCodecs.intervalCodec((Codec<Comparable<T>>)codec, "min_inclusive", "max_inclusive", InclusiveRange::create, InclusiveRange::minInclusive, InclusiveRange::maxInclusive);
    }
    
    public static <T extends Comparable<T>> Codec<InclusiveRange<T>> codec(final Codec<T> codec, final T min, final T max) {
        return codec(codec).validate(value -> {
            if (value.minInclusive().compareTo(min) < 0) {
                return DataResult.error(() -> "Range limit too low, expected at least " + String.valueOf(min) + " [" + String.valueOf(value.minInclusive()) + "-" + String.valueOf(value.maxInclusive()));
            }
            else {
                return (DataResult<Object>)((value.maxInclusive().compareTo(max) > 0) ? DataResult.error(() -> "Range limit too high, expected at most " + String.valueOf(max) + " [" + String.valueOf(value.minInclusive()) + "-" + String.valueOf(value.maxInclusive())) : DataResult.success(value));
            }
        });
    }
    
    public static <T extends Comparable<T>> DataResult<InclusiveRange<T>> create(final T min, final T max) {
        return (min.compareTo(max) <= 0) ? DataResult.success(new InclusiveRange<T>(min, max)) : DataResult.error(() -> "min_inclusive must be less than or equal to max_inclusive");
    }
    
    public <S extends Comparable<S>> InclusiveRange<S> map(final Function<? super T, ? extends S> mapper) {
        return new InclusiveRange<S>((S)mapper.apply(this.minInclusive), (S)mapper.apply(this.maxInclusive));
    }
    
    public boolean isValueInRange(final T value) {
        return value.compareTo(this.minInclusive) >= 0 && value.compareTo(this.maxInclusive) <= 0;
    }
    
    public boolean contains(final InclusiveRange<T> value) {
        return value.minInclusive().compareTo(this.minInclusive) >= 0 && value.maxInclusive.compareTo(this.maxInclusive) <= 0;
    }
    
    @Override
    public String toString() {
        return "[" + String.valueOf(this.minInclusive) + ", " + String.valueOf(this.maxInclusive);
    }
    
    static {
        INT = codec(Codec.INT);
    }
}
