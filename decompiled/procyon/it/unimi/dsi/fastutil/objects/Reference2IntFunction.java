// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.doubles.Double2IntFunction;
import it.unimi.dsi.fastutil.doubles.Double2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2IntFunction;
import it.unimi.dsi.fastutil.floats.Float2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2IntFunction;
import it.unimi.dsi.fastutil.chars.Char2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2CharFunction;
import it.unimi.dsi.fastutil.longs.Long2IntFunction;
import it.unimi.dsi.fastutil.longs.Long2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2LongFunction;
import it.unimi.dsi.fastutil.ints.Int2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2ShortFunction;
import it.unimi.dsi.fastutil.bytes.Byte2IntFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ReferenceFunction;
import it.unimi.dsi.fastutil.ints.Int2ByteFunction;
import java.util.function.ToIntFunction;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Reference2IntFunction<K> extends Function<K, Integer>, ToIntFunction<K>
{
    default int applyAsInt(final K operand) {
        return this.getInt(operand);
    }
    
    default int put(final K key, final int value) {
        throw new UnsupportedOperationException();
    }
    
    int getInt(final Object p0);
    
    default int getOrDefault(final Object key, final int defaultValue) {
        final int v;
        return ((v = this.getInt(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default int removeInt(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default Integer put(final K key, final Integer value) {
        final K k = key;
        final boolean containsKey = this.containsKey(k);
        final int v = this.put(k, (int)value);
        return containsKey ? Integer.valueOf(v) : null;
    }
    
    @Deprecated
    default Integer get(final Object key) {
        final Object k = key;
        final int v;
        return ((v = this.getInt(k)) != this.defaultReturnValue() || this.containsKey(k)) ? Integer.valueOf(v) : null;
    }
    
    @Deprecated
    default Integer getOrDefault(final Object key, final Integer defaultValue) {
        final Object k = key;
        final int v = this.getInt(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? Integer.valueOf(v) : defaultValue;
    }
    
    @Deprecated
    default Integer remove(final Object key) {
        final Object k = key;
        return this.containsKey(k) ? Integer.valueOf(this.removeInt(k)) : null;
    }
    
    default void defaultReturnValue(final int rv) {
        throw new UnsupportedOperationException();
    }
    
    default int defaultReturnValue() {
        return 0;
    }
    
    @Deprecated
    default <T> java.util.function.Function<K, T> andThen(final java.util.function.Function<? super Integer, ? extends T> after) {
        return super.andThen((java.util.function.Function<? super Object, ? extends T>)after);
    }
    
    default Reference2ByteFunction<K> andThenByte(final Int2ByteFunction after) {
        return (Reference2ByteFunction<K>)(k -> after.get(this.getInt(k)));
    }
    
    default Byte2IntFunction composeByte(final Byte2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2ShortFunction<K> andThenShort(final Int2ShortFunction after) {
        return (Reference2ShortFunction<K>)(k -> after.get(this.getInt(k)));
    }
    
    default Short2IntFunction composeShort(final Short2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2IntFunction<K> andThenInt(final Int2IntFunction after) {
        return k -> after.get(this.getInt(k));
    }
    
    default Int2IntFunction composeInt(final Int2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2LongFunction<K> andThenLong(final Int2LongFunction after) {
        return k -> after.get(this.getInt(k));
    }
    
    default Long2IntFunction composeLong(final Long2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2CharFunction<K> andThenChar(final Int2CharFunction after) {
        return (Reference2CharFunction<K>)(k -> after.get(this.getInt(k)));
    }
    
    default Char2IntFunction composeChar(final Char2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2FloatFunction<K> andThenFloat(final Int2FloatFunction after) {
        return (Reference2FloatFunction<K>)(k -> after.get(this.getInt(k)));
    }
    
    default Float2IntFunction composeFloat(final Float2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default Reference2DoubleFunction<K> andThenDouble(final Int2DoubleFunction after) {
        return (Reference2DoubleFunction<K>)(k -> after.get(this.getInt(k)));
    }
    
    default Double2IntFunction composeDouble(final Double2ReferenceFunction<K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default <T> Reference2ObjectFunction<K, T> andThenObject(final Int2ObjectFunction<? extends T> after) {
        return (Reference2ObjectFunction<K, T>)(k -> after.get(this.getInt(k)));
    }
    
    default <T> Object2IntFunction<T> composeObject(final Object2ReferenceFunction<? super T, ? extends K> before) {
        return k -> this.getInt(before.get(k));
    }
    
    default <T> Reference2ReferenceFunction<K, T> andThenReference(final Int2ReferenceFunction<? extends T> after) {
        return (Reference2ReferenceFunction<K, T>)(k -> after.get(this.getInt(k)));
    }
    
    default <T> Reference2IntFunction<T> composeReference(final Reference2ReferenceFunction<? super T, ? extends K> before) {
        return k -> this.getInt(before.get(k));
    }
}
