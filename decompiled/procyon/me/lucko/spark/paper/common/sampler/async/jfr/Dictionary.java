// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async.jfr;

import java.util.Arrays;

public class Dictionary<T>
{
    private static final int INITIAL_CAPACITY = 16;
    private long[] keys;
    private Object[] values;
    private int size;
    
    public Dictionary() {
        this(16);
    }
    
    public Dictionary(final int initialCapacity) {
        this.keys = new long[initialCapacity];
        this.values = new Object[initialCapacity];
    }
    
    public void clear() {
        Arrays.fill(this.keys, 0L);
        Arrays.fill(this.values, null);
        this.size = 0;
    }
    
    public int size() {
        return this.size;
    }
    
    private static long remapKey(final long key) {
        if (key < 0L) {
            throw new IllegalArgumentException("Negative keys not allowed");
        }
        return key + 1L;
    }
    
    public void put(long key, final T value) {
        key = remapKey(key);
        int mask;
        int i;
        for (mask = this.keys.length - 1, i = (hashCode(key) & mask); this.keys[i] != 0L; i = (i + 1 & mask)) {
            if (this.keys[i] == key) {
                this.values[i] = value;
                return;
            }
        }
        this.keys[i] = key;
        this.values[i] = value;
        if (++this.size * 2 > this.keys.length) {
            this.resize(this.keys.length * 2);
        }
    }
    
    public T get(long key) {
        int mask;
        int i;
        for (key = remapKey(key), mask = this.keys.length - 1, i = (hashCode(key) & mask); this.keys[i] != key && this.keys[i] != 0L; i = (i + 1 & mask)) {}
        return (T)this.values[i];
    }
    
    public void forEach(final Dictionary.Visitor<T> visitor) {
        for (int i = 0; i < this.keys.length; ++i) {
            if (this.keys[i] != 0L) {
                visitor.visit(this.keys[i] - 1L, this.values[i]);
            }
        }
    }
    
    public int preallocate(final int count) {
        if (count * 2 > this.keys.length) {
            this.resize(Integer.highestOneBit(count * 4 - 1));
        }
        return count;
    }
    
    private void resize(final int newCapacity) {
        final long[] newKeys = new long[newCapacity];
        final Object[] newValues = new Object[newCapacity];
        final int mask = newKeys.length - 1;
        for (int i = 0; i < this.keys.length; ++i) {
            if (this.keys[i] != 0L) {
                int j;
                for (j = (hashCode(this.keys[i]) & mask); newKeys[j] != 0L; j = (j + 1 & mask)) {}
                newKeys[j] = this.keys[i];
                newValues[j] = this.values[i];
            }
        }
        this.keys = newKeys;
        this.values = newValues;
    }
    
    private static int hashCode(long key) {
        key *= -4132994306676758123L;
        return (int)(key ^ key >>> 32);
    }
}
