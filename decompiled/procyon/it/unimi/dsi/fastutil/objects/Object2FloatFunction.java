// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.floats.Float2ReferenceFunction;
import it.unimi.dsi.fastutil.doubles.Double2FloatFunction;
import it.unimi.dsi.fastutil.doubles.Double2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2CharFunction;
import it.unimi.dsi.fastutil.longs.Long2FloatFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2LongFunction;
import it.unimi.dsi.fastutil.ints.Int2FloatFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2FloatFunction;
import it.unimi.dsi.fastutil.shorts.Short2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2ShortFunction;
import it.unimi.dsi.fastutil.bytes.Byte2FloatFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectFunction;
import it.unimi.dsi.fastutil.floats.Float2ByteFunction;
import java.util.function.ToDoubleFunction;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Object2FloatFunction<K> extends Function<K, Float>, ToDoubleFunction<K>
{
    default double applyAsDouble(final K operand) {
        return this.getFloat(operand);
    }
    
    default float put(final K key, final float value) {
        throw new UnsupportedOperationException();
    }
    
    float getFloat(final Object p0);
    
    default float getOrDefault(final Object key, final float defaultValue) {
        final float v;
        return ((v = this.getFloat(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default float removeFloat(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default Float put(final K key, final Float value) {
        final K k = key;
        final boolean containsKey = this.containsKey(k);
        final float v = this.put(k, (float)value);
        return containsKey ? Float.valueOf(v) : null;
    }
    
    @Deprecated
    default Float get(final Object key) {
        final Object k = key;
        final float v;
        return ((v = this.getFloat(k)) != this.defaultReturnValue() || this.containsKey(k)) ? Float.valueOf(v) : null;
    }
    
    @Deprecated
    default Float getOrDefault(final Object key, final Float defaultValue) {
        final Object k = key;
        final float v = this.getFloat(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? Float.valueOf(v) : defaultValue;
    }
    
    @Deprecated
    default Float remove(final Object key) {
        final Object k = key;
        return this.containsKey(k) ? Float.valueOf(this.removeFloat(k)) : null;
    }
    
    default void defaultReturnValue(final float rv) {
        throw new UnsupportedOperationException();
    }
    
    default float defaultReturnValue() {
        return 0.0f;
    }
    
    @Deprecated
    default <T> java.util.function.Function<K, T> andThen(final java.util.function.Function<? super Float, ? extends T> after) {
        return super.andThen((java.util.function.Function<? super Object, ? extends T>)after);
    }
    
    default Object2ByteFunction<K> andThenByte(final Float2ByteFunction after) {
        return k -> after.get(this.getFloat(k));
    }
    
    default Byte2FloatFunction composeByte(final Byte2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2ShortFunction<K> andThenShort(final Float2ShortFunction after) {
        return (Object2ShortFunction<K>)(k -> after.get(this.getFloat(k)));
    }
    
    default Short2FloatFunction composeShort(final Short2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2IntFunction<K> andThenInt(final Float2IntFunction after) {
        return k -> after.get(this.getFloat(k));
    }
    
    default Int2FloatFunction composeInt(final Int2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2LongFunction<K> andThenLong(final Float2LongFunction after) {
        return k -> after.get(this.getFloat(k));
    }
    
    default Long2FloatFunction composeLong(final Long2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2CharFunction<K> andThenChar(final Float2CharFunction after) {
        return (Object2CharFunction<K>)(k -> after.get(this.getFloat(k)));
    }
    
    default Char2FloatFunction composeChar(final Char2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2FloatFunction<K> andThenFloat(final Float2FloatFunction after) {
        return k -> after.get(this.getFloat(k));
    }
    
    default Float2FloatFunction composeFloat(final Float2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default Object2DoubleFunction<K> andThenDouble(final Float2DoubleFunction after) {
        return k -> after.get(this.getFloat(k));
    }
    
    default Double2FloatFunction composeDouble(final Double2ObjectFunction<K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default <T> Object2ObjectFunction<K, T> andThenObject(final Float2ObjectFunction<? extends T> after) {
        return (Object2ObjectFunction<K, T>)(k -> after.get(this.getFloat(k)));
    }
    
    default <T> Object2FloatFunction<T> composeObject(final Object2ObjectFunction<? super T, ? extends K> before) {
        return k -> this.getFloat(before.get(k));
    }
    
    default <T> Object2ReferenceFunction<K, T> andThenReference(final Float2ReferenceFunction<? extends T> after) {
        return (Object2ReferenceFunction<K, T>)(k -> after.get(this.getFloat(k)));
    }
    
    default <T> Reference2FloatFunction<T> composeReference(final Reference2ObjectFunction<? super T, ? extends K> before) {
        return (Reference2FloatFunction<T>)(k -> this.getFloat(before.get(k)));
    }
}
