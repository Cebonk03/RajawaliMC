// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import java.util.function.DoubleBinaryOperator;
import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import it.unimi.dsi.fastutil.SafeMath;
import java.util.Objects;
import java.util.function.LongToDoubleFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.floats.FloatCollection;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Map;

public interface Long2FloatMap extends Long2FloatFunction, Map<Long, Float>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final float p0);
    
    float defaultReturnValue();
    
    ObjectSet<Long2FloatMap.Entry> long2FloatEntrySet();
    
    @Deprecated
    default ObjectSet<Entry<Long, Float>> entrySet() {
        return (ObjectSet<Entry<Long, Float>>)this.long2FloatEntrySet();
    }
    
    @Deprecated
    default Float put(final Long key, final Float value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default Float get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default Float remove(final Object key) {
        return super.remove(key);
    }
    
    LongSet keySet();
    
    FloatCollection values();
    
    boolean containsKey(final long p0);
    
    @Deprecated
    default boolean containsKey(final Object key) {
        return super.containsKey(key);
    }
    
    boolean containsValue(final float p0);
    
    @Deprecated
    default boolean containsValue(final Object value) {
        return value != null && this.containsValue((float)value);
    }
    
    default void forEach(final LongFloatBiConsumer consumer) {
        final ObjectSet<Long2FloatMap.Entry> entrySet = this.long2FloatEntrySet();
        final Consumer<Long2FloatMap.Entry> wrappingConsumer = entry -> consumer.accept(entry.getLongKey(), entry.getFloatValue());
        if (entrySet instanceof Long2FloatMap.FastEntrySet) {
            ((Long2FloatMap.FastEntrySet)entrySet).fastForEach((Consumer)wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super Long, ? super Float> action) {
        super.forEach(action);
    }
    
    default float getOrDefault(final long key, final float defaultValue) {
        final float v;
        return ((v = this.get(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default Float getOrDefault(final Object key, final Float defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default float putIfAbsent(final long key, final float value) {
        final float v = this.get(key);
        final float drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final long key, final float value) {
        final float curValue = this.get(key);
        if (Float.floatToRawIntBits(curValue) != Float.floatToRawIntBits(value) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.remove(key);
        return true;
    }
    
    default boolean replace(final long key, final float oldValue, final float newValue) {
        final float curValue = this.get(key);
        if (Float.floatToRawIntBits(curValue) != Float.floatToRawIntBits(oldValue) || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default float replace(final long key, final float value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default float computeIfAbsent(final long key, final LongToDoubleFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final float v = this.get(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final float newValue = SafeMath.safeDoubleToFloat(mappingFunction.applyAsDouble(key));
        this.put(key, newValue);
        return newValue;
    }
    
    default float computeIfAbsentNullable(final long key, final LongFunction<? extends Float> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final float v = this.get(key);
        final float drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        final Float mappedValue = (Float)mappingFunction.apply(key);
        if (mappedValue == null) {
            return drv;
        }
        final float newValue = mappedValue;
        this.put(key, newValue);
        return newValue;
    }
    
    default float computeIfAbsent(final long key, final Long2FloatFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final float v = this.get(key);
        final float drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final float newValue = mappingFunction.get(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default float computeIfAbsentPartial(final long key, final Long2FloatFunction mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default float computeIfPresent(final long key, final BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final float oldValue = this.get(key);
        final float drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final Float newValue = (Float)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.remove(key);
            return drv;
        }
        final float newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default float compute(final long key, final BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final float oldValue = this.get(key);
        final float drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final Float newValue = (Float)remappingFunction.apply(key, contained ? Float.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) {
                this.remove(key);
            }
            return drv;
        }
        final float newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default float merge(final long key, final float value, final BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final float oldValue = this.get(key);
        final float drv = this.defaultReturnValue();
        float newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final Float mergedValue = (Float)remappingFunction.apply(oldValue, value);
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
    
    default float mergeFloat(final long key, final float value, final FloatBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final float oldValue = this.get(key);
        final float drv = this.defaultReturnValue();
        final float newValue = (oldValue != drv || this.containsKey(key)) ? remappingFunction.apply(oldValue, value) : value;
        this.put(key, newValue);
        return newValue;
    }
    
    default float mergeFloat(final long key, final float value, final DoubleBinaryOperator remappingFunction) {
        return this.mergeFloat(key, value, (remappingFunction instanceof FloatBinaryOperator) ? ((FloatBinaryOperator)remappingFunction) : ((x, y) -> SafeMath.safeDoubleToFloat(remappingFunction.applyAsDouble(x, y))));
    }
    
    @Deprecated
    default Float putIfAbsent(final Long key, final Float value) {
        return super.putIfAbsent(key, value);
    }
    
    @Deprecated
    default boolean remove(final Object key, final Object value) {
        return super.remove(key, value);
    }
    
    @Deprecated
    default boolean replace(final Long key, final Float oldValue, final Float newValue) {
        return super.replace(key, oldValue, newValue);
    }
    
    @Deprecated
    default Float replace(final Long key, final Float value) {
        return super.replace(key, value);
    }
    
    @Deprecated
    default Float computeIfAbsent(final Long key, final java.util.function.Function<? super Long, ? extends Float> mappingFunction) {
        return super.computeIfAbsent(key, mappingFunction);
    }
    
    @Deprecated
    default Float computeIfPresent(final Long key, final BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        return super.computeIfPresent(key, remappingFunction);
    }
    
    @Deprecated
    default Float compute(final Long key, final BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        return super.compute(key, remappingFunction);
    }
    
    @Deprecated
    default Float merge(final Long key, final Float value, final BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return super.merge(key, value, remappingFunction);
    }
    
    default Long2FloatMap ofEntries(final Long2FloatMap.Entry... entries) {
        if (entries.length == 0) {
            return (Long2FloatMap)Long2FloatMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Long2FloatMaps.singleton(entries[0].getLongKey(), entries[0].getFloatValue());
        }
        if (entries.length <= 8) {
            final long[] keys = new long[entries.length];
            final float[] vals = new float[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Long2FloatMap.Entry entry = entries[i];
                keys[i] = entry.getLongKey();
                for (int j = 0; j < i; ++j) {
                    if (keys[j] == keys[i]) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getFloatValue();
            }
            return Long2FloatMaps.unmodifiable((Long2FloatMap)new Long2FloatArrayMap(keys, vals, entries.length));
        }
        final Long2FloatMap newMap = (Long2FloatMap)new Long2FloatOpenHashMap(entries.length, 0.75f);
        for (final Long2FloatMap.Entry entry2 : entries) {
            if (Float.floatToRawIntBits(newMap.put(entry2.getLongKey(), entry2.getFloatValue())) != 0) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getLongKey());
            }
        }
        return Long2FloatMaps.unmodifiable(newMap);
    }
    
    default Long2FloatMap.Entry entry(final long key, final float value) {
        return (Long2FloatMap.Entry)new AbstractLong2FloatMap.BasicEntry(key, value);
    }
}
