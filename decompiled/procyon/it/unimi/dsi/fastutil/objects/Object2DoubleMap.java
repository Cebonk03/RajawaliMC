// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;
import java.util.function.BiFunction;
import java.util.Objects;
import java.util.function.ToDoubleFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.doubles.DoubleCollection;
import java.util.Map;

public interface Object2DoubleMap<K> extends Object2DoubleFunction<K>, Map<K, Double>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final double p0);
    
    double defaultReturnValue();
    
    ObjectSet<Object2DoubleMap.Entry<K>> object2DoubleEntrySet();
    
    @Deprecated
    default ObjectSet<Entry<K, Double>> entrySet() {
        return (ObjectSet<Entry<K, Double>>)this.object2DoubleEntrySet();
    }
    
    @Deprecated
    default Double put(final K key, final Double value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default Double get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default Double remove(final Object key) {
        return super.remove(key);
    }
    
    ObjectSet<K> keySet();
    
    DoubleCollection values();
    
    boolean containsKey(final Object p0);
    
    boolean containsValue(final double p0);
    
    @Deprecated
    default boolean containsValue(final Object value) {
        return value != null && this.containsValue((double)value);
    }
    
    default void forEach(final ObjectDoubleBiConsumer<? super K> consumer) {
        final ObjectSet<Object2DoubleMap.Entry<K>> entrySet = this.object2DoubleEntrySet();
        final Consumer<Object2DoubleMap.Entry<K>> wrappingConsumer = entry -> consumer.accept(entry.getKey(), entry.getDoubleValue());
        if (entrySet instanceof Object2DoubleMap.FastEntrySet) {
            ((Object2DoubleMap.FastEntrySet)entrySet).fastForEach((Consumer)wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super K, ? super Double> action) {
        super.forEach(action);
    }
    
    default double getOrDefault(final Object key, final double defaultValue) {
        final double v;
        return ((v = this.getDouble(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default Double getOrDefault(final Object key, final Double defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default double putIfAbsent(final K key, final double value) {
        final double v = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final Object key, final double value) {
        final double curValue = this.getDouble(key);
        if (Double.doubleToRawLongBits(curValue) != Double.doubleToRawLongBits(value) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.removeDouble(key);
        return true;
    }
    
    default boolean replace(final K key, final double oldValue, final double newValue) {
        final double curValue = this.getDouble(key);
        if (Double.doubleToRawLongBits(curValue) != Double.doubleToRawLongBits(oldValue) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default double replace(final K key, final double value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default double computeIfAbsent(final K key, final ToDoubleFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final double v = this.getDouble(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final double newValue = mappingFunction.applyAsDouble(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default double computeDoubleIfAbsent(final K key, final ToDoubleFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default double computeIfAbsent(final K key, final Object2DoubleFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final double v = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final double newValue = mappingFunction.getDouble(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default double computeDoubleIfAbsentPartial(final K key, final Object2DoubleFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default double computeDoubleIfPresent(final K key, final BiFunction<? super K, ? super Double, ? extends Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final double oldValue = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final Double newValue = (Double)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.removeDouble(key);
            return drv;
        }
        final double newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default double computeDouble(final K key, final BiFunction<? super K, ? super Double, ? extends Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final double oldValue = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final Double newValue = (Double)remappingFunction.apply(key, contained ? Double.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) {
                this.removeDouble(key);
            }
            return drv;
        }
        final double newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default double merge(final K key, final double value, final BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final double oldValue = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        double newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final Double mergedValue = (Double)remappingFunction.apply(oldValue, value);
            if (mergedValue == null) {
                this.removeDouble(key);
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
    
    default double mergeDouble(final K key, final double value, final DoubleBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final double oldValue = this.getDouble(key);
        final double drv = this.defaultReturnValue();
        final double newValue = (oldValue != drv || this.containsKey(key)) ? remappingFunction.applyAsDouble(oldValue, value) : value;
        this.put(key, newValue);
        return newValue;
    }
    
    default double mergeDouble(final K key, final double value, final it.unimi.dsi.fastutil.doubles.DoubleBinaryOperator remappingFunction) {
        return this.mergeDouble(key, value, (DoubleBinaryOperator)remappingFunction);
    }
    
    @Deprecated
    default double mergeDouble(final K key, final double value, final BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(key, value, remappingFunction);
    }
    
    @Deprecated
    default Double putIfAbsent(final K key, final Double value) {
        return super.putIfAbsent(key, value);
    }
    
    @Deprecated
    default boolean remove(final Object key, final Object value) {
        return super.remove(key, value);
    }
    
    @Deprecated
    default boolean replace(final K key, final Double oldValue, final Double newValue) {
        return super.replace(key, oldValue, newValue);
    }
    
    @Deprecated
    default Double replace(final K key, final Double value) {
        return super.replace(key, value);
    }
    
    @Deprecated
    default Double merge(final K key, final Double value, final BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return super.merge(key, value, remappingFunction);
    }
    
    @SafeVarargs
    default <K> Object2DoubleMap<K> ofEntries(final Object2DoubleMap.Entry<K>... entries) {
        if (entries.length == 0) {
            return (Object2DoubleMap<K>)Object2DoubleMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Object2DoubleMaps.singleton(entries[0].getKey(), entries[0].getDoubleValue());
        }
        if (entries.length <= 8) {
            final K[] keys = (K[])new Object[entries.length];
            final double[] vals = new double[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Object2DoubleMap.Entry<K> entry = entries[i];
                keys[i] = (K)entry.getKey();
                for (int j = 0; j < i; ++j) {
                    if (Objects.equals(keys[j], keys[i])) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getDoubleValue();
            }
            return Object2DoubleMaps.unmodifiable((Object2DoubleMap)new Object2DoubleArrayMap((Object[])keys, vals, entries.length));
        }
        final Object2DoubleMap<K> newMap = (Object2DoubleMap<K>)new Object2DoubleOpenHashMap(entries.length, 0.75f);
        for (final Object2DoubleMap.Entry<K> entry2 : entries) {
            if (Double.doubleToRawLongBits(newMap.put((K)entry2.getKey(), entry2.getDoubleValue())) != 0L) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getKey());
            }
        }
        return Object2DoubleMaps.unmodifiable((Object2DoubleMap)newMap);
    }
    
    default <K> Object2DoubleMap.Entry<K> entry(final K key, final double value) {
        return (Object2DoubleMap.Entry<K>)new AbstractObject2DoubleMap.BasicEntry((Object)key, value);
    }
}
