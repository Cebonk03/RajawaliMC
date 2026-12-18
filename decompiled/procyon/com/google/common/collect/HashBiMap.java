// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.io.InvalidObjectException;
import java.util.NoSuchElementException;
import java.util.ConcurrentModificationException;
import java.util.AbstractMap;
import java.util.Collection;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.function.BiFunction;
import com.google.common.base.Preconditions;
import java.util.function.BiConsumer;
import java.util.Iterator;
import java.util.Set;
import java.util.Arrays;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Objects;
import java.util.Map;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.j2objc.annotations.Weak;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
public final class HashBiMap<K, V> extends Maps.IteratorBasedAbstractMap<K, V> implements BiMap<K, V>, Serializable
{
    private static final double LOAD_FACTOR = 1.0;
    private transient BiEntry<K, V>[] hashTableKToV;
    private transient BiEntry<K, V>[] hashTableVToK;
    @Weak
    private transient BiEntry<K, V> firstInKeyInsertionOrder;
    @Weak
    private transient BiEntry<K, V> lastInKeyInsertionOrder;
    private transient int size;
    private transient int mask;
    private transient int modCount;
    @LazyInit
    @RetainedWith
    private transient BiMap<V, K> inverse;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    public static <K, V> HashBiMap<K, V> create() {
        return create(16);
    }
    
    public static <K, V> HashBiMap<K, V> create(final int expectedSize) {
        return new HashBiMap<K, V>(expectedSize);
    }
    
    public static <K, V> HashBiMap<K, V> create(final Map<? extends K, ? extends V> map) {
        final HashBiMap<K, V> bimap = create(map.size());
        bimap.putAll((Map<?, ?>)map);
        return bimap;
    }
    
    private HashBiMap(final int expectedSize) {
        this.init(expectedSize);
    }
    
    private void init(final int expectedSize) {
        CollectPreconditions.checkNonnegative(expectedSize, "expectedSize");
        final int tableSize = Hashing.closedTableSize(expectedSize, 1.0);
        this.hashTableKToV = this.createTable(tableSize);
        this.hashTableVToK = this.createTable(tableSize);
        this.firstInKeyInsertionOrder = null;
        this.lastInKeyInsertionOrder = null;
        this.size = 0;
        this.mask = tableSize - 1;
        this.modCount = 0;
    }
    
    private void delete(final BiEntry<K, V> entry) {
        final int keyBucket = entry.keyHash & this.mask;
        BiEntry<K, V> prevBucketEntry = null;
        for (BiEntry<K, V> bucketEntry = this.hashTableKToV[keyBucket]; bucketEntry != entry; bucketEntry = bucketEntry.nextInKToVBucket) {
            prevBucketEntry = bucketEntry;
        }
        if (prevBucketEntry == null) {
            this.hashTableKToV[keyBucket] = entry.nextInKToVBucket;
        }
        else {
            prevBucketEntry.nextInKToVBucket = entry.nextInKToVBucket;
        }
        final int valueBucket = entry.valueHash & this.mask;
        prevBucketEntry = null;
        for (BiEntry<K, V> bucketEntry2 = this.hashTableVToK[valueBucket]; bucketEntry2 != entry; bucketEntry2 = bucketEntry2.nextInVToKBucket) {
            prevBucketEntry = bucketEntry2;
        }
        if (prevBucketEntry == null) {
            this.hashTableVToK[valueBucket] = entry.nextInVToKBucket;
        }
        else {
            prevBucketEntry.nextInVToKBucket = entry.nextInVToKBucket;
        }
        if (entry.prevInKeyInsertionOrder == null) {
            this.firstInKeyInsertionOrder = entry.nextInKeyInsertionOrder;
        }
        else {
            entry.prevInKeyInsertionOrder.nextInKeyInsertionOrder = entry.nextInKeyInsertionOrder;
        }
        if (entry.nextInKeyInsertionOrder == null) {
            this.lastInKeyInsertionOrder = entry.prevInKeyInsertionOrder;
        }
        else {
            entry.nextInKeyInsertionOrder.prevInKeyInsertionOrder = entry.prevInKeyInsertionOrder;
        }
        --this.size;
        ++this.modCount;
    }
    
