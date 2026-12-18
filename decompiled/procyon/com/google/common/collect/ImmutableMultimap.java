// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.j2objc.annotations.Weak;
import java.util.Arrays;
import java.util.Comparator;
import com.google.errorprone.annotations.DoNotMock;
import com.google.common.base.Preconditions;
import java.util.function.BiConsumer;
import java.util.Spliterator;
import java.util.Objects;
import java.util.Iterator;
import java.util.Collection;
import java.util.Set;
import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Map;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
public abstract class ImmutableMultimap<K, V> extends BaseImmutableMultimap<K, V> implements Serializable
{
    final transient ImmutableMap<K, ? extends ImmutableCollection<V>> map;
    final transient int size;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    public static <K, V> ImmutableMultimap<K, V> of() {
        return (ImmutableMultimap<K, V>)ImmutableListMultimap.of();
    }
    
    public static <K, V> ImmutableMultimap<K, V> of(final K k1, final V v1) {
        return ImmutableListMultimap.of(k1, v1);
    }
    
    public static <K, V> ImmutableMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2) {
        return ImmutableListMultimap.of(k1, v1, k2, v2);
    }
    
    public static <K, V> ImmutableMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3) {
        return ImmutableListMultimap.of(k1, v1, k2, v2, k3, v3);
    }
    
    public static <K, V> ImmutableMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4) {
        return ImmutableListMultimap.of(k1, v1, k2, v2, k3, v3, k4, v4);
    }
    
    public static <K, V> ImmutableMultimap<K, V> of(final K k1, final V v1, final K k2, final V v2, final K k3, final V v3, final K k4, final V v4, final K k5, final V v5) {
        return ImmutableListMultimap.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
    }
    
    public static <K, V> Builder<K, V> builder() {
        return new Builder<K, V>();
    }
    
    public static <K, V> Builder<K, V> builderWithExpectedKeys(final int expectedKeys) {
        CollectPreconditions.checkNonnegative(expectedKeys, "expectedKeys");
        return new Builder<K, V>(expectedKeys);
    }
    
    public static <K, V> ImmutableMultimap<K, V> copyOf(final Multimap<? extends K, ? extends V> multimap) {
        if (multimap instanceof ImmutableMultimap) {
            final ImmutableMultimap<K, V> kvMultimap = (ImmutableMultimap)multimap;
            if (!kvMultimap.isPartialView()) {
                return kvMultimap;
            }
        }
        return (ImmutableMultimap<K, V>)ImmutableListMultimap.copyOf((Multimap<?, ?>)multimap);
    }
    
    public static <K, V> ImmutableMultimap<K, V> copyOf(final Iterable<? extends Map.Entry<? extends K, ? extends V>> entries) {
        return (ImmutableMultimap<K, V>)ImmutableListMultimap.copyOf((Iterable<? extends Map.Entry<?, ?>>)entries);
    }
    
    ImmutableMultimap(final ImmutableMap<K, ? extends ImmutableCollection<V>> map, final int size) {
        this.map = map;
        this.size = size;
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public ImmutableCollection<V> removeAll(final Object key) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public ImmutableCollection<V> replaceValues(final K key, final Iterable<? extends V> values) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final void clear() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public abstract ImmutableCollection<V> get(final K key);
    
    public abstract ImmutableMultimap<V, K> inverse();
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean put(final K key, final V value) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean putAll(final K key, final Iterable<? extends V> values) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean putAll(final Multimap<? extends K, ? extends V> multimap) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean remove(final Object key, final Object value) {
        throw new UnsupportedOperationException();
    }
    
    boolean isPartialView() {
        return this.map.isPartialView();
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.map.containsKey(key);
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return value != null && super.containsValue(value);
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public ImmutableSet<K> keySet() {
        return this.map.keySet();
    }
    
    @Override
    Set<K> createKeySet() {
        throw new AssertionError((Object)"unreachable");
    }
    
    @Override
    public ImmutableMap<K, Collection<V>> asMap() {
        return (ImmutableMap<K, Collection<V>>)this.map;
    }
    
    @Override
    Map<K, Collection<V>> createAsMap() {
        throw new AssertionError((Object)"should never be called");
    }
    
    @Override
    public ImmutableCollection<Map.Entry<K, V>> entries() {
        return (ImmutableCollection)super.entries();
    }
    
    @Override
    ImmutableCollection<Map.Entry<K, V>> createEntries() {
        return (ImmutableCollection<Map.Entry<K, V>>)new EntryCollection((ImmutableMultimap<Object, Object>)this);
    }
    
    @Override
    UnmodifiableIterator<Map.Entry<K, V>> entryIterator() {
        return new UnmodifiableIterator<Map.Entry<K, V>>() {
            final Iterator<? extends Map.Entry<K, ? extends ImmutableCollection<V>>> asMapItr = ImmutableMultimap.this.map.entrySet().iterator();
            K currentKey = null;
            Iterator<V> valueItr = Iterators.emptyIterator();
            
            @Override
            public boolean hasNext() {
                return this.valueItr.hasNext() || this.asMapItr.hasNext();
            }
            
            @Override
            public Map.Entry<K, V> next() {
                if (!this.valueItr.hasNext()) {
                    final Map.Entry<K, ? extends ImmutableCollection<V>> entry = (Map.Entry<K, ? extends ImmutableCollection<V>>)this.asMapItr.next();
                    this.currentKey = entry.getKey();
                    this.valueItr = ((ImmutableCollection)entry.getValue()).iterator();
                }
                return Maps.immutableEntry((K)Objects.requireNonNull((K)this.currentKey), this.valueItr.next());
            }
        };
    }
    
    @Override
    Spliterator<Map.Entry<K, V>> entrySpliterator() {
        return CollectSpliterators.flatMap(this.asMap().entrySet().spliterator(), keyToValueCollectionEntry -> {
            final K key = keyToValueCollectionEntry.getKey();
            final Collection<V> valueCollection = keyToValueCollectionEntry.getValue();
            return CollectSpliterators.map(valueCollection.spliterator(), value -> Maps.immutableEntry(key, value));
        }, 0x40 | ((this instanceof SetMultimap) ? 1 : 0), this.size());
    }
    
    @Override
    public void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        this.asMap().forEach((key, valueCollection) -> valueCollection.forEach(value -> action.accept(key, value)));
    }
    
    @Override
    public ImmutableMultiset<K> keys() {
        return (ImmutableMultiset)super.keys();
    }
    
    @Override
    ImmutableMultiset<K> createKeys() {
        return new Keys();
    }
    
    @Override
    public ImmutableCollection<V> values() {
        return (ImmutableCollection)super.values();
    }
    
    @Override
    ImmutableCollection<V> createValues() {
        return (ImmutableCollection<V>)new Values((ImmutableMultimap<Object, Object>)this);
    }
    
    @Override
    UnmodifiableIterator<V> valueIterator() {
        return new UnmodifiableIterator<V>() {
            final Iterator<? extends ImmutableCollection<V>> valueCollectionItr = ImmutableMultimap.this.map.values().iterator();
            Iterator<V> valueItr = Iterators.emptyIterator();
            
            @Override
            public boolean hasNext() {
                return this.valueItr.hasNext() || this.valueCollectionItr.hasNext();
            }
            
            @Override
            public V next() {
                if (!this.valueItr.hasNext()) {
                    this.valueItr = ((ImmutableCollection)this.valueCollectionItr.next()).iterator();
                }
                return this.valueItr.next();
            }
        };
    }
    
    @DoNotMock
    public static class Builder<K, V>
    {
        Map<K, ImmutableCollection.Builder<V>> builderMap;
        Comparator<? super K> keyComparator;
        Comparator<? super V> valueComparator;
        int expectedValuesPerKey;
        
        public Builder() {
            this.expectedValuesPerKey = 4;
        }
        
        Builder(final int expectedKeys) {
            this.expectedValuesPerKey = 4;
            if (expectedKeys > 0) {
                this.builderMap = Platform.preservesInsertionOrderOnPutsMapWithExpectedSize(expectedKeys);
            }
        }
        
        Map<K, ImmutableCollection.Builder<V>> ensureBuilderMapNonNull() {
            Map<K, ImmutableCollection.Builder<V>> result = this.builderMap;
            if (result == null) {
                result = Platform.preservesInsertionOrderOnPutsMap();
                this.builderMap = result;
            }
            return result;
        }
        
        ImmutableCollection.Builder<V> newValueCollectionBuilderWithExpectedSize(final int expectedSize) {
            return (ImmutableCollection.Builder<V>)ImmutableList.builderWithExpectedSize(expectedSize);
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> expectedValuesPerKey(final int expectedValuesPerKey) {
            CollectPreconditions.checkNonnegative(expectedValuesPerKey, "expectedValuesPerKey");
            this.expectedValuesPerKey = Math.max(expectedValuesPerKey, 1);
            return this;
        }
        
        int expectedValueCollectionSize(final int defaultExpectedValues, final Iterable<?> values) {
            if (values instanceof Collection) {
                final Collection<?> collection = (Collection)values;
                return Math.max(defaultExpectedValues, collection.size());
            }
            return defaultExpectedValues;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> put(final K key, final V value) {
            CollectPreconditions.checkEntryNotNull(key, value);
            ImmutableCollection.Builder<V> valuesBuilder = this.ensureBuilderMapNonNull().get(key);
            if (valuesBuilder == null) {
                valuesBuilder = this.newValueCollectionBuilderWithExpectedSize(this.expectedValuesPerKey);
                this.ensureBuilderMapNonNull().put(key, valuesBuilder);
            }
            valuesBuilder.add(value);
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> put(final Map.Entry<? extends K, ? extends V> entry) {
            return (Builder<K, V>)this.put(entry.getKey(), entry.getValue());
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final Iterable<? extends Map.Entry<? extends K, ? extends V>> entries) {
            for (final Map.Entry<? extends K, ? extends V> entry : entries) {
                this.put(entry);
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final K key, final Iterable<? extends V> values) {
            if (key == null) {
                throw new NullPointerException("null key in entry: null=" + Iterables.toString(values));
            }
            final Iterator<? extends V> valuesItr = values.iterator();
            if (!valuesItr.hasNext()) {
                return this;
            }
            ImmutableCollection.Builder<V> valuesBuilder = this.ensureBuilderMapNonNull().get(key);
            if (valuesBuilder == null) {
                valuesBuilder = this.newValueCollectionBuilderWithExpectedSize(this.expectedValueCollectionSize(this.expectedValuesPerKey, values));
                this.ensureBuilderMapNonNull().put(key, valuesBuilder);
            }
            while (valuesItr.hasNext()) {
                final V value = (V)valuesItr.next();
                CollectPreconditions.checkEntryNotNull(key, value);
                valuesBuilder.add(value);
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final K key, final V... values) {
            return this.putAll(key, (Iterable<? extends V>)Arrays.asList(values));
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> putAll(final Multimap<? extends K, ? extends V> multimap) {
            for (final Map.Entry<? extends K, ? extends Collection<? extends V>> entry : multimap.asMap().entrySet()) {
                this.putAll(entry.getKey(), (Iterable<? extends V>)entry.getValue());
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> orderKeysBy(final Comparator<? super K> keyComparator) {
            this.keyComparator = Preconditions.checkNotNull(keyComparator);
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<K, V> orderValuesBy(final Comparator<? super V> valueComparator) {
            this.valueComparator = Preconditions.checkNotNull(valueComparator);
            return this;
        }
        
        @CanIgnoreReturnValue
        Builder<K, V> combine(final Builder<K, V> other) {
            if (other.builderMap != null) {
                for (final Map.Entry<K, ImmutableCollection.Builder<V>> entry : other.builderMap.entrySet()) {
                    this.putAll(entry.getKey(), entry.getValue().build());
                }
            }
            return this;
        }
        
        public ImmutableMultimap<K, V> build() {
            if (this.builderMap == null) {
                return (ImmutableMultimap<K, V>)ImmutableListMultimap.of();
            }
            Collection<Map.Entry<K, ImmutableCollection.Builder<V>>> mapEntries = this.builderMap.entrySet();
            if (this.keyComparator != null) {
                mapEntries = Ordering.from(this.keyComparator).onKeys().immutableSortedCopy(mapEntries);
            }
            return (ImmutableMultimap<K, V>)ImmutableListMultimap.fromMapBuilderEntries((Collection<? extends Map.Entry<Object, ImmutableCollection.Builder<Object>>>)mapEntries, (Comparator<? super Object>)this.valueComparator);
        }
    }
    
    private static final class EntryCollection<K, V> extends ImmutableCollection<Map.Entry<K, V>>
    {
        @Weak
        final ImmutableMultimap<K, V> multimap;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        EntryCollection(final ImmutableMultimap<K, V> multimap) {
            this.multimap = multimap;
        }
        
        @Override
        public UnmodifiableIterator<Map.Entry<K, V>> iterator() {
            return this.multimap.entryIterator();
        }
        
        @Override
        boolean isPartialView() {
            return this.multimap.isPartialView();
        }
        
        @Override
        public int size() {
            return this.multimap.size();
        }
        
        @Override
        public boolean contains(final Object object) {
            if (object instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)object;
                return this.multimap.containsEntry();
            }
            return false;
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
    
    private final class Keys extends ImmutableMultiset<K>
    {
        @Override
        public boolean contains(final Object object) {
            return ImmutableMultimap.this.containsKey(object);
        }
        
        @Override
        public int count(final Object element) {
            final Collection<V> values = (Collection<V>)ImmutableMultimap.this.map.get(element);
            return (values == null) ? 0 : values.size();
        }
        
        @Override
        public ImmutableSet<K> elementSet() {
            return ImmutableMultimap.this.keySet();
        }
        
        @Override
        public int size() {
            return ImmutableMultimap.this.size();
        }
        
        @Override
        Multiset.Entry<K> getEntry(final int index) {
            final Map.Entry<K, ? extends Collection<V>> entry = ImmutableMultimap.this.map.entrySet().asList().get(index);
            return (Multiset.Entry<K>)Multisets.immutableEntry((Object)entry.getKey(), ((Collection)entry.getValue()).size());
        }
        
        @Override
        boolean isPartialView() {
            return true;
        }
        
        @GwtIncompatible
        @J2ktIncompatible
        @Override
        Object writeReplace() {
            return new ImmutableMultimap.KeysSerializedForm(ImmutableMultimap.this);
        }
        
        @GwtIncompatible
        @J2ktIncompatible
        private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
            throw new InvalidObjectException("Use KeysSerializedForm");
        }
    }
    
    private static final class Values<K, V> extends ImmutableCollection<V>
    {
        @Weak
        private final transient ImmutableMultimap<K, V> multimap;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        Values(final ImmutableMultimap<K, V> multimap) {
            this.multimap = multimap;
        }
        
        @Override
        public boolean contains(final Object object) {
            return this.multimap.containsValue(object);
        }
        
        @Override
        public UnmodifiableIterator<V> iterator() {
            return this.multimap.valueIterator();
        }
        
        @GwtIncompatible
        @Override
        int copyIntoArray(final Object[] dst, int offset) {
            for (final ImmutableCollection<V> valueCollection : this.multimap.map.values()) {
                offset = valueCollection.copyIntoArray(dst, offset);
            }
            return offset;
        }
        
        @Override
        public int size() {
            return this.multimap.size();
        }
        
        @Override
        boolean isPartialView() {
            return true;
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
}
