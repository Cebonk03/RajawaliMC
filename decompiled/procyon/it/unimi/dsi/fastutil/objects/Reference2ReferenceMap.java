// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.function.Consumer;
import java.util.Collection;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.Objects;
import java.util.Map;

public interface Reference2ReferenceMap<K, V> extends Reference2ReferenceFunction<K, V>, Map<K, V>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final V p0);
    
    V defaultReturnValue();
    
    ObjectSet<Entry<K, V>> reference2ReferenceEntrySet();
    
    default ObjectSet<Map.Entry<K, V>> entrySet() {
        return (ObjectSet<Map.Entry<K, V>>)this.reference2ReferenceEntrySet();
    }
    
    default V put(final K key, final V value) {
        return super.put(key, value);
    }
    
    default V remove(final Object key) {
        return super.remove(key);
    }
    
    ReferenceSet<K> keySet();
    
    ReferenceCollection<V> values();
    
    boolean containsKey(final Object p0);
    
    default V getOrDefault(final Object key, final V defaultValue) {
        final V v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    default V putIfAbsent(final K key, final V value) {
        final V v = this.get(key);
        final V drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final Object key, final Object value) {
        final V curValue = this.get(key);
        if (curValue != value || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.remove(key);
        return true;
    }
    
    default boolean replace(final K key, final V oldValue, final V newValue) {
        final V curValue = this.get(key);
        if (curValue != oldValue || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default V replace(final K key, final V value) {
        return (V)(this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue());
    }
    
    default V computeIfAbsent(final K key, final Reference2ReferenceFunction<? super K, ? extends V> mappingFunction) {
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
    default V computeReferenceIfAbsentPartial(final K key, final Reference2ReferenceFunction<? super K, ? extends V> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default V computeIfPresent(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final V oldValue = this.get(key);
        final V drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final V newValue = (V)remappingFunction.apply((Object)key, (Object)oldValue);
        if (newValue == null) {
            this.remove(key);
            return drv;
        }
        this.put(key, newValue);
        return newValue;
    }
    
    default V compute(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final V oldValue = this.get(key);
        final V drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final V newValue = (V)remappingFunction.apply((Object)key, (Object)(contained ? oldValue : null));
        if (newValue == null) {
            if (contained) {
                this.remove(key);
            }
            return drv;
        }
        this.put(key, newValue);
        return newValue;
    }
    
    default V merge(final K key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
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
    default <K, V> Reference2ReferenceMap<K, V> ofEntries(final Entry<K, V>... entries) {
        if (entries.length == 0) {
            return (Reference2ReferenceMap<K, V>)Reference2ReferenceMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Reference2ReferenceMaps.singleton(entries[0].getKey(), entries[0].getValue());
        }
        if (entries.length <= 8) {
            final K[] keys = (K[])new Object[entries.length];
            final V[] vals = (V[])new Object[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Entry<K, V> entry = entries[i];
                keys[i] = entry.getKey();
                for (int j = 0; j < i; ++j) {
                    if (keys[j] == keys[i]) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getValue();
            }
            return Reference2ReferenceMaps.unmodifiable((Reference2ReferenceMap)new Reference2ReferenceArrayMap((Object[])keys, (Object[])vals, entries.length));
        }
        final Reference2ReferenceMap<K, V> newMap = new Reference2ReferenceOpenHashMap<K, V>(entries.length, 0.75f);
        for (final Entry<K, V> entry2 : entries) {
            if (newMap.put(entry2.getKey(), entry2.getValue()) != null) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getKey());
            }
        }
        return Reference2ReferenceMaps.unmodifiable((Reference2ReferenceMap)newMap);
    }
    
    default <K, V> Entry<K, V> entry(final K key, final V value) {
        return (Entry<K, V>)new AbstractReference2ReferenceMap.BasicEntry((Object)key, (Object)value);
    }
    
    public interface FastEntrySet<K, V> extends ObjectSet<Entry<K, V>>
    {
        ObjectIterator<Entry<K, V>> fastIterator();
        
        default void fastForEach(final Consumer<? super Entry<K, V>> consumer) {
            this.forEach(consumer);
        }
    }
    
    public interface Entry<K, V> extends Map.Entry<K, V>
    {
    }
}
