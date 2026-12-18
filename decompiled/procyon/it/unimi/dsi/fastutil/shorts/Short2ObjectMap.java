// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.shorts;

import java.util.Collection;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;

public interface Short2ObjectMap<V> extends Short2ObjectFunction<V>, Map<Short, V>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final V p0);
    
    V defaultReturnValue();
    
    ObjectSet<Short2ObjectMap.Entry<V>> short2ObjectEntrySet();
    
    @Deprecated
    default ObjectSet<Entry<Short, V>> entrySet() {
        return (ObjectSet<Entry<Short, V>>)this.short2ObjectEntrySet();
    }
    
    @Deprecated
    default V put(final Short key, final V value) {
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
    
    ShortSet keySet();
    
    ObjectCollection<V> values();
    
    boolean containsKey(final short p0);
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return super.containsKey(key);
    }
    
    default void forEach(final ShortObjectBiConsumer<? super V> consumer) {
        final ObjectSet<Short2ObjectMap.Entry<V>> entrySet = this.short2ObjectEntrySet();
        final Consumer<Short2ObjectMap.Entry<V>> wrappingConsumer = entry -> consumer.accept(entry.getShortKey(), entry.getValue());
        if (entrySet instanceof Short2ObjectMap.FastEntrySet) {
            ((Short2ObjectMap.FastEntrySet)entrySet).fastForEach((Consumer)wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super Short, ? super V> action) {
        super.forEach(action);
    }
    
    default V getOrDefault(final short key, final V defaultValue) {
        final V v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default V getOrDefault(final Object key, final V defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default V putIfAbsent(final short key, final V value) {
        final V v = this.get(key);
        final V drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final short key, final Object value) {
        final V curValue = this.get(key);
        if (!Objects.equals(curValue, value) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.remove(key);
        return true;
    }
    
    default boolean replace(final short key, final V oldValue, final V newValue) {
        final V curValue = this.get(key);
        if (!Objects.equals(curValue, oldValue) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default V replace(final short key, final V value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default V computeIfAbsent(final short key, final IntFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final V v = this.get(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final V newValue = (V)mappingFunction.apply(key);
        this.put(key, newValue);
        return newValue;
    }
    
    default V computeIfAbsent(final short key, final Short2ObjectFunction<? extends V> mappingFunction) {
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
    default V computeIfAbsentPartial(final short key, final Short2ObjectFunction<? extends V> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default V computeIfPresent(final short key, final BiFunction<? super Short, ? super V, ? extends V> remappingFunction) {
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
    
    default V compute(final short key, final BiFunction<? super Short, ? super V, ? extends V> remappingFunction) {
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
    
    default V merge(final short key, final V value, final BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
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
    default <V> Short2ObjectMap<V> ofEntries(final Short2ObjectMap.Entry<V>... entries) {
        if (entries.length == 0) {
            return (Short2ObjectMap<V>)Short2ObjectMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Short2ObjectMaps.singleton(entries[0].getShortKey(), entries[0].getValue());
        }
        if (entries.length <= 8) {
            final short[] keys = new short[entries.length];
            final V[] vals = (V[])new Object[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Short2ObjectMap.Entry<V> entry = entries[i];
                keys[i] = entry.getShortKey();
                for (int j = 0; j < i; ++j) {
                    if (keys[j] == keys[i]) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = (V)entry.getValue();
            }
            return Short2ObjectMaps.unmodifiable((Short2ObjectMap)new Short2ObjectArrayMap(keys, (Object[])vals, entries.length));
        }
        final Short2ObjectMap<V> newMap = (Short2ObjectMap<V>)new Short2ObjectOpenHashMap(entries.length, 0.75f);
        for (final Short2ObjectMap.Entry<V> entry2 : entries) {
            if (newMap.put(entry2.getShortKey(), (V)entry2.getValue()) != null) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getShortKey());
            }
        }
        return Short2ObjectMaps.unmodifiable((Short2ObjectMap)newMap);
    }
    
    default <V> Short2ObjectMap.Entry<V> entry(final short key, final V value) {
        return (Short2ObjectMap.Entry<V>)new AbstractShort2ObjectMap.BasicEntry(key, (Object)value);
    }
}
