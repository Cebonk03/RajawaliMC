// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.doubles.Double2ObjectFunction;
import it.unimi.dsi.fastutil.doubles.Double2ReferenceFunction;
import it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2ReferenceFunction;
import it.unimi.dsi.fastutil.chars.Char2ObjectFunction;
import it.unimi.dsi.fastutil.chars.Char2ReferenceFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ReferenceFunction;
import it.unimi.dsi.fastutil.shorts.Short2ObjectFunction;
import it.unimi.dsi.fastutil.shorts.Short2ReferenceFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ReferenceFunction;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Reference2ObjectFunction<K, V> extends Function<K, V>
{
    default V put(final K key, final V value) {
        throw new UnsupportedOperationException();
    }
    
    V get(final Object p0);
    
    default V getOrDefault(final Object key, final V defaultValue) {
        final V v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default V remove(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    default void defaultReturnValue(final V rv) {
        throw new UnsupportedOperationException();
    }
    
    default V defaultReturnValue() {
        return null;
    }
    
    default Reference2ByteFunction<K> andThenByte(final Object2ByteFunction<V> after) {
        return (Reference2ByteFunction<K>)(k -> after.getByte(this.get(k)));
    }
    
    default Byte2ObjectFunction<V> composeByte(final Byte2ReferenceFunction<K> before) {
        return (Byte2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2ShortFunction<K> andThenShort(final Object2ShortFunction<V> after) {
        return (Reference2ShortFunction<K>)(k -> after.getShort(this.get(k)));
    }
    
    default Short2ObjectFunction<V> composeShort(final Short2ReferenceFunction<K> before) {
        return (Short2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2IntFunction<K> andThenInt(final Object2IntFunction<V> after) {
        return k -> after.getInt(this.get(k));
    }
    
    default Int2ObjectFunction<V> composeInt(final Int2ReferenceFunction<K> before) {
        return (Int2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2LongFunction<K> andThenLong(final Object2LongFunction<V> after) {
        return k -> after.getLong(this.get(k));
    }
    
    default Long2ObjectFunction<V> composeLong(final Long2ReferenceFunction<K> before) {
        return (Long2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2CharFunction<K> andThenChar(final Object2CharFunction<V> after) {
        return (Reference2CharFunction<K>)(k -> after.getChar(this.get(k)));
    }
    
    default Char2ObjectFunction<V> composeChar(final Char2ReferenceFunction<K> before) {
        return (Char2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2FloatFunction<K> andThenFloat(final Object2FloatFunction<V> after) {
        return (Reference2FloatFunction<K>)(k -> after.getFloat(this.get(k)));
    }
    
    default Float2ObjectFunction<V> composeFloat(final Float2ReferenceFunction<K> before) {
        return (Float2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default Reference2DoubleFunction<K> andThenDouble(final Object2DoubleFunction<V> after) {
        return (Reference2DoubleFunction<K>)(k -> after.getDouble(this.get(k)));
    }
    
    default Double2ObjectFunction<V> composeDouble(final Double2ReferenceFunction<K> before) {
        return (Double2ObjectFunction<V>)(k -> this.get(before.get(k)));
    }
    
    default <T> Reference2ObjectFunction<K, T> andThenObject(final Object2ObjectFunction<? super V, ? extends T> after) {
        return k -> after.get(this.get(k));
    }
    
    default <T> Object2ObjectFunction<T, V> composeObject(final Object2ReferenceFunction<? super T, ? extends K> before) {
        return (Object2ObjectFunction<T, V>)(k -> this.get(before.get(k)));
    }
    
    default <T> Reference2ReferenceFunction<K, T> andThenReference(final Object2ReferenceFunction<? super V, ? extends T> after) {
        return (Reference2ReferenceFunction<K, T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Reference2ObjectFunction<T, V> composeReference(final Reference2ReferenceFunction<? super T, ? extends K> before) {
        return k -> this.get(before.get(k));
    }
}
