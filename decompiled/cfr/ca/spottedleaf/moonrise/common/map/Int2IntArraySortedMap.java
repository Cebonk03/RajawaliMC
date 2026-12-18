/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.map;

import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Arrays;

public class Int2IntArraySortedMap {
    protected int[] key = new int[8];
    protected int[] val = new int[8];
    protected int size;
    private static transient /* synthetic */ String oqznfghmpG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public int put(int key, int value) {
        int index = Arrays.binarySearch(this.key, 0, this.size, key);
        if (index >= 0) {
            int current = this.val[index];
            this.val[index] = value;
            return current;
        }
        int insert = -(index + 1);
        if (this.size >= this.val.length) {
            this.key = Arrays.copyOf(this.key, this.key.length * 2);
            this.val = Arrays.copyOf(this.val, this.val.length * 2);
        }
        System.arraycopy(this.key, insert, this.key, insert + 1, this.size - insert);
        System.arraycopy(this.val, insert, this.val, insert + 1, this.size - insert);
        ++this.size;
        this.key[insert] = key;
        this.val[insert] = value;
        return 0;
    }

    public int computeIfAbsent(int key, Int2IntFunction producer) {
        int index = Arrays.binarySearch(this.key, 0, this.size, key);
        if (index >= 0) {
            return this.val[index];
        }
        int insert = -(index + 1);
        if (this.size >= this.val.length) {
            this.key = Arrays.copyOf(this.key, this.key.length * 2);
            this.val = Arrays.copyOf(this.val, this.val.length * 2);
        }
        System.arraycopy(this.key, insert, this.key, insert + 1, this.size - insert);
        System.arraycopy(this.val, insert, this.val, insert + 1, this.size - insert);
        ++this.size;
        this.key[insert] = key;
        this.val[insert] = (Integer)producer.apply(key);
        return this.val[insert];
    }

    public int get(int key) {
        int index = Arrays.binarySearch(this.key, 0, this.size, key);
        if (index < 0) {
            return 0;
        }
        return this.val[index];
    }

    public int getFloor(int key) {
        int index = Arrays.binarySearch(this.key, 0, this.size, key);
        if (index < 0) {
            int insert = -(index + 1) - 1;
            return insert < 0 ? 0 : this.val[insert];
        }
        return this.val[index];
    }
}

