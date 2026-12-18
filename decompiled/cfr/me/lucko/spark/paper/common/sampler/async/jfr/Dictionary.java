/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.async.jfr;

import java.util.Arrays;

public class Dictionary<T> {
    private static final int INITIAL_CAPACITY = 16;
    private long[] keys;
    private Object[] values;
    private int size;
    private static transient /* synthetic */ String hWWkpptyUu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Dictionary() {
        this(16);
    }

    public Dictionary(int initialCapacity) {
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

    private static long remapKey(long key) {
        if (key < 0L) {
            throw new IllegalArgumentException("Negative keys not allowed");
        }
        return key + 1L;
    }

    public void put(long key, T value) {
        key = Dictionary.remapKey(key);
        int mask = this.keys.length - 1;
        int i = Dictionary.hashCode(key) & mask;
        while (this.keys[i] != 0L) {
            if (this.keys[i] == key) {
                this.values[i] = value;
                return;
            }
            i = i + 1 & mask;
        }
        this.keys[i] = key;
        this.values[i] = value;
        if (++this.size * 2 > this.keys.length) {
            this.resize(this.keys.length * 2);
        }
    }

    public T get(long key) {
        key = Dictionary.remapKey(key);
        int mask = this.keys.length - 1;
        int i = Dictionary.hashCode(key) & mask;
        while (this.keys[i] != key && this.keys[i] != 0L) {
            i = i + 1 & mask;
        }
        return (T)this.values[i];
    }

    public void forEach(Visitor<T> visitor) {
        for (int i = 0; i < this.keys.length; ++i) {
            if (this.keys[i] == 0L) continue;
            visitor.visit(this.keys[i] - 1L, this.values[i]);
        }
    }

    public int preallocate(int count) {
        if (count * 2 > this.keys.length) {
            this.resize(Integer.highestOneBit(count * 4 - 1));
        }
        return count;
    }

    private void resize(int newCapacity) {
        long[] newKeys = new long[newCapacity];
        Object[] newValues = new Object[newCapacity];
        int mask = newKeys.length - 1;
        block0: for (int i = 0; i < this.keys.length; ++i) {
            if (this.keys[i] == 0L) continue;
            int j = Dictionary.hashCode(this.keys[i]) & mask;
            while (true) {
                if (newKeys[j] == 0L) {
                    newKeys[j] = this.keys[i];
                    newValues[j] = this.values[i];
                    continue block0;
                }
                j = j + 1 & mask;
            }
        }
        this.keys = newKeys;
        this.values = newValues;
    }

    private static int hashCode(long key) {
        return (int)((key *= -4132994306676758123L) ^ key >>> 32);
    }

    public static interface Visitor<T> {
        public void visit(long var1, T var3);
    }
}

