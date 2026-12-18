// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Arrays;
import com.google.common.base.Preconditions;
import java.util.function.Consumer;
import java.util.AbstractMap;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.function.Function;
import java.util.Spliterators;
import java.util.Spliterator;
import java.util.Iterator;
import java.util.Map;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Collection;
import java.util.Set;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class LinkedHashMultimap<K, V> extends AbstractSetMultimap<K, V>
{
    private static final int DEFAULT_KEY_CAPACITY = 16;
    private static final int DEFAULT_VALUE_SET_CAPACITY = 2;
    @VisibleForTesting
    static final double VALUE_SET_LOAD_FACTOR = 1.0;
    @VisibleForTesting
    transient int valueSetCapacity;
    private transient MultimapIterationChain<K, V> multimapIterationChain;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 1L;
    
    public static <K, V> LinkedHashMultimap<K, V> create() {
        return new LinkedHashMultimap<K, V>(16, 2);
    }
    
    public static <K, V> LinkedHashMultimap<K, V> create(final int expectedKeys, final int expectedValuesPerKey) {
        return new LinkedHashMultimap<K, V>(Maps.capacity(expectedKeys), Maps.capacity(expectedValuesPerKey));
    }
    
    public static <K, V> LinkedHashMultimap<K, V> create(final Multimap<? extends K, ? extends V> multimap) {
        final LinkedHashMultimap<K, V> result = create(multimap.keySet().size(), 2);
        result.putAll();
        return result;
    }
    
    private LinkedHashMultimap(final int keyCapacity, final int valueSetCapacity) {
        super(Platform.newLinkedHashMapWithExpectedSize(keyCapacity));
        this.multimapIterationChain = new MultimapIterationChain<K, V>(null);
        CollectPreconditions.checkNonnegative(valueSetCapacity, "expectedValuesPerKey");
        this.valueSetCapacity = valueSetCapacity;
    }
    
    @Override
    Set<V> createCollection() {
        return Platform.newLinkedHashSetWithExpectedSize(this.valueSetCapacity);
    }
    
    @Override
    Collection<V> createCollection(@ParametricNullness final K key) {
        return new ValueSet(key, this.valueSetCapacity);
    }
    
    @CanIgnoreReturnValue
    @Override
    public Set<V> replaceValues(@ParametricNullness final K key, final Iterable<? extends V> values) {
        return super.replaceValues(key, values);
    }
    
    @Override
    public Set<Map.Entry<K, V>> entries() {
        return super.entries();
    }
    
    @Override
    public Set<K> keySet() {
        return super.keySet();
    }
    
    @Override
    public Collection<V> values() {
        return super.values();
    }
    
    @Override
    Iterator<Map.Entry<K, V>> entryIterator() {
        return (Iterator<Map.Entry<K, V>>)new LinkedHashMultimap.LinkedHashMultimap$1(this);
    }
    
    @Override
    Spliterator<Map.Entry<K, V>> entrySpliterator() {
        return Spliterators.spliterator((Collection<? extends Map.Entry<K, V>>)this.entries(), 17);
    }
    
    @Override
    Iterator<V> valueIterator() {
        return Maps.valueIterator(this.entryIterator());
    }
    
    @Override
    Spliterator<V> valueSpliterator() {
        return CollectSpliterators.map(this.entrySpliterator(), (Function<? super Map.Entry<K, V>, ? extends V>)Map.Entry::getValue);
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void writeObject(final ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
        stream.writeInt(this.keySet().size());
        for (final K key : this.keySet()) {
            stream.writeObject(key);
        }
        stream.writeInt(this.size());
        for (final Map.Entry<K, V> entry : this.entries()) {
            stream.writeObject(entry.getKey());
            stream.writeObject(entry.getValue());
        }
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        this.multimapIterationChain = new MultimapIterationChain<K, V>(null);
        this.valueSetCapacity = 2;
        final int distinctKeys = stream.readInt();
        final Map<K, Collection<V>> map = Platform.newLinkedHashMapWithExpectedSize(12);
        for (int i = 0; i < distinctKeys; ++i) {
            final K key = (K)stream.readObject();
            map.put(key, this.createCollection(key));
        }
        for (int entries = stream.readInt(), j = 0; j < entries; ++j) {
            final K key2 = (K)stream.readObject();
            final V value = (V)stream.readObject();
            Objects.requireNonNull(map.get(key2)).add(value);
        }
        this.setMap(map);
    }
    
    @VisibleForTesting
    static final class ValueEntry<K, V> extends AbstractMap.SimpleImmutableEntry<K, V>
    {
        final int smearedValueHash;
        ValueEntry<K, V> nextInValueBucket;
        private ValueEntry<K, V> predecessorInValueSet;
        private ValueEntry<K, V> successorInValueSet;
        private ValueEntry<K, V> predecessorInMultimap;
        private ValueEntry<K, V> successorInMultimap;
        
        ValueEntry(@ParametricNullness final K key, @ParametricNullness final V value, final int smearedValueHash, final ValueEntry<K, V> nextInValueBucket) {
            super(key, value);
            this.smearedValueHash = smearedValueHash;
            this.nextInValueBucket = nextInValueBucket;
        }
        
        boolean matchesValue(final Object v, final int smearedVHash) {
            return this.smearedValueHash == smearedVHash && Objects.equals(this.getValue(), v);
        }
    }
    
    @VisibleForTesting
    final class ValueSet extends Sets.ImprovedAbstractSet<V>
    {
        @ParametricNullness
        private final K key;
        @VisibleForTesting
        ValueEntry<K, V>[] hashTable;
        private int size;
        private int modCount;
        private ValueEntry<K, V> firstEntry;
        private ValueEntry<K, V> lastEntry;
        
        ValueSet(final K key, final int expectedValues) {
            this.size = 0;
            this.modCount = 0;
            this.key = key;
            final int tableSize = Hashing.closedTableSize(expectedValues, 1.0);
            final ValueEntry<K, V>[] hashTable = new ValueEntry[tableSize];
            this.hashTable = hashTable;
        }
        
        private void succeedsInValueSet(final ValueEntry<K, V> pred, final ValueEntry<K, V> succ) {
            if (pred == null) {
                this.firstEntry = succ;
            }
            else {
                ((ValueEntry<Object, Object>)pred).successorInValueSet = (ValueEntry<Object, Object>)succ;
            }
            if (succ == null) {
                this.lastEntry = pred;
            }
            else {
                ((ValueEntry<Object, Object>)succ).predecessorInValueSet = (ValueEntry<Object, Object>)pred;
            }
        }
        
        private void deleteFromValueSet(final ValueEntry<K, V> entry) {
            this.succeedsInValueSet(((ValueEntry<Object, Object>)entry).predecessorInValueSet, ((ValueEntry<Object, Object>)entry).successorInValueSet);
        }
        
        private void appendToValueSet(final ValueEntry<K, V> newEntry) {
            this.succeedsInValueSet(this.lastEntry, newEntry);
            this.lastEntry = newEntry;
        }
        
        private int mask() {
            return this.hashTable.length - 1;
        }
        
        @Override
        public Iterator<V> iterator() {
            return (Iterator<V>)new ValueSet.LinkedHashMultimap$ValueSet$1(this);
        }
        
        @Override
        public void forEach(final Consumer<? super V> action) {
            Preconditions.checkNotNull(action);
            for (ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = (ValueEntry<K, V>)((ValueEntry<Object, Object>)entry).successorInValueSet) {
                action.accept(entry.getValue());
            }
        }
        
        @Override
        public int size() {
            return this.size;
        }
        
        @Override
        public boolean contains(final Object o) {
            final int smearedHash = Hashing.smearedHash(o);
            for (ValueEntry<K, V> entry = this.hashTable[smearedHash & this.mask()]; entry != null; entry = entry.nextInValueBucket) {
                if (entry.matchesValue(o, smearedHash)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public boolean add(@ParametricNullness final V value) {
            final int smearedHash = Hashing.smearedHash(value);
            final int bucket = smearedHash & this.mask();
            ValueEntry<K, V> entry;
            ValueEntry<K, V> rowHead;
            for (rowHead = (entry = this.hashTable[bucket]); entry != null; entry = entry.nextInValueBucket) {
                if (entry.matchesValue(value, smearedHash)) {
                    return false;
                }
            }
            final ValueEntry<K, V> newEntry = new ValueEntry<K, V>(this.key, value, smearedHash, rowHead);
            this.appendToValueSet(newEntry);
            LinkedHashMultimap.this.multimapIterationChain.append(newEntry);
            this.hashTable[bucket] = newEntry;
            ++this.size;
            ++this.modCount;
            this.rehashIfNecessary();
            return true;
        }
        
        private void rehashIfNecessary() {
            if (Hashing.needsResizing(this.size, this.hashTable.length, 1.0)) {
                final ValueEntry<K, V>[] hashTable = new ValueEntry[this.hashTable.length * 2];
                this.hashTable = hashTable;
                final int mask = hashTable.length - 1;
                for (ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = (ValueEntry<K, V>)((ValueEntry<Object, Object>)entry).successorInValueSet) {
                    final int bucket = entry.smearedValueHash & mask;
                    entry.nextInValueBucket = hashTable[bucket];
                    hashTable[bucket] = entry;
                }
            }
        }
        
        @CanIgnoreReturnValue
        @Override
        public boolean remove(final Object o) {
            final int smearedHash = Hashing.smearedHash(o);
            final int bucket = smearedHash & this.mask();
            ValueEntry<K, V> prev = null;
            for (ValueEntry<K, V> entry = this.hashTable[bucket]; entry != null; entry = entry.nextInValueBucket) {
                if (entry.matchesValue(o, smearedHash)) {
                    if (prev == null) {
                        this.hashTable[bucket] = entry.nextInValueBucket;
                    }
                    else {
                        prev.nextInValueBucket = entry.nextInValueBucket;
                    }
                    this.deleteFromValueSet(entry);
                    LinkedHashMultimap.this.multimapIterationChain.delete(entry);
                    --this.size;
                    ++this.modCount;
                    return true;
                }
                prev = entry;
            }
            return false;
        }
        
        @Override
        public void clear() {
            Arrays.fill(this.hashTable, null);
            this.size = 0;
            for (ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = (ValueEntry<K, V>)((ValueEntry<Object, Object>)entry).successorInValueSet) {
                LinkedHashMultimap.this.multimapIterationChain.delete(entry);
            }
            this.firstEntry = null;
            this.lastEntry = null;
            ++this.modCount;
        }
    }
    
    private static final class MultimapIterationChain<K, V>
    {
        ValueEntry<K, V> firstEntry;
        ValueEntry<K, V> lastEntry;
        
        void succeeds(final ValueEntry<K, V> pred, final ValueEntry<K, V> succ) {
            if (pred == null) {
                this.firstEntry = succ;
            }
            else {
                ((ValueEntry<Object, Object>)pred).successorInMultimap = (ValueEntry<Object, Object>)succ;
            }
            if (succ == null) {
                this.lastEntry = pred;
            }
            else {
                ((ValueEntry<Object, Object>)succ).predecessorInMultimap = (ValueEntry<Object, Object>)pred;
            }
        }
        
        void delete(final ValueEntry<K, V> entry) {
            this.succeeds(((ValueEntry<Object, Object>)entry).predecessorInMultimap, ((ValueEntry<Object, Object>)entry).successorInMultimap);
        }
        
        void append(final ValueEntry<K, V> newEntry) {
            this.succeeds(this.lastEntry, newEntry);
            this.lastEntry = newEntry;
        }
    }
}
