// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.Set;
import java.util.function.LongBinaryOperator;
import java.util.function.BiFunction;
import java.util.Objects;
import java.util.function.ToLongFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.longs.LongCollection;
import java.util.Map;

public interface Object2LongMap<K> extends Object2LongFunction<K>, Map<K, Long>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final long p0);
    
    long defaultReturnValue();
    
    ObjectSet<Object2LongMap.Entry<K>> object2LongEntrySet();
    
    @Deprecated
    default ObjectSet<Entry<K, Long>> entrySet() {
        return (ObjectSet<Entry<K, Long>>)this.object2LongEntrySet();
    }
    
    @Deprecated
    default Long put(final K key, final Long value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default Long get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default Long remove(final Object key) {
        return super.remove(key);
    }
    
    ObjectSet<K> keySet();
    
    LongCollection values();
    
    boolean containsKey(final Object p0);
    
    boolean containsValue(final long p0);
    
    @Deprecated
    default boolean containsValue(final Object value) {
        return value != null && this.containsValue((long)value);
    }
    
    default void forEach(final ObjectLongBiConsumer<? super K> consumer) {
        final ObjectSet<Object2LongMap.Entry<K>> entrySet = this.object2LongEntrySet();
        final Consumer<Object2LongMap.Entry<K>> wrappingConsumer = entry -> consumer.accept(entry.getKey(), entry.getLongValue());
        if (entrySet instanceof Object2LongMap.FastEntrySet) {
            ((Object2LongMap.FastEntrySet)entrySet).fastForEach((Consumer)wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super K, ? super Long> action) {
        super.forEach(action);
    }
    
    default long getOrDefault(final Object key, final long defaultValue) {
        final long v;
        return ((v = this.getLong(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default Long getOrDefault(final Object key, final Long defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default long putIfAbsent(final K key, final long value) {
        final long v = this.getLong(key);
        final long drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final Object key, final long value) {
        final long curValue = this.getLong(key);
        if (curValue != value || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.removeLong(key);
        return true;
    }
    
    default boolean replace(final K key, final long oldValue, final long newValue) {
        final long curValue = this.getLong(key);
        if (curValue != oldValue || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default long replace(final K key, final long value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default long computeIfAbsent(final K key, final ToLongFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final long v = this.getLong(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final long newValue = mappingFunction.applyAsLong(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default long computeLongIfAbsent(final K key, final ToLongFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default long computeIfAbsent(final K key, final Object2LongFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final long v = this.getLong(key);
        final long drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final long newValue = mappingFunction.getLong(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default long computeLongIfAbsentPartial(final K key, final Object2LongFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default long computeLongIfPresent(final K key, final BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final long oldValue = this.getLong(key);
        final long drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final Long newValue = (Long)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.removeLong(key);
            return drv;
        }
        final long newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default long computeLong(final K key, final BiFunction<? super K, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final long oldValue = this.getLong(key);
        final long drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final Long newValue = (Long)remappingFunction.apply(key, contained ? Long.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) {
                this.removeLong(key);
            }
            return drv;
        }
        final long newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default long merge(final K key, final long value, final BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final long oldValue = this.getLong(key);
        final long drv = this.defaultReturnValue();
        long newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final Long mergedValue = (Long)remappingFunction.apply(oldValue, value);
            if (mergedValue == null) {
                this.removeLong(key);
                return drv;
            }
            newValue = mergedValue;
        }
        else {
            newValue = value;
        }
        this.put(key, newValue);
        return newValue;
    }
    
    default long mergeLong(final K key, final long value, final LongBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final long oldValue = this.getLong(key);
        final long drv = this.defaultReturnValue();
        final long newValue = (oldValue != drv || this.containsKey(key)) ? remappingFunction.applyAsLong(oldValue, value) : value;
        this.put(key, newValue);
        return newValue;
    }
    
    default long mergeLong(final K key, final long value, final it.unimi.dsi.fastutil.longs.LongBinaryOperator remappingFunction) {
        return this.mergeLong(key, value, (LongBinaryOperator)remappingFunction);
    }
    
    @Deprecated
    default long mergeLong(final K key, final long value, final BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(key, value, remappingFunction);
    }
    
    @Deprecated
    default Long putIfAbsent(final K key, final Long value) {
        return super.putIfAbsent(key, value);
    }
    
    @Deprecated
    default boolean remove(final Object key, final Object value) {
        return super.remove(key, value);
    }
    
    @Deprecated
    default boolean replace(final K key, final Long oldValue, final Long newValue) {
        return super.replace(key, oldValue, newValue);
    }
    
    @Deprecated
    default Long replace(final K key, final Long value) {
        return super.replace(key, value);
    }
    
    @Deprecated
    default Long merge(final K key, final Long value, final BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return super.merge(key, value, remappingFunction);
    }
    
    @SafeVarargs
    default <K> Object2LongMap<K> ofEntries(final Object2LongMap.Entry<K>... entries) {
        if (entries.length == 0) {
            return (Object2LongMap<K>)Object2LongMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Object2LongMaps.singleton(entries[0].getKey(), entries[0].getLongValue());
        }
        if (entries.length <= 8) {
            final K[] keys = (K[])new Object[entries.length];
            final long[] vals = new long[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Object2LongMap.Entry<K> entry = entries[i];
                keys[i] = (K)entry.getKey();
                for (int j = 0; j < i; ++j) {
                    if (Objects.equals(keys[j], keys[i])) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getLongValue();
            }
            return Object2LongMaps.unmodifiable((Object2LongMap)new Object2LongArrayMap((Object[])keys, vals, entries.length));
        }
        final Object2LongMap<K> newMap = (Object2LongMap<K>)new Object2LongOpenHashMap(entries.length, 0.75f);
        for (final Object2LongMap.Entry<K> entry2 : entries) {
            if (newMap.put((K)entry2.getKey(), entry2.getLongValue()) != 0L) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getKey());
            }
        }
        return Object2LongMaps.unmodifiable((Object2LongMap)newMap);
    }
    
    default <K> Object2LongMap.Entry<K> entry(final K key, final long value) {
        return (Object2LongMap.Entry<K>)new AbstractObject2LongMap.BasicEntry((Object)key, value);
    }
}
