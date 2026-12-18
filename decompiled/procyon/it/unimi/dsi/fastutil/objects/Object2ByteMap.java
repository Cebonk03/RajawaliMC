// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.Set;
import java.util.function.IntBinaryOperator;
import it.unimi.dsi.fastutil.bytes.ByteBinaryOperator;
import java.util.function.BiFunction;
import it.unimi.dsi.fastutil.SafeMath;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.bytes.ByteCollection;
import java.util.Map;

public interface Object2ByteMap<K> extends Object2ByteFunction<K>, Map<K, Byte>
{
    int size();
    
    default void clear() {
        throw new UnsupportedOperationException();
    }
    
    void defaultReturnValue(final byte p0);
    
    byte defaultReturnValue();
    
    ObjectSet<Object2ByteMap.Entry<K>> object2ByteEntrySet();
    
    @Deprecated
    default ObjectSet<Entry<K, Byte>> entrySet() {
        return (ObjectSet<Entry<K, Byte>>)this.object2ByteEntrySet();
    }
    
    @Deprecated
    default Byte put(final K key, final Byte value) {
        return super.put(key, value);
    }
    
    @Deprecated
    default Byte get(final Object key) {
        return super.get(key);
    }
    
    @Deprecated
    default Byte remove(final Object key) {
        return super.remove(key);
    }
    
    ObjectSet<K> keySet();
    
    ByteCollection values();
    
    boolean containsKey(final Object p0);
    
    boolean containsValue(final byte p0);
    
    @Deprecated
    default boolean containsValue(final Object value) {
        return value != null && this.containsValue((byte)value);
    }
    
    default void forEach(final ObjectByteBiConsumer<? super K> consumer) {
        final ObjectSet<Object2ByteMap.Entry<K>> entrySet = this.object2ByteEntrySet();
        final Consumer<Object2ByteMap.Entry<K>> wrappingConsumer = entry -> consumer.accept(entry.getKey(), entry.getByteValue());
        if (entrySet instanceof Object2ByteMap.FastEntrySet) {
            ((Object2ByteMap.FastEntrySet)entrySet).fastForEach((Consumer)wrappingConsumer);
        }
        else {
            entrySet.forEach(wrappingConsumer);
        }
    }
    
    @Deprecated
    default void forEach(final BiConsumer<? super K, ? super Byte> action) {
        super.forEach(action);
    }
    
    default byte getOrDefault(final Object key, final byte defaultValue) {
        final byte v;
        return ((v = this.getByte(key)) != this.defaultReturnValue() || this.containsKey(key)) ? v : defaultValue;
    }
    
    @Deprecated
    default Byte getOrDefault(final Object key, final Byte defaultValue) {
        return super.getOrDefault(key, defaultValue);
    }
    
    default byte putIfAbsent(final K key, final byte value) {
        final byte v = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        this.put(key, value);
        return drv;
    }
    
