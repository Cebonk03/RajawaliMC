// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import it.unimi.dsi.fastutil.objects.Reference2DoubleFunction;
import it.unimi.dsi.fastutil.objects.Object2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2DoubleFunction;
import it.unimi.dsi.fastutil.chars.Char2DoubleFunction;
import it.unimi.dsi.fastutil.longs.Long2DoubleFunction;
import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import it.unimi.dsi.fastutil.shorts.Short2DoubleFunction;
import it.unimi.dsi.fastutil.bytes.Byte2DoubleFunction;
import java.util.function.DoubleUnaryOperator;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Double2DoubleFunction extends Function<Double, Double>, DoubleUnaryOperator
{
    default double applyAsDouble(final double operand) {
        return this.get(operand);
    }
    
    default double put(final double key, final double value) {
        throw new UnsupportedOperationException();
    }
    
    double get(final double p0);
    
    default double getOrDefault(final double key, final double defaultValue) {
        final double v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default double remove(final double key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default Double put(final Double key, final Double value) {
        final double k = key;
        final boolean containsKey = this.containsKey(k);
        final double v = this.put(k, (double)value);
        return containsKey ? Double.valueOf(v) : null;
    }
    
    @Deprecated
    default Double get(final Object key) {
        if (key == null) {
            return null;
        }
        final double k = (double)key;
        final double v;
        return ((v = this.get(k)) != this.defaultReturnValue() || this.containsKey(k)) ? Double.valueOf(v) : null;
    }
    
    @Deprecated
    default Double getOrDefault(final Object key, final Double defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final double k = (double)key;
        final double v = this.get(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? Double.valueOf(v) : defaultValue;
    }
    
    @Deprecated
    default Double remove(final Object key) {
        if (key == null) {
            return null;
        }
        final double k = (double)key;
        return this.containsKey(k) ? Double.valueOf(this.remove(k)) : null;
    }
    
    default boolean containsKey(final double key) {
        return true;
    }
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return key != null && this.containsKey((double)key);
    }
    
    default void defaultReturnValue(final double rv) {
        throw new UnsupportedOperationException();
    }
    
    default double defaultReturnValue() {
        return 0.0;
    }
    
    default Double2DoubleFunction identity() {
        return k -> k;
    }
    
    @Deprecated
    default <T> java.util.function.Function<T, Double> compose(final java.util.function.Function<? super T, ? extends Double> before) {
        return super.compose((java.util.function.Function<? super T, ?>)before);
    }
    
    @Deprecated
    default <T> java.util.function.Function<Double, T> andThen(final java.util.function.Function<? super Double, ? extends T> after) {
        return super.andThen((java.util.function.Function<? super Object, ? extends T>)after);
    }
    
    default Double2ByteFunction andThenByte(final Double2ByteFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Byte2DoubleFunction composeByte(final Byte2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2ShortFunction andThenShort(final Double2ShortFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Short2DoubleFunction composeShort(final Short2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2IntFunction andThenInt(final Double2IntFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Int2DoubleFunction composeInt(final Int2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2LongFunction andThenLong(final Double2LongFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Long2DoubleFunction composeLong(final Long2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2CharFunction andThenChar(final Double2CharFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Char2DoubleFunction composeChar(final Char2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2FloatFunction andThenFloat(final Double2FloatFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Float2DoubleFunction composeFloat(final Float2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Double2DoubleFunction andThenDouble(final Double2DoubleFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Double2DoubleFunction composeDouble(final Double2DoubleFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default <T> Double2ObjectFunction<T> andThenObject(final Double2ObjectFunction<? extends T> after) {
        return (Double2ObjectFunction<T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Object2DoubleFunction<T> composeObject(final Object2DoubleFunction<? super T> before) {
        return k -> this.get(before.getDouble(k));
    }
    
    default <T> Double2ReferenceFunction<T> andThenReference(final Double2ReferenceFunction<? extends T> after) {
        return (Double2ReferenceFunction<T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Reference2DoubleFunction<T> composeReference(final Reference2DoubleFunction<? super T> before) {
        return (Reference2DoubleFunction<T>)(k -> this.get(before.getDouble(k)));
    }
}
