// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.booleans.Boolean2ReferenceFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2ObjectFunction;
import it.unimi.dsi.fastutil.doubles.Double2BooleanFunction;
import it.unimi.dsi.fastutil.doubles.Double2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2DoubleFunction;
import it.unimi.dsi.fastutil.floats.Float2BooleanFunction;
import it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2FloatFunction;
import it.unimi.dsi.fastutil.chars.Char2BooleanFunction;
import it.unimi.dsi.fastutil.chars.Char2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2CharFunction;
import it.unimi.dsi.fastutil.longs.Long2BooleanFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2LongFunction;
import it.unimi.dsi.fastutil.ints.Int2BooleanFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2IntFunction;
import it.unimi.dsi.fastutil.shorts.Short2BooleanFunction;
import it.unimi.dsi.fastutil.shorts.Short2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2ShortFunction;
import it.unimi.dsi.fastutil.bytes.Byte2BooleanFunction;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectFunction;
import it.unimi.dsi.fastutil.booleans.Boolean2ByteFunction;
import java.util.function.Predicate;
import it.unimi.dsi.fastutil.Function;

@FunctionalInterface
public interface Object2BooleanFunction<K> extends Function<K, Boolean>, Predicate<K>
{
    default boolean test(final K operand) {
        return this.getBoolean(operand);
    }
    
    default boolean put(final K key, final boolean value) {
        throw new UnsupportedOperationException();
    }
    
    boolean getBoolean(final Object p0);
    
    default boolean getOrDefault(final Object key, final boolean defaultValue) {
        final boolean v;
        return ((v = this.getBoolean(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default boolean removeBoolean(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    default Boolean put(final K key, final Boolean value) {
        final K k = key;
        final boolean containsKey = this.containsKey(k);
        final boolean v = this.put(k, (boolean)value);
        return containsKey ? Boolean.valueOf(v) : null;
    }
    
    @Deprecated
    default Boolean get(final Object key) {
        final Object k = key;
        final boolean v;
        return ((v = this.getBoolean(k)) != this.defaultReturnValue() || this.containsKey(k)) ? Boolean.valueOf(v) : null;
    }
    
    @Deprecated
    default Boolean getOrDefault(final Object key, final Boolean defaultValue) {
        final Object k = key;
        final boolean v = this.getBoolean(k);
        return (v != this.defaultReturnValue() || this.containsKey(k)) ? Boolean.valueOf(v) : defaultValue;
    }
    
    @Deprecated
    default Boolean remove(final Object key) {
        final Object k = key;
        return this.containsKey(k) ? Boolean.valueOf(this.removeBoolean(k)) : null;
    }
    
    default void defaultReturnValue(final boolean rv) {
        throw new UnsupportedOperationException();
    }
    
    default boolean defaultReturnValue() {
        return false;
    }
    
    @Deprecated
    default <T> java.util.function.Function<K, T> andThen(final java.util.function.Function<? super Boolean, ? extends T> after) {
        return super.andThen((java.util.function.Function<? super Object, ? extends T>)after);
    }
    
    default Object2ByteFunction<K> andThenByte(final Boolean2ByteFunction after) {
        return k -> after.get(this.getBoolean(k));
    }
    
    default Byte2BooleanFunction composeByte(final Byte2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2ShortFunction<K> andThenShort(final Boolean2ShortFunction after) {
        return (Object2ShortFunction<K>)(k -> after.get(this.getBoolean(k)));
    }
    
    default Short2BooleanFunction composeShort(final Short2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2IntFunction<K> andThenInt(final Boolean2IntFunction after) {
        return k -> after.get(this.getBoolean(k));
    }
    
    default Int2BooleanFunction composeInt(final Int2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2LongFunction<K> andThenLong(final Boolean2LongFunction after) {
        return k -> after.get(this.getBoolean(k));
    }
    
    default Long2BooleanFunction composeLong(final Long2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2CharFunction<K> andThenChar(final Boolean2CharFunction after) {
        return (Object2CharFunction<K>)(k -> after.get(this.getBoolean(k)));
    }
    
    default Char2BooleanFunction composeChar(final Char2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2FloatFunction<K> andThenFloat(final Boolean2FloatFunction after) {
        return k -> after.get(this.getBoolean(k));
    }
    
    default Float2BooleanFunction composeFloat(final Float2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default Object2DoubleFunction<K> andThenDouble(final Boolean2DoubleFunction after) {
        return k -> after.get(this.getBoolean(k));
    }
    
    default Double2BooleanFunction composeDouble(final Double2ObjectFunction<K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default <T> Object2ObjectFunction<K, T> andThenObject(final Boolean2ObjectFunction<? extends T> after) {
        return (Object2ObjectFunction<K, T>)(k -> after.get(this.getBoolean(k)));
    }
    
    default <T> Object2BooleanFunction<T> composeObject(final Object2ObjectFunction<? super T, ? extends K> before) {
        return k -> this.getBoolean(before.get(k));
    }
    
    default <T> Object2ReferenceFunction<K, T> andThenReference(final Boolean2ReferenceFunction<? extends T> after) {
        return (Object2ReferenceFunction<K, T>)(k -> after.get(this.getBoolean(k)));
    }
    
    default <T> Reference2BooleanFunction<T> composeReference(final Reference2ObjectFunction<? super T, ? extends K> before) {
        return (Reference2BooleanFunction<T>)(k -> this.getBoolean(before.get(k)));
    }
}