    default boolean remove(final Object key, final byte value) {
        final byte curValue = this.getByte(key);
        if (curValue != value || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.removeByte(key);
        return true;
    }
    
    default boolean replace(final K key, final byte oldValue, final byte newValue) {
        final byte curValue = this.getByte(key);
        if (curValue != oldValue || (curValue == this.defaultReturnValue() && !this.containsKey(key))) {
            return false;
        }
        this.put(key, newValue);
        return true;
    }
    
    default byte replace(final K key, final byte value) {
        return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
    }
    
    default byte computeIfAbsent(final K key, final ToIntFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final byte v = this.getByte(key);
        if (v != this.defaultReturnValue() || this.containsKey(key)) {
            return v;
        }
        final byte newValue = SafeMath.safeIntToByte(mappingFunction.applyAsInt(key));
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default byte computeByteIfAbsent(final K key, final ToIntFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default byte computeIfAbsent(final K key, final Object2ByteFunction<? super K> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        final byte v = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        if (v != drv || this.containsKey(key)) {
            return v;
        }
        if (!mappingFunction.containsKey(key)) {
            return drv;
        }
        final byte newValue = mappingFunction.getByte(key);
        this.put(key, newValue);
        return newValue;
    }
    
    @Deprecated
    default byte computeByteIfAbsentPartial(final K key, final Object2ByteFunction<? super K> mappingFunction) {
        return this.computeIfAbsent(key, mappingFunction);
    }
    
    default byte computeByteIfPresent(final K key, final BiFunction<? super K, ? super Byte, ? extends Byte> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final byte oldValue = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        if (oldValue == drv && !this.containsKey(key)) {
            return drv;
        }
        final Byte newValue = (Byte)remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            this.removeByte(key);
            return drv;
        }
        final byte newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default byte computeByte(final K key, final BiFunction<? super K, ? super Byte, ? extends Byte> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final byte oldValue = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        final boolean contained = oldValue != drv || this.containsKey(key);
        final Byte newValue = (Byte)remappingFunction.apply(key, contained ? Byte.valueOf(oldValue) : null);
        if (newValue == null) {
            if (contained) {
                this.removeByte(key);
            }
            return drv;
        }
        final byte newVal = newValue;
        this.put(key, newVal);
        return newVal;
    }
    
    default byte merge(final K key, final byte value, final BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final byte oldValue = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        byte newValue;
        if (oldValue != drv || this.containsKey(key)) {
            final Byte mergedValue = (Byte)remappingFunction.apply(oldValue, value);
            if (mergedValue == null) {
                this.removeByte(key);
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
    
    default byte mergeByte(final K key, final byte value, final ByteBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        final byte oldValue = this.getByte(key);
        final byte drv = this.defaultReturnValue();
        final byte newValue = (oldValue != drv || this.containsKey(key)) ? remappingFunction.apply(oldValue, value) : value;
        this.put(key, newValue);
        return newValue;
    }
    
    default byte mergeByte(final K key, final byte value, final IntBinaryOperator remappingFunction) {
        return this.mergeByte(key, value, (remappingFunction instanceof ByteBinaryOperator) ? ((ByteBinaryOperator)remappingFunction) : ((x, y) -> SafeMath.safeIntToByte(remappingFunction.applyAsInt(x, y))));
    }
    
    @Deprecated
    default byte mergeByte(final K key, final byte value, final BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key, value, remappingFunction);
    }
    
    @Deprecated
    default Byte putIfAbsent(final K key, final Byte value) {
        return super.putIfAbsent(key, value);
    }
    
    @Deprecated
    default boolean remove(final Object key, final Object value) {
        return super.remove(key, value);
    }
    
    @Deprecated
    default boolean replace(final K key, final Byte oldValue, final Byte newValue) {
        return super.replace(key, oldValue, newValue);
    }
    
    @Deprecated
    default Byte replace(final K key, final Byte value) {
        return super.replace(key, value);
    }
    
    @Deprecated
    default Byte merge(final K key, final Byte value, final BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return super.merge(key, value, remappingFunction);
    }
    
    @SafeVarargs
    default <K> Object2ByteMap<K> ofEntries(final Object2ByteMap.Entry<K>... entries) {
        if (entries.length == 0) {
            return (Object2ByteMap<K>)Object2ByteMaps.EMPTY_MAP;
        }
        if (entries.length == 1) {
            return Object2ByteMaps.singleton(entries[0].getKey(), entries[0].getByteValue());
        }
        if (entries.length <= 8) {
            final K[] keys = (K[])new Object[entries.length];
            final byte[] vals = new byte[entries.length];
            for (int i = 0; i < entries.length; ++i) {
                final Object2ByteMap.Entry<K> entry = entries[i];
                keys[i] = (K)entry.getKey();
                for (int j = 0; j < i; ++j) {
                    if (Objects.equals(keys[j], keys[i])) {
                        throw new IllegalArgumentException("duplicate key: " + keys[i]);
                    }
                }
                vals[i] = entry.getByteValue();
            }
            return Object2ByteMaps.unmodifiable((Object2ByteMap)new Object2ByteArrayMap((Object[])keys, vals, entries.length));
        }
        final Object2ByteMap<K> newMap = (Object2ByteMap<K>)new Object2ByteOpenHashMap(entries.length, 0.75f);
        for (final Object2ByteMap.Entry<K> entry2 : entries) {
            if (newMap.put((K)entry2.getKey(), entry2.getByteValue()) != 0) {
                throw new IllegalArgumentException("duplicate key: " + entry2.getKey());
            }
        }
        return Object2ByteMaps.unmodifiable((Object2ByteMap)newMap);
    }
    
    default <K> Object2ByteMap.Entry<K> entry(final K key, final byte value) {
        return (Object2ByteMap.Entry<K>)new AbstractObject2ByteMap.BasicEntry((Object)key, value);
    }
}
