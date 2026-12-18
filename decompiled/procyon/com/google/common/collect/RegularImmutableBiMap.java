// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Iterator;
import java.util.function.Consumer;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.util.function.BiConsumer;
import java.util.Objects;
import com.google.common.base.Preconditions;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.VisibleForTesting;
import java.util.Map;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class RegularImmutableBiMap<K, V> extends ImmutableBiMap<K, V>
{
    static final RegularImmutableBiMap<Object, Object> EMPTY;
    static final double MAX_LOAD_FACTOR = 1.2;
    private final transient ImmutableMapEntry<K, V>[] keyTable;
    private final transient ImmutableMapEntry<K, V>[] valueTable;
    @VisibleForTesting
    final transient Map.Entry<K, V>[] entries;
    private final transient int mask;
    private final transient int hashCode;
    @LazyInit
    @RetainedWith
    private transient ImmutableBiMap<V, K> inverse;
    
    static <K, V> ImmutableBiMap<K, V> fromEntries(final Map.Entry<K, V>... entries) {
        return fromEntryArray(entries.length, entries);
    }
    
    static <K, V> ImmutableBiMap<K, V> fromEntryArray(final int n, final Map.Entry<K, V>[] entryArray) {
        Preconditions.checkPositionIndex(n, entryArray.length);
        final int tableSize = Hashing.closedTableSize(n, 1.2);
        final int mask = tableSize - 1;
        final ImmutableMapEntry<K, V>[] keyTable = ImmutableMapEntry.createEntryArray(tableSize);
        final ImmutableMapEntry<K, V>[] valueTable = ImmutableMapEntry.createEntryArray(tableSize);
        final Map.Entry<K, V>[] entries = (Map.Entry<K, V>[])((n == entryArray.length) ? entryArray : ImmutableMapEntry.createEntryArray(n));
        int hashCode = 0;
        for (int i = 0; i < n; ++i) {
            final Map.Entry<K, V> entry = Objects.requireNonNull(entryArray[i]);
            final K key = entry.getKey();
            final V value = entry.getValue();
            CollectPreconditions.checkEntryNotNull(key, value);
            final int keyHash = key.hashCode();
            final int valueHash = value.hashCode();
            final int keyBucket = Hashing.smear(keyHash) & mask;
            final int valueBucket = Hashing.smear(valueHash) & mask;
            final ImmutableMapEntry<K, V> nextInKeyBucket = keyTable[keyBucket];
            final ImmutableMapEntry<K, V> nextInValueBucket = valueTable[valueBucket];
            try {
                RegularImmutableMap.checkNoConflictInKeyBucket(key, value, nextInKeyBucket, true);
                checkNoConflictInValueBucket(value, entry, nextInValueBucket);
            }
            catch (final RegularImmutableMap.BucketOverflowException e) {
                return JdkBackedImmutableBiMap.create(n, (Map.Entry[])entryArray);
            }
            final ImmutableMapEntry<K, V> newEntry = (nextInValueBucket == null && nextInKeyBucket == null) ? RegularImmutableMap.makeImmutable(entry, key, value) : new ImmutableMapEntry.NonTerminalImmutableBiMapEntry<K, V>(key, value, nextInKeyBucket, nextInValueBucket);
            keyTable[keyBucket] = newEntry;
            entries[i] = (valueTable[valueBucket] = newEntry);
            hashCode += (keyHash ^ valueHash);
        }
        return new RegularImmutableBiMap<K, V>(keyTable, valueTable, entries, mask, hashCode);
    }
    
    private RegularImmutableBiMap(final ImmutableMapEntry<K, V>[] keyTable, final ImmutableMapEntry<K, V>[] valueTable, final Map.Entry<K, V>[] entries, final int mask, final int hashCode) {
        this.keyTable = keyTable;
        this.valueTable = valueTable;
        this.entries = entries;
        this.mask = mask;
        this.hashCode = hashCode;
    }
    
    private static void checkNoConflictInValueBucket(final Object value, final Map.Entry<?, ?> entry, ImmutableMapEntry<?, ?> valueBucketHead) throws RegularImmutableMap.BucketOverflowException {
        int bucketSize = 0;
        while (valueBucketHead != null) {
            ImmutableMap.checkNoConflict(!value.equals(valueBucketHead.getValue()), "value", entry, valueBucketHead);
            if (++bucketSize > 8) {
                throw new RegularImmutableMap.BucketOverflowException();
            }
            valueBucketHead = valueBucketHead.getNextInValueBucket();
        }
    }
    
    @Override
    public V get(final Object key) {
        return RegularImmutableMap.get(key, this.keyTable, this.mask);
    }
    
    @Override
    ImmutableSet<Map.Entry<K, V>> createEntrySet() {
        return (ImmutableSet<Map.Entry<K, V>>)(this.isEmpty() ? ImmutableSet.of() : new ImmutableMapEntrySet.RegularEntrySet((ImmutableMap<Object, Object>)this, (Map.Entry<Object, Object>[])this.entries));
    }
    
    @Override
    ImmutableSet<K> createKeySet() {
        return (ImmutableSet<K>)new ImmutableMapKeySet((ImmutableMap<Object, Object>)this);
    }
    
    @Override
    public void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        for (final Map.Entry<K, V> entry : this.entries) {
            action.accept((Object)entry.getKey(), (Object)entry.getValue());
        }
    }
    
    @Override
    boolean isHashCodeFast() {
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    @Override
    boolean isPartialView() {
        return false;
    }
    
    @Override
    public int size() {
        return this.entries.length;
    }
    
    @Override
    public ImmutableBiMap<V, K> inverse() {
        if (this.isEmpty()) {
            return ImmutableBiMap.of();
        }
        final ImmutableBiMap<V, K> result = this.inverse;
        return (result == null) ? (this.inverse = new Inverse((RegularImmutableBiMap.RegularImmutableBiMap$1)null)) : result;
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @Override
    Object writeReplace() {
        return super.writeReplace();
    }
    
    static {
        EMPTY = new RegularImmutableBiMap<Object, Object>(null, null, (Map.Entry<Object, Object>[])ImmutableMap.EMPTY_ENTRY_ARRAY, 0, 0);
    }
    
    private final class Inverse extends ImmutableBiMap<V, K>
    {
        @Override
        public int size() {
            return this.inverse().size();
        }
        
        @Override
        public ImmutableBiMap<K, V> inverse() {
            return RegularImmutableBiMap.this;
        }
        
        @Override
        public void forEach(final BiConsumer<? super V, ? super K> action) {
            Preconditions.checkNotNull(action);
            RegularImmutableBiMap.this.forEach((k, v) -> action.accept(v, k));
        }
        
        @Override
        public K get(final Object value) {
            if (value == null || RegularImmutableBiMap.this.valueTable == null) {
                return null;
            }
            final int bucket = Hashing.smear(value.hashCode()) & RegularImmutableBiMap.this.mask;
            for (ImmutableMapEntry<K, V> entry = RegularImmutableBiMap.this.valueTable[bucket]; entry != null; entry = entry.getNextInValueBucket()) {
                if (value.equals(entry.getValue())) {
                    return entry.getKey();
                }
            }
            return null;
        }
        
        @Override
        ImmutableSet<V> createKeySet() {
            return (ImmutableSet<V>)new ImmutableMapKeySet((ImmutableMap<Object, Object>)this);
        }
        
        @Override
        ImmutableSet<Map.Entry<V, K>> createEntrySet() {
            return (ImmutableSet<Map.Entry<V, K>>)new InverseEntrySet();
        }
        
        @Override
        boolean isPartialView() {
            return false;
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return new RegularImmutableBiMap.InverseSerializedForm((ImmutableBiMap)RegularImmutableBiMap.this);
        }
        
        @J2ktIncompatible
        private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
            throw new InvalidObjectException("Use InverseSerializedForm");
        }
        
        final class InverseEntrySet extends ImmutableMapEntrySet<V, K>
        {
            @Override
            ImmutableMap<V, K> map() {
                return Inverse.this;
            }
            
            @Override
            boolean isHashCodeFast() {
                return true;
            }
            
            @Override
            public int hashCode() {
                return RegularImmutableBiMap.this.hashCode;
            }
            
            @Override
            public UnmodifiableIterator<Map.Entry<V, K>> iterator() {
                return (UnmodifiableIterator<Map.Entry<V, K>>)this.asList().iterator();
            }
            
            @Override
            public void forEach(final Consumer<? super Map.Entry<V, K>> action) {
                this.asList().forEach((Consumer<? super Map.Entry<K, V>>)action);
            }
            
            @Override
            ImmutableList<Map.Entry<V, K>> createAsList() {
                return (ImmutableList<Map.Entry<V, K>>)new InverseEntrySet.RegularImmutableBiMap$Inverse$InverseEntrySet$1(this);
            }
            
            @J2ktIncompatible
            @GwtIncompatible
            @Override
            Object writeReplace() {
                return super.writeReplace();
            }
        }
    }
}