    private void insert(final BiEntry<K, V> entry, final BiEntry<K, V> oldEntryForKey) {
        final int keyBucket = entry.keyHash & this.mask;
        entry.nextInKToVBucket = this.hashTableKToV[keyBucket];
        this.hashTableKToV[keyBucket] = entry;
        final int valueBucket = entry.valueHash & this.mask;
        entry.nextInVToKBucket = this.hashTableVToK[valueBucket];
        this.hashTableVToK[valueBucket] = entry;
        if (oldEntryForKey == null) {
            entry.prevInKeyInsertionOrder = this.lastInKeyInsertionOrder;
            entry.nextInKeyInsertionOrder = null;
            if (this.lastInKeyInsertionOrder == null) {
                this.firstInKeyInsertionOrder = entry;
            }
            else {
                this.lastInKeyInsertionOrder.nextInKeyInsertionOrder = entry;
            }
            this.lastInKeyInsertionOrder = entry;
        }
        else {
            entry.prevInKeyInsertionOrder = oldEntryForKey.prevInKeyInsertionOrder;
            if (entry.prevInKeyInsertionOrder == null) {
                this.firstInKeyInsertionOrder = entry;
            }
            else {
                entry.prevInKeyInsertionOrder.nextInKeyInsertionOrder = entry;
            }
            entry.nextInKeyInsertionOrder = oldEntryForKey.nextInKeyInsertionOrder;
            if (entry.nextInKeyInsertionOrder == null) {
                this.lastInKeyInsertionOrder = entry;
            }
            else {
                entry.nextInKeyInsertionOrder.prevInKeyInsertionOrder = entry;
            }
        }
        ++this.size;
        ++this.modCount;
    }
    
    private BiEntry<K, V> seekByKey(final Object key, final int keyHash) {
        for (BiEntry<K, V> entry = this.hashTableKToV[keyHash & this.mask]; entry != null; entry = entry.nextInKToVBucket) {
            if (keyHash == entry.keyHash && Objects.equals(key, entry.getKey())) {
                return entry;
            }
        }
        return null;
    }
    
    private BiEntry<K, V> seekByValue(final Object value, final int valueHash) {
        for (BiEntry<K, V> entry = this.hashTableVToK[valueHash & this.mask]; entry != null; entry = entry.nextInVToKBucket) {
            if (valueHash == entry.valueHash && Objects.equals(value, entry.getValue())) {
                return entry;
            }
        }
        return null;
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.seekByKey(key, Hashing.smearedHash(key)) != null;
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return this.seekByValue(value, Hashing.smearedHash(value)) != null;
    }
    
    @Override
    public V get(final Object key) {
        return Maps.valueOrNull(this.seekByKey(key, Hashing.smearedHash(key)));
    }
    
    @CanIgnoreReturnValue
    @Override
    public V put(@ParametricNullness final K key, @ParametricNullness final V value) {
        return this.put(key, value, false);
    }
    
    private V put(@ParametricNullness final K key, @ParametricNullness final V value, final boolean force) {
        final int keyHash = Hashing.smearedHash(key);
        final int valueHash = Hashing.smearedHash(value);
        final BiEntry<K, V> oldEntryForKey = this.seekByKey(key, keyHash);
        if (oldEntryForKey != null && valueHash == oldEntryForKey.valueHash && Objects.equals(value, oldEntryForKey.getValue())) {
            return value;
        }
        final BiEntry<K, V> oldEntryForValue = this.seekByValue(value, valueHash);
        if (oldEntryForValue != null) {
            if (!force) {
                throw new IllegalArgumentException("value already present: " + value);
            }
            this.delete(oldEntryForValue);
        }
        final BiEntry<K, V> newEntry = new BiEntry<K, V>(key, keyHash, value, valueHash);
        if (oldEntryForKey != null) {
            this.delete(oldEntryForKey);
            this.insert(newEntry, oldEntryForKey);
            oldEntryForKey.prevInKeyInsertionOrder = null;
            oldEntryForKey.nextInKeyInsertionOrder = null;
            return oldEntryForKey.getValue();
        }
        this.insert(newEntry, null);
        this.rehashIfNecessary();
        return null;
    }
    
    @CanIgnoreReturnValue
    @Override
    public V forcePut(@ParametricNullness final K key, @ParametricNullness final V value) {
        return this.put(key, value, true);
    }
    
    @CanIgnoreReturnValue
    private K putInverse(@ParametricNullness final V value, @ParametricNullness final K key, final boolean force) {
        final int valueHash = Hashing.smearedHash(value);
        final int keyHash = Hashing.smearedHash(key);
        final BiEntry<K, V> oldEntryForValue = this.seekByValue(value, valueHash);
        final BiEntry<K, V> oldEntryForKey = this.seekByKey(key, keyHash);
        if (oldEntryForValue != null && keyHash == oldEntryForValue.keyHash && Objects.equals(key, oldEntryForValue.getKey())) {
            return key;
        }
        if (oldEntryForKey != null && !force) {
            throw new IllegalArgumentException("key already present: " + key);
        }
        if (oldEntryForValue != null) {
            this.delete(oldEntryForValue);
        }
        if (oldEntryForKey != null) {
            this.delete(oldEntryForKey);
        }
        final BiEntry<K, V> newEntry = new BiEntry<K, V>(key, keyHash, value, valueHash);
        this.insert(newEntry, oldEntryForKey);
        if (oldEntryForKey != null) {
            oldEntryForKey.prevInKeyInsertionOrder = null;
            oldEntryForKey.nextInKeyInsertionOrder = null;
        }
        if (oldEntryForValue != null) {
            oldEntryForValue.prevInKeyInsertionOrder = null;
            oldEntryForValue.nextInKeyInsertionOrder = null;
        }
        this.rehashIfNecessary();
        return Maps.keyOrNull(oldEntryForValue);
    }
    
