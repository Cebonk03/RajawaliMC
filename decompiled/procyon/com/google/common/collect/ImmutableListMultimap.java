// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.List;
import java.util.Objects;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Iterator;
import java.util.Comparator;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.function.Function;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public class ImmutableListMultimap<K, V> extends ImmutableMultimap<K, V> implements ListMultimap<K, V>
{
    @LazyInit
    @RetainedWith
    private transient ImmutableListMultimap<V, K> inverse;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    public static <T, K, V> Collector<T, ?, ImmutableListMultimap<K, V>> toImmutableListMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        return CollectCollectors.toImmutableListMultimap(keyFunction, valueFunction);
    }
    
    public static <T, K, V> Collector<T, ?, ImmutableListMultimap<K, V>> flatteningToImmutableListMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends Stream<? extends V>> valuesFunction) {
        return CollectCollectors.flatteningToImmutableListMultimap(keyFunction, valuesFunction);
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of() {
        return (ImmutableListMultimap<K, V>)EmptyImmutableListMultimap.INSTANCE;
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of(final K k1, final V v1) {
        final ImmutableListMultimap.Builder<K, V> builder = builder();
        builder.put((Object)k1, (Object)v1);
        return builder.build();
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2) {
        final ImmutableListMultimap.Builder<K, V> builder = builder();
        builder.put((Object)k1, (Object)v1);
        builder.put((Object)k2, (Object)v2);
        return builder.build();
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3) {
        final ImmutableListMultimap.Builder<K, V> builder = builder();
        builder.put((Object)k1, (Object)v1);
        builder.put((Object)k2, (Object)v2);
        builder.put((Object)k3, (Object)v3);
        return builder.build();
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4) {
        final ImmutableListMultimap.Builder<K, V> builder = builder();
        builder.put((Object)k1, (Object)v1);
        builder.put((Object)k2, (Object)v2);
        builder.put((Object)k3, (Object)v3);
        builder.put((Object)k4, (Object)v4);
        return builder.build();
    }
    
    public static <K, V> ImmutableListMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5) {
        final ImmutableListMultimap.Builder<K, V> builder = builder();
        builder.put((Object)k1, (Object)v1);
        builder.put((Object)k2, (Object)v2);
        builder.put((Object)k3, (Object)v3);
        builder.put((Object)k4, (Object)v4);
        builder.put((Object)k5, (Object)v5);
        return builder.build();
    }
    
    public static <K, V> ImmutableListMultimap.Builder<K, V> builder() {
        return (ImmutableListMultimap.Builder<K, V>)new ImmutableListMultimap.Builder();
    }
    
    public static <K, V> ImmutableListMultimap.Builder<K, V> builderWithExpectedKeys(final int expectedKeys) {
        CollectPreconditions.checkNonnegative(expectedKeys, "expectedKeys");
        return (ImmutableListMultimap.Builder<K, V>)new ImmutableListMultimap.Builder(expectedKeys);
    }
    
    public static <K, V> ImmutableListMultimap<K, V> copyOf(final Multimap<? extends K, ? extends V> multimap) {
        if (multimap.isEmpty()) {
            return of();
        }
        if (multimap instanceof ImmutableListMultimap) {
            final ImmutableListMultimap<K, V> kvMultimap = (ImmutableListMultimap)multimap;
            if (!kvMultimap.isPartialView()) {
                return kvMultimap;
            }
        }
        return fromMapEntries((Collection<? extends Map.Entry<? extends K, ? extends Collection<? extends V>>>)multimap.asMap().entrySet(), (Comparator<? super V>)null);
    }
    
    public static <K, V> ImmutableListMultimap<K, V> copyOf(final Iterable<? extends Map.Entry<? extends K, ? extends V>> entries) {
        return new ImmutableListMultimap.Builder().putAll((Iterable)entries).build();
    }
    
    static <K, V> ImmutableListMultimap<K, V> fromMapEntries(final Collection<? extends Map.Entry<? extends K, ? extends Collection<? extends V>>> mapEntries, final Comparator<? super V> valueComparator) {
        if (mapEntries.isEmpty()) {
            return of();
        }
        final ImmutableMap.Builder<K, ImmutableList<V>> builder = new ImmutableMap.Builder<K, ImmutableList<V>>(mapEntries.size());
        int size = 0;
        for (final Map.Entry<? extends K, ? extends Collection<? extends V>> entry : mapEntries) {
            final K key = (K)entry.getKey();
            final Collection<? extends V> values = (Collection<? extends V>)entry.getValue();
            final ImmutableList<V> list = (valueComparator == null) ? ImmutableList.copyOf(values) : ImmutableList.sortedCopyOf(valueComparator, (Iterable<? extends V>)values);
            if (!list.isEmpty()) {
                builder.put(key, list);
                size += list.size();
            }
        }
        return new ImmutableListMultimap<K, V>(builder.buildOrThrow(), size);
    }
    
    static <K, V> ImmutableListMultimap<K, V> fromMapBuilderEntries(final Collection<? extends Map.Entry<K, ImmutableCollection.Builder<V>>> mapEntries, final Comparator<? super V> valueComparator) {
        if (mapEntries.isEmpty()) {
            return of();
        }
        final ImmutableMap.Builder<K, ImmutableList<V>> builder = new ImmutableMap.Builder<K, ImmutableList<V>>(mapEntries.size());
        int size = 0;
        for (final Map.Entry<K, ImmutableCollection.Builder<V>> entry : mapEntries) {
            final K key = entry.getKey();
            final ImmutableList.Builder<V> values = entry.getValue();
            final ImmutableList<V> list = (valueComparator == null) ? values.build() : values.buildSorted(valueComparator);
            builder.put(key, list);
            size += list.size();
        }
        return new ImmutableListMultimap<K, V>(builder.buildOrThrow(), size);
    }
    
    ImmutableListMultimap(final ImmutableMap<K, ImmutableList<V>> map, final int size) {
        super((ImmutableMap<K, ? extends ImmutableCollection<Object>>)map, size);
    }
    
    @Override
    public ImmutableList<V> get(final K key) {
        final ImmutableList<V> list = (ImmutableList<V>)this.map.get(key);
        return (list == null) ? ImmutableList.of() : list;
    }
    
    @Override
    public ImmutableListMultimap<V, K> inverse() {
        final ImmutableListMultimap<V, K> result = this.inverse;
        return (result == null) ? (this.inverse = this.invert()) : result;
    }
    
    private ImmutableListMultimap<V, K> invert() {
        final ImmutableListMultimap.Builder<V, K> builder = builder();
        for (final Map.Entry<K, V> entry : this.entries()) {
            builder.put((Object)entry.getValue(), (Object)entry.getKey());
        }
        final ImmutableListMultimap<V, K> invertedMultimap = builder.build();
        invertedMultimap.inverse = (ImmutableListMultimap<V, K>)this;
        return invertedMultimap;
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final ImmutableList<V> removeAll(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final ImmutableList<V> replaceValues(final K key, final Iterable<? extends V> values) {
        throw new UnsupportedOperationException();
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void writeObject(final ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
        Serialization.writeMultimap((Multimap)this, stream);
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final int keyCount = stream.readInt();
        if (keyCount < 0) {
            throw new InvalidObjectException("Invalid key count " + keyCount);
        }
        final ImmutableMap.Builder<Object, ImmutableList<Object>> builder = ImmutableMap.builder();
        int tmpSize = 0;
        for (int i = 0; i < keyCount; ++i) {
            final Object key = Objects.requireNonNull(stream.readObject());
            final int valueCount = stream.readInt();
            if (valueCount <= 0) {
                throw new InvalidObjectException("Invalid value count " + valueCount);
            }
            final ImmutableList.Builder<Object> valuesBuilder = ImmutableList.builder();
            for (int j = 0; j < valueCount; ++j) {
                valuesBuilder.add(Objects.requireNonNull(stream.readObject()));
            }
            builder.put(key, valuesBuilder.build());
            tmpSize += valueCount;
        }
        ImmutableMap<Object, ImmutableList<Object>> tmpMap;
        try {
            tmpMap = builder.buildOrThrow();
        }
        catch (final IllegalArgumentException e) {
            throw (InvalidObjectException)new InvalidObjectException(e.getMessage()).initCause(e);
        }
        ImmutableMultimap.FieldSettersHolder.MAP_FIELD_SETTER.set((Object)this, (Object)tmpMap);
        ImmutableMultimap.FieldSettersHolder.SIZE_FIELD_SETTER.set((Object)this, tmpSize);
    }
}
