// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Spliterators;
import java.util.BitSet;
import java.util.HashSet;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import java.util.Arrays;
import java.util.Collection;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.util.Set;
import java.util.Comparator;
import java.util.Spliterator;
import java.util.function.BiFunction;
import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Iterator;
import java.util.Objects;
import java.util.EnumMap;
import java.util.SortedMap;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.function.Function;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.DoNotMock;
import java.io.Serializable;
import java.util.Map;

@DoNotMock("Use ImmutableMap.of or another implementation")
@GwtCompatible
public abstract class ImmutableMap<K, V> implements Map<K, V>, Serializable
{
    static final Entry<?, ?>[] EMPTY_ENTRY_ARRAY;
    @LazyInit
    @RetainedWith
    private transient ImmutableSet<Entry<K, V>> entrySet;
    @LazyInit
    @RetainedWith
    private transient ImmutableSet<K> keySet;
    @LazyInit
    @RetainedWith
    private transient ImmutableCollection<V> values;
    @LazyInit
    private transient ImmutableSetMultimap<K, V> multimapView;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = -889275714L;
    
    public static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        return CollectCollectors.toImmutableMap(keyFunction, valueFunction);
    }
    
    public static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        return CollectCollectors.toImmutableMap(keyFunction, valueFunction, mergeFunction);
    }
    
    public static <K, V> ImmutableMap<K, V> of() {
        return (ImmutableMap<K, V>)RegularImmutableMap.EMPTY;
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1) {
        return ImmutableBiMap.of(k1, v1);
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5, final K k6, final V v6) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5), entryOf(k6, v6));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5, final K k6, final V v6, final K k7, final V v7) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5), entryOf(k6, v6), entryOf(k7, v7));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5, final K k6, final V v6, final K k7, final V v7, final K k8, final V v8) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5), entryOf(k6, v6), entryOf(k7, v7), entryOf(k8, v8));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5, final K k6, final V v6, final K k7, final V v7, final K k8, final V v8, final K k9, final V v9) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5), entryOf(k6, v6), entryOf(k7, v7), entryOf(k8, v8), entryOf(k9, v9));
    }
    
    public static <K, V> ImmutableMap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5, final K k6, final V v6, final K k7, final V v7, final K k8, final V v8, final K k9, final V v9, final K k10, final V v10) {
        return RegularImmutableMap.fromEntries(entryOf(k1, v1), entryOf(k2, v2), entryOf(k3, v3), entryOf(k4, v4), entryOf(k5, v5), entryOf(k6, v6), entryOf(k7, v7), entryOf(k8, v8), entryOf(k9, v9), entryOf(k10, v10));
    }
    
    @SafeVarargs
    public static <K, V> ImmutableMap<K, V> ofEntries(final Entry<? extends K, ? extends V>... entries) {
        final Entry<K, V>[] entries2 = (Entry<K, V>[])entries;
        return RegularImmutableMap.fromEntries(entries2);
    }
    
    static <K, V> Entry<K, V> entryOf(final K key, final V value) {
        return new ImmutableMapEntry<K, V>(key, value);
    }
    
    public static <K, V> Builder<K, V> builder() {
        return new Builder<K, V>();
    }
    
    public static <K, V> Builder<K, V> builderWithExpectedSize(final int expectedSize) {
        CollectPreconditions.checkNonnegative(expectedSize, "expectedSize");
        return new Builder<K, V>(expectedSize);
    }
    
    static void checkNoConflict(final boolean safe, final String conflictDescription, final Object entry1, final Object entry2) {
        if (!safe) {
            throw conflictException(conflictDescription, entry1, entry2);
        }
    }
    
    static IllegalArgumentException conflictException(final String conflictDescription, final Object entry1, final Object entry2) {
        return new IllegalArgumentException("Multiple entries with same " + conflictDescription + ": " + entry1 + " and " + entry2);
    }
    
    public static <K, V> ImmutableMap<K, V> copyOf(final Map<? extends K, ? extends V> map) {
        if (map instanceof ImmutableMap && !(map instanceof SortedMap)) {
            final ImmutableMap<K, V> kvMap = (ImmutableMap)map;
            if (!kvMap.isPartialView()) {
                return kvMap;
            }
        }
        else if (map instanceof EnumMap) {
            final ImmutableMap<K, V> kvMap = (ImmutableMap<K, V>)copyOfEnumMap((EnumMap<?, ?>)(EnumMap)map);
            return kvMap;
        }
        return copyOf((Iterable<? extends Entry<? extends K, ? extends V>>)map.entrySet());
    }
    
    public static <K, V> ImmutableMap<K, V> copyOf(final Iterable<? extends Entry<? extends K, ? extends V>> entries) {
        final Entry<K, V>[] entryArray = Iterables.toArray(entries, ImmutableMap.EMPTY_ENTRY_ARRAY);
        switch (entryArray.length) {
            case 0: {
                return of();
            }
            case 1: {
                final Entry<K, V> onlyEntry = Objects.requireNonNull(entryArray[0]);
                return of(onlyEntry.getKey(), onlyEntry.getValue());
            }
            default: {
                return RegularImmutableMap.fromEntries(entryArray);
            }
        }
    }
    
    private static <K extends Enum<K>, V> ImmutableMap<K, ? extends V> copyOfEnumMap(final EnumMap<?, ? extends V> original) {
        final EnumMap<K, V> copy = new EnumMap<K, V>((EnumMap<K, ? extends V>)original);
        for (final Entry<K, V> entry : copy.entrySet()) {
            CollectPreconditions.checkEntryNotNull(entry.getKey(), entry.getValue());
        }
        return ImmutableEnumMap.asImmutable((EnumMap<K, ? extends V>)copy);
    }
    
    ImmutableMap() {
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V put(final K k, final V v) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V putIfAbsent(final K key, final V value) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean replace(final K key, final V oldValue, final V newValue) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V replace(final K key, final V value) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V computeIfAbsent(final K key, final Function<? super K, ? extends V> mappingFunction) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V computeIfPresent(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V compute(final K key, final BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V merge(final K key, final V value, final BiFunction<? super V, ? super V, ? extends V> function) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void putAll(final Map<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void replaceAll(final BiFunction<? super K, ? super V, ? extends V> function) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final V remove(final Object o) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean remove(final Object key, final Object value) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void clear() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.get(key) != null;
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return this.values().contains(value);
    }
    
    @Override
    public abstract V get(final Object key);
    
    @Override
    public final V getOrDefault(final Object key, final V defaultValue) {
        final V result = this.get(key);
        if (result != null) {
            return result;
        }
        return defaultValue;
    }
    
    @Override
    public ImmutableSet<Entry<K, V>> entrySet() {
        final ImmutableSet<Entry<K, V>> result = this.entrySet;
        return (result == null) ? (this.entrySet = this.createEntrySet()) : result;
    }
    
    abstract ImmutableSet<Entry<K, V>> createEntrySet();
    
    @Override
    public ImmutableSet<K> keySet() {
        final ImmutableSet<K> result = this.keySet;
        return (result == null) ? (this.keySet = this.createKeySet()) : result;
    }
    
    abstract ImmutableSet<K> createKeySet();
    
    UnmodifiableIterator<K> keyIterator() {
        final UnmodifiableIterator<Entry<K, V>> entryIterator = this.entrySet().iterator();
        return new UnmodifiableIterator<K>() {
            @Override
            public boolean hasNext() {
                return entryIterator.hasNext();
            }
            
            @Override
            public K next() {
                return ((Entry)entryIterator.next()).getKey();
            }
        };
    }
    
    Spliterator<K> keySpliterator() {
        return CollectSpliterators.map(this.entrySet().spliterator(), (Function<? super Entry<K, V>, ? extends K>)Entry::getKey);
    }
    
    @Override
    public ImmutableCollection<V> values() {
        final ImmutableCollection<V> result = this.values;
        return (result == null) ? (this.values = this.createValues()) : result;
    }
    
    abstract ImmutableCollection<V> createValues();
    
    public ImmutableSetMultimap<K, V> asMultimap() {
        if (this.isEmpty()) {
            return (ImmutableSetMultimap<K, V>)ImmutableSetMultimap.of();
        }
        final ImmutableSetMultimap<K, V> result = this.multimapView;
        return (result == null) ? (this.multimapView = (ImmutableSetMultimap<K, V>)new ImmutableSetMultimap((ImmutableMap)new MapViewOfValuesAsSingletonSets(), this.size(), (Comparator)null)) : result;
    }
    
    @Override
    public boolean equals(final Object object) {
        return Maps.equalsImpl(this, object);
    }
    
    abstract boolean isPartialView();
    
    @Override
    public int hashCode() {
        return Sets.hashCodeImpl(this.entrySet());
    }
    
    boolean isHashCodeFast() {
        return false;
    }
    
    @Override
    public String toString() {
        return Maps.toStringImpl(this);
    }
    
    @J2ktIncompatible
    Object writeReplace() {
        return new ImmutableMap.SerializedForm(this);
    }
    
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
    
    static {
        EMPTY_ENTRY_ARRAY = new Entry[0];
    }
    
    @DoNotMock
    public static class Builder<K, V>
    {
        Comparator<? super V> valueComparator;
        Entry<K, V>[] entries;
        int size;
        boolean entriesUsed;
        
        public Builder() {
            this(4);
        }
        
        Builder(final int initialCapacity) {
            this.entries = new Entry[initialCapacity];
            this.size = 0;
            this.entriesUsed = false;
        }
        
        private void ensureCapacity(final int minCapacity) {
            if (minCapacity > this.entries.length) {
                this.entries = Arrays.copyOf(this.entries, ImmutableCollection.Builder.expandedCapacity(this.entries.length, minCapacity));
                this.entriesUsed = false;
            }
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> put(final K key, final V value) {
            this.ensureCapacity(this.size + 1);
            final Entry<K, V> entry = ImmutableMap.entryOf(key, value);
            this.entries[this.size++] = entry;
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> put(final Entry<? extends K, ? extends V> entry) {
            return (Builder<K, V>)this.put(entry.getKey(), entry.getValue());
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final Map<? extends K, ? extends V> map) {
            return this.putAll(map.entrySet());
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final Iterable<? extends Entry<? extends K, ? extends V>> entries) {
            if (entries instanceof Collection) {
                this.ensureCapacity(this.size + ((Collection)entries).size());
            }
            for (final Entry<? extends K, ? extends V> entry : entries) {
                this.put(entry);
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> orderEntriesByValue(final Comparator<? super V> valueComparator) {
            Preconditions.checkState(this.valueComparator == null, (Object)"valueComparator was already set");
            this.valueComparator = Preconditions.checkNotNull(valueComparator, (Object)"valueComparator");
            return this;
        }
        
        @CanIgnoreReturnValue
        Builder<K, V> combine(final Builder<K, V> other) {
            Preconditions.checkNotNull(other);
            this.ensureCapacity(this.size + other.size);
            System.arraycopy(other.entries, 0, this.entries, this.size, other.size);
            this.size += other.size;
            return this;
        }
        
        private ImmutableMap<K, V> build(final boolean throwIfDuplicateKeys) {
            switch (this.size) {
                case 0: {
                    return ImmutableMap.of();
                }
                case 1: {
                    final Entry<K, V> onlyEntry = Objects.requireNonNull(this.entries[0]);
                    return ImmutableMap.of(onlyEntry.getKey(), onlyEntry.getValue());
                }
                default: {
                    int localSize = this.size;
                    Entry<K, V>[] localEntries;
                    if (this.valueComparator == null) {
                        localEntries = this.entries;
                    }
                    else {
                        if (this.entriesUsed) {
                            this.entries = Arrays.copyOf(this.entries, this.size);
                        }
                        Entry<K, V>[] nonNullEntries = this.entries;
                        if (!throwIfDuplicateKeys) {
                            final Entry<K, V>[] lastEntryForEachKey = lastEntryForEachKey(nonNullEntries, this.size);
                            if (lastEntryForEachKey != null) {
                                nonNullEntries = lastEntryForEachKey;
                                localSize = lastEntryForEachKey.length;
                            }
                        }
                        Arrays.sort(nonNullEntries, 0, localSize, (Comparator<? super Entry<K, V>>)Ordering.from(this.valueComparator).onResultOf((com.google.common.base.Function<Entry<?, ? extends V>, ? extends V>)Maps.valueFunction()));
                        localEntries = nonNullEntries;
                    }
                    this.entriesUsed = true;
                    return RegularImmutableMap.fromEntryArray(localSize, localEntries, throwIfDuplicateKeys);
                }
            }
        }
        
        public ImmutableMap<K, V> build() {
            return this.buildOrThrow();
        }
        
        public ImmutableMap<K, V> buildOrThrow() {
            return this.build(true);
        }
        
        public ImmutableMap<K, V> buildKeepingLast() {
            return this.build(false);
        }
        
        @VisibleForTesting
        ImmutableMap<K, V> buildJdkBacked() {
            Preconditions.checkState(this.valueComparator == null, (Object)"buildJdkBacked is only for testing; can't use valueComparator");
            switch (this.size) {
                case 0: {
                    return ImmutableMap.of();
                }
                case 1: {
                    final Entry<K, V> onlyEntry = Objects.requireNonNull(this.entries[0]);
                    return ImmutableMap.of(onlyEntry.getKey(), onlyEntry.getValue());
                }
                default: {
                    this.entriesUsed = true;
                    return JdkBackedImmutableMap.create(this.size, (Entry[])this.entries, true);
                }
            }
        }
        
        private static <K, V> Entry<K, V>[] lastEntryForEachKey(final Entry<K, V>[] entries, final int size) {
            final Set<K> seen = new HashSet<K>();
            final BitSet dups = new BitSet();
            for (int i = size - 1; i >= 0; --i) {
                if (!seen.add(entries[i].getKey())) {
                    dups.set(i);
                }
            }
            if (dups.isEmpty()) {
                return null;
            }
            final Entry<K, V>[] newEntries = new Entry[size - dups.cardinality()];
            int inI = 0;
            int outI = 0;
            while (inI < size) {
                if (!dups.get(inI)) {
                    newEntries[outI++] = entries[inI];
                }
                ++inI;
            }
            return newEntries;
        }
    }
    
    abstract static class IteratorBasedImmutableMap<K, V> extends ImmutableMap<K, V>
    {
        abstract UnmodifiableIterator<Entry<K, V>> entryIterator();
        
        Spliterator<Entry<K, V>> entrySpliterator() {
            return Spliterators.spliterator((Iterator<? extends Entry<K, V>>)this.entryIterator(), (long)this.size(), 1297);
        }
        
        @Override
        ImmutableSet<K> createKeySet() {
            return (ImmutableSet<K>)new ImmutableMapKeySet((ImmutableMap<Object, Object>)this);
        }
        
        @Override
        ImmutableSet<Entry<K, V>> createEntrySet() {
            final class EntrySetImpl extends ImmutableMapEntrySet<K, V>
            {
                @Override
                ImmutableMap<K, V> map() {
                    return IteratorBasedImmutableMap.this;
                }
                
                @Override
                public UnmodifiableIterator<Entry<K, V>> iterator() {
                    return IteratorBasedImmutableMap.this.entryIterator();
                }
                
                @J2ktIncompatible
                @GwtIncompatible
                @Override
                Object writeReplace() {
                    return super.writeReplace();
                }
            }
            return (ImmutableSet<Entry<K, V>>)new EntrySetImpl();
        }
        
        @Override
        ImmutableCollection<V> createValues() {
            return (ImmutableCollection<V>)new ImmutableMapValues((ImmutableMap<Object, Object>)this);
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
    
    private final class MapViewOfValuesAsSingletonSets extends IteratorBasedImmutableMap<K, ImmutableSet<V>>
    {
        @Override
        public int size() {
            return ImmutableMap.this.size();
        }
        
        @Override
        ImmutableSet<K> createKeySet() {
            return ImmutableMap.this.keySet();
        }
        
        @Override
        public boolean containsKey(final Object key) {
            return ImmutableMap.this.containsKey(key);
        }
        
        @Override
        public ImmutableSet<V> get(final Object key) {
            final V outerValue = ImmutableMap.this.get(key);
            return (outerValue == null) ? null : ImmutableSet.of(outerValue);
        }
        
        @Override
        boolean isPartialView() {
            return ImmutableMap.this.isPartialView();
        }
        
        @Override
        public int hashCode() {
            return ImmutableMap.this.hashCode();
        }
        
        @Override
        boolean isHashCodeFast() {
            return ImmutableMap.this.isHashCodeFast();
        }
        
        @Override
        UnmodifiableIterator<Entry<K, ImmutableSet<V>>> entryIterator() {
            final Iterator<Entry<K, V>> backingIterator = ImmutableMap.this.entrySet().iterator();
            return (UnmodifiableIterator<Entry<K, ImmutableSet<V>>>)new MapViewOfValuesAsSingletonSets.ImmutableMap$MapViewOfValuesAsSingletonSets$1(this, (Iterator)backingIterator);
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
}
