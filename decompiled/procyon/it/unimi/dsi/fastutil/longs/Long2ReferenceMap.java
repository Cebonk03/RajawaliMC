// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.Objects;
import java.util.function.LongFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.ReferenceCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;

public interface Long2ReferenceMap<V> extends Long2ReferenceFunction<V>, Map<Long, V>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final V p0);
    
    V defaultReturnValue();
    
    ObjectSet<Entry<V>> long2ReferenceEntrySet();
    
    @Deprecated
    default ObjectSet<Map.Entry<Long, V>> entrySet() {
        return (ObjectSet<Map.Entry<Long, V>>)this.long2ReferenceEntrySet();
    }
    
    @Deprecated
    default V put(final Long key, final V value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default V get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default V remove(final Object key) {
        return super.remove(key);
    }
    
    LongSet keySet();
    
    ReferenceCollection<V> values();
    
    boolean containsKey(final long p0);
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return super.containsKey(key);
    }
    
    default void forEach(final LongObjectBiConsumer<? super V> consumer) {
        final ObjectSet<Entry<V>> entrySet = this.long2ReferenceEntrySet();
        final Consumer<Entry<V>> wrappingConsumer = entry -> consumer.accept(entry.getLongKey(), entry.getValue());
        if (entrySet instanceof FastEntrySet) {
            ((FastEntrySet)entrySet).fastForEach(wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super Long, ? super V> action) {
        super.forEach(action);
    }
    
    default V getOrDefault(final long key, final V defaultValue) {
        final V v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default V getOrDefault(final Object key, final V defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default V putIfAbsent(final long key, final V value) {
        final V v = this.get(key);
        final V drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final long key, final Object value) {
        final V curValue = this.get(key);
        if (curValue != value || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.remove(key);
        return true;
    }
    
    default boolean replace(final long key, final V oldValue, final V newValue) {
        final V curValue = this.get(key);
        if (curValue != oldValue || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default V replace(final long key, final V value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default V computeIfAbsent(final long key, final LongFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final V v = this.get(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final V newValue = (V)mappingFunction.apply(key);
        this.put(key, newValue);
        return newValue;
    }
    
    default V computeIfAbsent(final long key, final Long2ReferenceFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final V v = this.get(key);
        final V drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final V newValue = (V)mappingFunction.get(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default V computeIfAbsentPartial(final long key, final Long2ReferenceFunction<? extends V> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default V computeIfPresent(final long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final V oldValue = this.get(key);
        final V drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final V newValue = (V)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.remove(key);
            return drv;
        }
        this.put(key, newValue);
        return newValue;
    }
    
    default V compute(final long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final V oldValue = this.get(key);
        final V drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final V newValue = (V)remappingFunction.apply(key, contained ? oldValue : null);
        if (newValue == null) {
            if (contained) {
                this.remove(key);
            }
            return drv;
        }
        this.put(key, newValue);
        return newValue;
    }
    
    default V merge(final long key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        Objects.requireNonNull(value);
        final V oldValue = this.get(key);
        final V drv = this.defaultReturnValue();
        V newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final V mergedValue = (V)remappingFunction.apply((Object)oldValue, (Object)value);
            if (mergedValue == null) {
                this.remove(key);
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
    
    @SafeVarargs
    default <V> Long2ReferenceMap<V> ofEntries(final Entry<V>... entries) {
        if (entries.length == 0) {
            return (Long2ReferenceMap<V>)Long2ReferenceMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Long2ReferenceMaps.singleton(entries[0].getLongKey(), entries[0].getValue());
        }
        if (entries.length <= 8) {
            final long[] keys = new long[entries.length];
            final V[] vals = (V[])new Object[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Entry<V> entry = entries[i];
                keys[i] = entry.getLongKey();
                for (int j = 0; j < i; ++j) {
                    if (keys[j] == keys[i]) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getValue();
            }
            return Long2ReferenceMaps.unmodifiable((Long2ReferenceMap)new Long2ReferenceArrayMap(keys, (Object[])vals, entries.length));
        }
        final Long2ReferenceMap<V> newMap = new Long2ReferenceOpenHashMap<V>(entries.length, 0.75f);
        for (final Entry<V> entry2 : entries) {
            if (newMap.put(entry2.getLongKey(), entry2.getValue()) != null) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getLongKey());
            }
        }
        return Long2ReferenceMaps.unmodifiable((Long2ReferenceMap)newMap);
    }
    
    default <V> Entry<V> entry(final long key, final V value) {
        return (Entry<V>)new AbstractLong2ReferenceMap.BasicEntry(key, (Object)value);
    }
    
    public interface FastEntrySet<V> extends ObjectSet<Entry<V>>
    {
        ObjectIterator<Entry<V>> fastIterator();
        
        default void fastForEach(final Consumer<? super Entry<V>> consumer) {
            this.forEach(consumer);
        }
    }
    
    public interface Entry<V> extends Map.Entry<Long, V>
    {
        long getLongKey();
        
        @Deprecated
        default Long getKey() {
            return this.getLongKey();
        }
    }
}
