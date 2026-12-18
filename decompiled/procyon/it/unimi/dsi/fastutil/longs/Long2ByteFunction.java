// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.Reference2ByteFunction;
import it.unimi.dsi.fastutil.objects.Reference2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ReferenceFunction;
import it.unimi.dsi.fastutil.objects.Object2ByteFunction;
import it.unimi.dsi.fastutil.objects.Object2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectFunction;
import it.unimi.dsi.fastutil.doubles.Double2ByteFunction;
import it.unimi.dsi.fastutil.doubles.Double2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2ByteFunction;
import it.unimi.dsi.fastutil.floats.Float2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2ByteFunction;
import it.unimi.dsi.fastutil.chars.Char2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2CharFunction;
import it.unimi.dsi.fastutil.ints.Int2ByteFunction;
import it.unimi.dsi.fastutil.ints.Int2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2ByteFunction;
import it.unimi.dsi.fastutil.shorts.Short2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ShortFunction;
import it.unimi.dsi.fastutil.bytes.Byte2LongFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ByteFunction;
import java.util.function.LongToIntFunction;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Long2ByteFunction extends Function<Long, Byte>, LongToIntFunction
{
    default int applyAsInt(final long operand) {
        return this.get(operand);
    }
    
    default byte put(final long key, final byte value) {
        throw new UnsupportedOperationException();
    }
    
    byte get(final long p0);
    
    default byte getOrDefault(final long key, final byte defaultValue) {
        final byte v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default byte remove(final long key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default Byte put(final Long key, final Byte value) {
        final long k = key;
        final boolean containsKey = this.containsKey(k);
        final byte v = this.put(k, (byte)value);
        return containsKey ? Byte.valueOf(v) : null;
    }
    
    @Deprecated
    default Byte get(final Object key) {
        if (key == null) {
            return null;
        }
        final long k = (long)key;
        final byte v;
        return ((v = this.get(k)) != this.defaultReturnValue() || this.containsKey(k)) ? Byte.valueOf(v) : null;
    }
    
    @Deprecated
    default Byte getOrDefault(final Object key, final Byte defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final long k = (long)key;
        final byte v = this.get(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? Byte.valueOf(v) : defaultValue;
    }
    
    @Deprecated
    default Byte remove(final Object key) {
        if (key == null) {
            return null;
        }
        final long k = (long)key;
        return this.containsKey(k) ? Byte.valueOf(this.remove(k)) : null;
    }
    
    default boolean containsKey(final long key) {
        return true;
    }
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return key != null && this.containsKey((long)key);
    }
    
    default void defaultReturnValue(final byte rv) {
        throw new UnsupportedOperationException();
    }
    
    default byte defaultReturnValue() {
        return 0;
    }
    
    @Deprecated
    default <T> java.util.function.Function<T, Byte> compose(final java.util.function.Function<? super T, ? extends Long> before) {
        return super.compose((java.util.function.Function<? super T, ?>)before);
    }
    
    @Deprecated
    default <T> java.util.function.Function<Long, T> andThen(final java.util.function.Function<? super Byte, ? extends T> after) {
        return super.andThen((java.util.function.Function<? super Object, ? extends T>)after);
    }
    
    default Long2ByteFunction andThenByte(final Byte2ByteFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Byte2ByteFunction composeByte(final Byte2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2ShortFunction andThenShort(final Byte2ShortFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Short2ByteFunction composeShort(final Short2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2IntFunction andThenInt(final Byte2IntFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Int2ByteFunction composeInt(final Int2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2LongFunction andThenLong(final Byte2LongFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Long2ByteFunction composeLong(final Long2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2CharFunction andThenChar(final Byte2CharFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Char2ByteFunction composeChar(final Char2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2FloatFunction andThenFloat(final Byte2FloatFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Float2ByteFunction composeFloat(final Float2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default Long2DoubleFunction andThenDouble(final Byte2DoubleFunction after) {
        return k -> after.get(this.get(k));
    }
    
    default Double2ByteFunction composeDouble(final Double2LongFunction before) {
        return k -> this.get(before.get(k));
    }
    
    default <T> Long2ObjectFunction<T> andThenObject(final Byte2ObjectFunction<? extends T> after) {
        return (Long2ObjectFunction<T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Object2ByteFunction<T> composeObject(final Object2LongFunction<? super T> before) {
        return k -> this.get(before.getLong(k));
    }
    
    default <T> Long2ReferenceFunction<T> andThenReference(final Byte2ReferenceFunction<? extends T> after) {
        return (Long2ReferenceFunction<T>)(k -> after.get(this.get(k)));
    }
    
    default <T> Reference2ByteFunction<T> composeReference(final Reference2LongFunction<? super T> before) {
        return (Reference2ByteFunction<T>)(k -> this.get(before.getLong(k)));
    }
}
