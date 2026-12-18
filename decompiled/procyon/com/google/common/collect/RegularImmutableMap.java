// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.function.BiConsumer;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.IdentityHashMap;
import java.util.Objects;
import com.google.common.base.Preconditions;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import java.util.Map;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class RegularImmutableMap<K, V> extends ImmutableMap<K, V>
{
    static final ImmutableMap<Object, Object> EMPTY;
    @VisibleForTesting
    static final double MAX_LOAD_FACTOR = 1.2;
    @VisibleForTesting
    static final double HASH_FLOODING_FPP = 0.001;
    static final int MAX_HASH_BUCKET_LENGTH = 8;
    @VisibleForTesting
    final transient Map.Entry<K, V>[] entries;
    private final transient ImmutableMapEntry<K, V>[] table;
    private final transient int mask;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    static <K, V> ImmutableMap<K, V> fromEntries(final Map.Entry<K, V>... entries) {
        return fromEntryArray(entries.length, entries, true);
    }
    
    static <K, V> ImmutableMap<K, V> fromEntryArray(final int n, final Map.Entry<K, V>[] entryArray, final boolean throwIfDuplicateKeys) {
        Preconditions.checkPositionIndex(n, entryArray.length);
        if (n == 0) {
            final ImmutableMap<K, V> empty = (ImmutableMap<K, V>)RegularImmutableMap.EMPTY;
            return empty;
        }
        try {
            return (ImmutableMap<K, V>)fromEntryArrayCheckingBucketOverflow(n, (Map.Entry<Object, Object>[])entryArray, throwIfDuplicateKeys);
        }
        catch (final BucketOverflowException e) {
            return JdkBackedImmutableMap.create(n, (Map.Entry[])entryArray, throwIfDuplicateKeys);
        }
    }
    
    private static <K, V> ImmutableMap<K, V> fromEntryArrayCheckingBucketOverflow(final int n, final Map.Entry<K, V>[] entryArray, final boolean throwIfDuplicateKeys) throws BucketOverflowException {
        Map.Entry<K, V>[] entries = (Map.Entry<K, V>[])((n == entryArray.length) ? entryArray : ImmutableMapEntry.createEntryArray(n));
        final int tableSize = Hashing.closedTableSize(n, 1.2);
        final ImmutableMapEntry<K, V>[] table = ImmutableMapEntry.createEntryArray(tableSize);
        final int mask = tableSize - 1;
        IdentityHashMap<Map.Entry<K, V>, Boolean> duplicates = null;
        int dupCount = 0;
        for (int entryIndex = n - 1; entryIndex >= 0; --entryIndex) {
            final Map.Entry<K, V> entry = Objects.requireNonNull(entryArray[entryIndex]);
            final K key = entry.getKey();
            final V value = entry.getValue();
            CollectPreconditions.checkEntryNotNull(key, value);
            final int tableIndex = Hashing.smear(key.hashCode()) & mask;
            final ImmutableMapEntry<K, V> keyBucketHead = table[tableIndex];
            ImmutableMapEntry<K, V> effectiveEntry = checkNoConflictInKeyBucket(key, value, keyBucketHead, throwIfDuplicateKeys);
            if (effectiveEntry == null) {
                effectiveEntry = ((keyBucketHead == null) ? makeImmutable(entry, key, value) : new ImmutableMapEntry.NonTerminalImmutableMapEntry<K, V>(key, value, keyBucketHead));
                table[tableIndex] = effectiveEntry;
            }
            else {
                if (duplicates == null) {
                    duplicates = new IdentityHashMap<Map.Entry<K, V>, Boolean>();
                }
                duplicates.put(effectiveEntry, true);
                ++dupCount;
                if (entries == entryArray) {
                    final Map.Entry<K, V>[] originalEntries = entries;
                    entries = originalEntries.clone();
                }
            }
            entries[entryIndex] = effectiveEntry;
        }
        if (duplicates != null) {
            entries = removeDuplicates(entries, n, n - dupCount, duplicates);
            final int newTableSize = Hashing.closedTableSize(entries.length, 1.2);
            if (newTableSize != tableSize) {
                return (ImmutableMap<K, V>)fromEntryArrayCheckingBucketOverflow(entries.length, (Map.Entry<Object, Object>[])entries, true);
            }
        }
        return new RegularImmutableMap<K, V>(entries, table, mask);
    }
    
    static <K, V> Map.Entry<K, V>[] removeDuplicates(final Map.Entry<K, V>[] entries, final int n, final int newN, final IdentityHashMap<Map.Entry<K, V>, Boolean> duplicates) {
        final Map.Entry<K, V>[] newEntries = (Map.Entry<K, V>[])ImmutableMapEntry.createEntryArray(newN);
        int in = 0;
        int out = 0;
        while (in < n) {
            final Map.Entry<K, V> entry = entries[in];
            final Boolean status = duplicates.get(entry);
            Label_0069: {
                if (status != null) {
                    if (!status) {
                        break Label_0069;
                    }
                    duplicates.put(entry, false);
                }
                newEntries[out++] = entry;
            }
            ++in;
        }
        return newEntries;
    }
    
    static <K, V> ImmutableMapEntry<K, V> makeImmutable(final Map.Entry<K, V> entry, final K key, final V value) {
        final boolean reusable = entry instanceof ImmutableMapEntry && ((ImmutableMapEntry)entry).isReusable();
        return reusable ? ((ImmutableMapEntry)entry) : new ImmutableMapEntry<K, V>((K)key, (V)value);
    }
    
    static <K, V> ImmutableMapEntry<K, V> makeImmutable(final Map.Entry<K, V> entry) {
        return makeImmutable(entry, entry.getKey(), entry.getValue());
    }
    
    private RegularImmutableMap(final Map.Entry<K, V>[] entries, final ImmutableMapEntry<K, V>[] table, final int mask) {
        this.entries = entries;
        this.table = table;
        this.mask = mask;
    }
    
    @CanIgnoreReturnValue
    static <K, V> ImmutableMapEntry<K, V> checkNoConflictInKeyBucket(final Object key, final Object newValue, ImmutableMapEntry<K, V> keyBucketHead, final boolean throwIfDuplicateKeys) throws BucketOverflowException {
        int bucketSize = 0;
        while (keyBucketHead != null) {
            if (keyBucketHead.getKey().equals(key)) {
                if (!throwIfDuplicateKeys) {
                    return keyBucketHead;
                }
                ImmutableMap.checkNoConflict(false, "key", keyBucketHead, key + "=" + newValue);
            }
            if (++bucketSize > 8) {
                throw new BucketOverflowException();
            }
            keyBucketHead = keyBucketHead.getNextInKeyBucket();
        }
        return null;
    }
    
    @Override
    public V get(final Object key) {
        return get(key, this.table, this.mask);
    }
    
    static <V> V get(final Object key, final ImmutableMapEntry<?, V>[] keyTable, final int mask) {
        if (key == null || keyTable == null) {
            return null;
        }
        final int index = Hashing.smear(key.hashCode()) & mask;
        for (ImmutableMapEntry<?, V> entry = keyTable[index]; entry != null; entry = entry.getNextInKeyBucket()) {
            final Object candidateKey = entry.getKey();
            if (key.equals(candidateKey)) {
                return entry.getValue();
            }
        }
        return null;
    }
    
    @Override
    public void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        for (final Map.Entry<K, V> entry : this.entries) {
            action.accept((Object)entry.getKey(), (Object)entry.getValue());
        }
    }
    
    @Override
    public int size() {
        return this.entries.length;
    }
    
    @Override
    boolean isPartialView() {
        return false;
    }
    
    @Override
    ImmutableSet<Map.Entry<K, V>> createEntrySet() {
        return (ImmutableSet<Map.Entry<K, V>>)new ImmutableMapEntrySet.RegularEntrySet((ImmutableMap<Object, Object>)this, (Map.Entry<Object, Object>[])this.entries);
    }
    
    @Override
    ImmutableSet<K> createKeySet() {
        return new KeySet<K>(this);
    }
    
    @Override
    ImmutableCollection<V> createValues() {
        return (ImmutableCollection<V>)new Values((RegularImmutableMap<Object, Object>)this);
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @Override
    Object writeReplace() {
        return super.writeReplace();
    }
    
    static {
        EMPTY = new RegularImmutableMap<Object, Object>((Map.Entry<Object, Object>[])ImmutableMap.EMPTY_ENTRY_ARRAY, null, 0);
    }
    
    static final class BucketOverflowException extends Exception
    {
    }
    
    private static final class KeySet<K> extends IndexedImmutableSet<K>
    {
        private final RegularImmutableMap<K, ?> map;
        
        KeySet(final RegularImmutableMap<K, ?> map) {
            this.map = map;
        }
        
        @Override
        K get(final int index) {
            return (K)this.map.entries[index].getKey();
        }
        
        @Override
        public boolean contains(final Object object) {
            return this.map.containsKey(object);
        }
        
        @Override
        boolean isPartialView() {
            return true;
        }
        
        @Override
        public int size() {
            return this.map.size();
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
    
    private static final class Values<K, V> extends ImmutableList<V>
    {
        final RegularImmutableMap<K, V> map;
        
        Values(final RegularImmutableMap<K, V> map) {
            this.map = map;
        }
        
        @Override
        public V get(final int index) {
            return (V)this.map.entries[index].getValue();
        }
        
        @Override
        public int size() {
            return this.map.size();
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
