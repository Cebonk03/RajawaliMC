// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import java.util.Objects;
import java.util.function.LongToIntFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;

public interface Long2IntMap extends Long2IntFunction, Map<Long, Integer>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final int p0);
    
    int defaultReturnValue();
    
    ObjectSet<Entry> long2IntEntrySet();
    
    @Deprecated
    default ObjectSet<Map.Entry<Long, Integer>> entrySet() {
        return (ObjectSet<Map.Entry<Long, Integer>>)this.long2IntEntrySet();
    }
    
    @Deprecated
    default Integer put(final Long key, final Integer value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default Integer get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default Integer remove(final Object key) {
        return super.remove(key);
    }
    
    LongSet keySet();
    
    IntCollection values();
    
    boolean containsKey(final long p0);
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return super.containsKey(key);
    }
    
    boolean containsValue(final int p0);
    
    @Deprecated
    default boolean containsValue(final Object value) {
        return value != null && this.containsValue((int)value);
    }
    
    default void forEach(final LongIntBiConsumer consumer) {
        final ObjectSet<Entry> entrySet = this.long2IntEntrySet();
        final Consumer<Entry> wrappingConsumer = entry -> consumer.accept(entry.getLongKey(), entry.getIntValue());
        if (entrySet instanceof FastEntrySet) {
            ((FastEntrySet)entrySet).fastForEach(wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super Long, ? super Integer> action) {
        super.forEach(action);
    }
    
    default int getOrDefault(final long key, final int defaultValue) {
        final int v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default Integer getOrDefault(final Object key, final Integer defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default int putIfAbsent(final long key, final int value) {
        final int v = this.get(key);
        final int drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final long key, final int value) {
        final int curValue = this.get(key);
        if (curValue != value || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.remove(key);
        return true;
    }
    
    default boolean replace(final long key, final int oldValue, final int newValue) {
        final int curValue = this.get(key);
        if (curValue != oldValue || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default int replace(final long key, final int value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default int computeIfAbsent(final long key, final LongToIntFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final int v = this.get(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final int newValue = mappingFunction.applyAsInt(key);
        this.put(key, newValue);
        return newValue;
    }
    
    default int computeIfAbsentNullable(final long key, final LongFunction<? extends Integer> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final int v = this.get(key);
        final int drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        final Integer mappedValue = (Integer)mappingFunction.apply(key);
        if (mappedValue == null) {
            return drv;
        }
        final int newValue = mappedValue;
        this.put(key, newValue);
        return newValue;
    }
    
    default int computeIfAbsent(final long key, final Long2IntFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final int v = this.get(key);
        final int drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final int newValue = mappingFunction.get(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default int computeIfAbsentPartial(final long key, final Long2IntFunction mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default int computeIfPresent(final long key, final BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final int oldValue = this.get(key);
        final int drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final Integer newValue = (Integer)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.remove(key);
            return drv;
        }
        final int newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default int compute(final long key, final BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final int oldValue = this.get(key);
        final int drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final Integer newValue = (Integer)remappingFunction.apply(key, contained ? Integer.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) {
                this.remove(key);
            }
            return drv;
        }
        final int newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default int merge(final long key, final int value, final BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final int oldValue = this.get(key);
        final int drv = this.defaultReturnValue();
        int newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final Integer mergedValue = (Integer)remappingFunction.apply(oldValue, value);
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
    
    default int mergeInt(final long key, final int value, final IntBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final int oldValue = this.get(key);
        final int drv = this.defaultReturnValue();
        final int newValue = (oldValue != drv || this.containsKey(key)) ? remappingFunction.applyAsInt(oldValue, value) : value;
        this.put(key, newValue);
        return newValue;
    }
    
    default int mergeInt(final long key, final int value, final it.unimi.dsi.fastutil.ints.IntBinaryOperator remappingFunction) {
        return this.mergeInt(key, value, (IntBinaryOperator)remappingFunction);
    }
    
    @Deprecated
    default Integer putIfAbsent(final Long key, final Integer value) {
        return super.putIfAbsent(key, value);
    }
    
    @Deprecated
    default boolean remove(final Object key, final Object value) {
        return super.remove(key, value);
    }
    
    @Deprecated
    default boolean replace(final Long key, final Integer oldValue, final Integer newValue) {
        return super.replace(key, oldValue, newValue);
    }
    
    @Deprecated
    default Integer replace(final Long key, final Integer value) {
        return super.replace(key, value);
    }
    
    @Deprecated
    default Integer computeIfAbsent(final Long key, final java.util.function.Function<? super Long, ? extends Integer> mappingFunction) {
        return super.computeIfAbsent(key, mappingFunction);
    }
    
    @Deprecated
    default Integer computeIfPresent(final Long key, final BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        return super.computeIfPresent(key, remappingFunction);
    }
    
    @Deprecated
    default Integer compute(final Long key, final BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        return super.compute(key, remappingFunction);
    }
    
    @Deprecated
    default Integer merge(final Long key, final Integer value, final BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return super.merge(key, value, remappingFunction);
    }
    
    default Long2IntMap ofEntries(final Entry... entries) {
        if (entries.length == 0) {
            return (Long2IntMap)Long2IntMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Long2IntMaps.singleton(entries[0].getLongKey(), entries[0].getIntValue());
        }
        if (entries.length <= 8) {
            final long[] keys = new long[entries.length];
            final int[] vals = new int[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Entry entry = entries[i];
                keys[i] = entry.getLongKey();
                for (int j = 0; j < i; ++j) {
                    if (keys[j] == keys[i]) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getIntValue();
            }
            return Long2IntMaps.unmodifiable((Long2IntMap)new Long2IntArrayMap(keys, vals, entries.length));
        }
        final Long2IntMap newMap = new Long2IntOpenHashMap(entries.length, 0.75f);
        for (final Entry entry2 : entries) {
            if (newMap.put(entry2.getLongKey(), entry2.getIntValue()) != 0) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getLongKey());
            }
        }
        return Long2IntMaps.unmodifiable(newMap);
    }
    
    default Entry entry(final long key, final int value) {
        return (Entry)new AbstractLong2IntMap.BasicEntry(key, value);
    }
    
    public interface FastEntrySet extends ObjectSet<Entry>
    {
        ObjectIterator<Entry> fastIterator();
        
        default void fastForEach(final Consumer<? super Entry> consumer) {
            this.forEach(consumer);
        }
    }
    
    public interface Entry extends Map.Entry<Long, Integer>
    {
        long getLongKey();
        
        @Deprecated
        default Long getKey() {
            return this.getLongKey();
        }
        
        int getIntValue();
        
        int setValue(final int p0);
        
        @Deprecated
        default Integer getValue() {
            return this.getIntValue();
        }
        
        @Deprecated
        default Integer setValue(final Integer value) {
            return this.setValue((int)value);
        }
    }
}