    private void rehashIfNecessary() {
        final BiEntry<K, V>[] oldKToV = this.hashTableKToV;
        if (Hashing.needsResizing(this.size, oldKToV.length, 1.0)) {
            final int newTableSize = oldKToV.length * 2;
            this.hashTableKToV = this.createTable(newTableSize);
            this.hashTableVToK = this.createTable(newTableSize);
            this.mask = newTableSize - 1;
            this.size = 0;
            for (BiEntry<K, V> entry = this.firstInKeyInsertionOrder; entry != null; entry = entry.nextInKeyInsertionOrder) {
                this.insert(entry, entry);
            }
            ++this.modCount;
        }
    }
    
    private BiEntry<K, V>[] createTable(final int length) {
        return new BiEntry[length];
    }
    
    @CanIgnoreReturnValue
    @Override
    public V remove(final Object key) {
        final BiEntry<K, V> entry = this.seekByKey(key, Hashing.smearedHash(key));
        if (entry == null) {
            return null;
        }
        this.delete(entry);
        entry.prevInKeyInsertionOrder = null;
        entry.nextInKeyInsertionOrder = null;
        return entry.getValue();
    }
    
    @Override
    public void clear() {
        this.size = 0;
        Arrays.fill(this.hashTableKToV, null);
        Arrays.fill(this.hashTableVToK, null);
        this.firstInKeyInsertionOrder = null;
        this.lastInKeyInsertionOrder = null;
        ++this.modCount;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public Set<K> keySet() {
        return (Set<K>)new HashBiMap.KeySet(this);
    }
    
    @Override
    public Set<V> values() {
        return this.inverse().keySet();
    }
    
    @Override
    Iterator<Map.Entry<K, V>> entryIterator() {
        return (Iterator<Map.Entry<K, V>>)new HashBiMap.HashBiMap$1(this);
    }
    
    @Override
    public void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        for (BiEntry<K, V> entry = this.firstInKeyInsertionOrder; entry != null; entry = entry.nextInKeyInsertionOrder) {
            action.accept(entry.getKey(), entry.getValue());
        }
    }
    
    @Override
    public void replaceAll(final BiFunction<? super K, ? super V, ? extends V> function) {
        Preconditions.checkNotNull(function);
        final BiEntry<K, V> oldFirst = this.firstInKeyInsertionOrder;
        this.clear();
        for (BiEntry<K, V> entry = oldFirst; entry != null; entry = entry.nextInKeyInsertionOrder) {
            this.put(entry.getKey(), function.apply(entry.getKey(), entry.getValue()));
        }
    }
    
    @Override
    public BiMap<V, K> inverse() {
        final BiMap<V, K> result = this.inverse;
        return (result == null) ? (this.inverse = new Inverse((HashBiMap.HashBiMap$1)null)) : result;
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void writeObject(final ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
        Serialization.writeMap((Map)this, stream);
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final int size = Serialization.readCount(stream);
        this.init(16);
        Serialization.populateMap((Map)this, stream, size);
    }
    
    static final class BiEntry<K, V> extends SimpleImmutableEntry<K, V>
    {
        final int keyHash;
        final int valueHash;
        BiEntry<K, V> nextInKToVBucket;
        @Weak
        BiEntry<K, V> nextInVToKBucket;
        @Weak
        BiEntry<K, V> nextInKeyInsertionOrder;
        @Weak
        BiEntry<K, V> prevInKeyInsertionOrder;
        
        BiEntry(@ParametricNullness final K key, final int keyHash, @ParametricNullness final V value, final int valueHash) {
            super(key, value);
            this.keyHash = keyHash;
            this.valueHash = valueHash;
        }
    }
    
    private abstract class Itr<T> implements Iterator<T>
    {
        BiEntry<K, V> next;
        BiEntry<K, V> toRemove;
        int expectedModCount;
        int remaining;
        
        private Itr() {
            this.next = HashBiMap.this.firstInKeyInsertionOrder;
            this.toRemove = null;
            this.expectedModCount = HashBiMap.this.modCount;
            this.remaining = HashBiMap.this.size();
        }
        
        @Override
        public boolean hasNext() {
            if (HashBiMap.this.modCount != this.expectedModCount) {
                throw new ConcurrentModificationException();
            }
            return this.next != null && this.remaining > 0;
        }
        
        @Override
        public T next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            final BiEntry<K, V> entry = Objects.requireNonNull(this.next);
            this.next = entry.nextInKeyInsertionOrder;
            this.toRemove = entry;
            --this.remaining;
            return this.output(entry);
        }
        
        @Override
        public void remove() {
            if (HashBiMap.this.modCount != this.expectedModCount) {
                throw new ConcurrentModificationException();
            }
            if (this.toRemove == null) {
                throw new IllegalStateException("no calls to next() since the last call to remove()");
            }
            HashBiMap.this.delete(this.toRemove);
            this.expectedModCount = HashBiMap.this.modCount;
            this.toRemove = null;
        }
        
        abstract T output(final BiEntry<K, V> entry);
    }
    
