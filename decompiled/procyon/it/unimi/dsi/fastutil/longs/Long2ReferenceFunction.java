// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceFunction;
import it.unimi.dsi.fastutil.objects.Object2ReferenceFunction;
import it.unimi.dsi.fastutil.objects.Object2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2ObjectFunction;
import it.unimi.dsi.fastutil.doubles.Double2ReferenceFunction;
import it.unimi.dsi.fastutil.doubles.Double2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2ReferenceFunction;
import it.unimi.dsi.fastutil.floats.Float2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2ReferenceFunction;
import it.unimi.dsi.fastutil.chars.Char2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2CharFunction;
import it.unimi.dsi.fastutil.objects.Reference2LongFunction;
import it.unimi.dsi.fastutil.ints.Int2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2ReferenceFunction;
import it.unimi.dsi.fastutil.shorts.Short2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2ShortFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ReferenceFunction;
import it.unimi.dsi.fastutil.bytes.Byte2LongFunction;
import it.unimi.dsi.fastutil.objects.Reference2ByteFunction;
import java.util.function.LongFunction;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Long2ReferenceFunction<V> extends Function<Long, V>, LongFunction<V>
{
    default V apply(final long operand) {
        return this.get(operand);
    }
    
    default V put(final long key, final V value) {
        throw new UnsupportedOperationException();
    }
    
    V get(final long p0);
    
    default V getOrDefault(final long key, final V defaultValue) {
        final V v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default V remove(final long key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default V put(final Long key, final V value) {
        final long k = key;
        final boolean containsKey = this.containsKey(k);
        final V v = this.put(k, value);
        return containsKey ? v : null;
    }
    
    @Deprecated
    default V get(final Object key) {
        if (key == null) {
            return null;
        }
        final long k = (long)key;
        final V v;
        return ((v = this.get(k)) != this.defaultReturnValue() || this.containsKey(k)) ? v : null;
    }
    
    @Deprecated
    default V getOrDefault(final Object key, final V defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final long k = (long)key;
        final V v = this.get(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? v : defaultValue;
    }
    
    @Deprecated
    default V remove(final Object key) {
        if (key == null) {
            return null;
        }
        final long k = (long)key;
        return this.containsKey(k) ? this.remove(k) : null;
    }
    
    default boolean containsKey(final long key) {
        return true;
    }
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return key != null && this.containsKey((long)key);
    }
    
    default void defaultReturnValue(final V rv) {
        throw new UnsupportedOperationException();
    }
    
    default V defaultReturnValue() {
        return null;
    }
    
    @Deprecated
    default <T> java.util.function.Function<T, V> compose(final java.util.function.Function<? super T, ? extends Long> before) {
        return super.compose((java.util.function.Function<? super T, ?>)before);
    }
    
    default Long2ByteFunction andThenByte(final Reference2ByteFunction<V> after) {
        return k -> after.getByte(this.get(k));
    }
    
    default Byte2ReferenceFunction<V> composeByte(final Byte2LongFunction before) {
        return (Byte2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Long2ShortFunction andThenShort(final Reference2ShortFunction<V> after) {
        return k -> after.getShort(this.get(k));
    }
    
    default Short2ReferenceFunction<V> composeShort(final Short2LongFunction before) {
        return (Short2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Long2IntFunction andThenInt(final Reference2IntFunction<V> after) {
        return k -> after.getInt(this.get(k));
    }
    
    default Int2ReferenceFunction<V> composeInt(final Int2LongFunction before) {
        return (Int2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Long2LongFunction andThenLong(final Reference2LongFunction<V> after) {
        return k -> after.getLong(this.get(k));
    }
    
    default Long2ReferenceFunction<V> composeLong(final Long2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2CharFunction andThenChar(final Reference2CharFunction<V> after) {
        return k -> after.getChar(this.get(k));
    }
    
    default Char2ReferenceFunction<V> composeChar(final Char2LongFunction before) {
        return (Char2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Long2FloatFunction andThenFloat(final Reference2FloatFunction<V> after) {
        return k -> after.getFloat(this.get(k));
    }
    
    default Float2ReferenceFunction<V> composeFloat(final Float2LongFunction before) {
        return (Float2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Long2DoubleFunction andThenDouble(final Reference2DoubleFunction<V> after) {
        return k -> after.getDouble(this.get(k));
    }
    
    default Double2ReferenceFunction<V> composeDouble(final Double2LongFunction before) {
        return (Double2ReferenceFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default <T> Long2ObjectFunction<T> andThenObject(final Reference2ObjectFunction<? super V, ? extends T> after) {
        return (Long2ObjectFunction<T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Object2ReferenceFunction<T, V> composeObject(final Object2LongFunction<? super T> before) {
        return (Object2ReferenceFunction<T, V>)(k -> this.get(before.getLong(k)));
    }
    
    default <T> Long2ReferenceFunction<T> andThenReference(final Reference2ReferenceFunction<? super V, ? extends T> after) {
        return k -> after.get(this.get(k));
    }
    
    default <T> Reference2ReferenceFunction<T, V> composeReference(final Reference2LongFunction<? super T> before) {
        return (Reference2ReferenceFunction<T, V>)(k -> this.get(before.getLong(k)));
    }
}