    private final class Inverse extends Maps.IteratorBasedAbstractMap<V, K> implements BiMap<V, K>, Serializable
    {
        BiMap<K, V> forward() {
            return HashBiMap.this;
        }
        
        @Override
        public int size() {
            return HashBiMap.this.size;
        }
        
        @Override
        public void clear() {
            this.forward().clear();
        }
        
        @Override
        public boolean containsKey(final Object value) {
            return this.forward().containsValue(value);
        }
        
        @Override
        public K get(final Object value) {
            return Maps.keyOrNull((Map.Entry<K, ?>)HashBiMap.this.seekByValue(value, Hashing.smearedHash(value)));
        }
        
        @CanIgnoreReturnValue
        @Override
        public K put(@ParametricNullness final V value, @ParametricNullness final K key) {
            return (K)HashBiMap.this.putInverse(value, key, false);
        }
        
        @Override
        public K forcePut(@ParametricNullness final V value, @ParametricNullness final K key) {
            return (K)HashBiMap.this.putInverse(value, key, true);
        }
        
        @Override
        public K remove(final Object value) {
            final BiEntry<K, V> entry = HashBiMap.this.seekByValue(value, Hashing.smearedHash(value));
            if (entry == null) {
                return null;
            }
            HashBiMap.this.delete(entry);
            entry.prevInKeyInsertionOrder = null;
            entry.nextInKeyInsertionOrder = null;
            return entry.getKey();
        }
        
        @Override
        public BiMap<K, V> inverse() {
            return this.forward();
        }
        
        @Override
        public Set<V> keySet() {
            return (Set<V>)new InverseKeySet();
        }
        
        @Override
        public Set<K> values() {
            return this.forward().keySet();
        }
        
        @Override
        Iterator<Map.Entry<V, K>> entryIterator() {
            return (Iterator<Map.Entry<V, K>>)new Inverse.HashBiMap$Inverse$1(this);
        }
        
        @Override
        public void forEach(final BiConsumer<? super V, ? super K> action) {
            Preconditions.checkNotNull(action);
            HashBiMap.this.forEach((k, v) -> action.accept(v, k));
        }
        
        @Override
        public void replaceAll(final BiFunction<? super V, ? super K, ? extends K> function) {
            Preconditions.checkNotNull(function);
            final BiEntry<K, V> oldFirst = HashBiMap.this.firstInKeyInsertionOrder;
            this.clear();
            for (BiEntry<K, V> entry = oldFirst; entry != null; entry = entry.nextInKeyInsertionOrder) {
                this.put(entry.getValue(), function.apply(entry.getValue(), entry.getKey()));
            }
        }
        
        Object writeReplace() {
            return new HashBiMap.InverseSerializedForm(HashBiMap.this);
        }
        
        @GwtIncompatible
        @J2ktIncompatible
        private void readObject(final ObjectInputStream in) throws InvalidObjectException {
            throw new InvalidObjectException("Use InverseSerializedForm");
        }
        
        private final class InverseKeySet extends Maps.KeySet<V, K>
        {
            InverseKeySet() {
                super(Inverse.this);
            }
            
            @Override
            public boolean remove(final Object o) {
                final BiEntry<K, V> entry = HashBiMap.this.seekByValue(o, Hashing.smearedHash(o));
                if (entry == null) {
                    return false;
                }
                HashBiMap.this.delete(entry);
                return true;
            }
            
            @Override
            public Iterator<V> iterator() {
                return new Itr<V>() {
                    @ParametricNullness
                    @Override
                    V output(final BiEntry<K, V> entry) {
                        return entry.getValue();
                    }
                };
            }
        }
    }
}
