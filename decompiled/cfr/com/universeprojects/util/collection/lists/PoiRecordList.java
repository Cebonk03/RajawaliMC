/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.lists;

import com.universeprojects.util.collection.arrays.ArraysSupport;
import com.universeprojects.util.collection.sorting.PoiRecordSorter;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import java.util.function.Consumer;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import org.jetbrains.annotations.NotNull;

public final class PoiRecordList
extends AbstractCollection<PoiRecord>
implements RandomAccess {
    private static final int DEFAULT_CAPACITY = 16;
    private PoiRecord[] elementData;
    private int size;
    private static transient /* synthetic */ String hNxjKVfJIo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PoiRecordList(int initialCapacity) {
        this.elementData = new PoiRecord[initialCapacity];
    }

    public PoiRecordList() {
        this(16);
    }

    @Override
    @NotNull
    public Iterator<PoiRecord> iterator() {
        return new Itr();
    }

    @Override
    public boolean add(PoiRecord record) {
        if (this.size == this.elementData.length) {
            this.grow();
        }
        this.elementData[this.size++] = record;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends PoiRecord> c) {
        Object[] a = c.toArray();
        int numNew = a.length;
        if (numNew == 0) {
            return false;
        }
        PoiRecord[] elementData = this.elementData;
        int s = this.size;
        if (numNew > this.elementData.length - s) {
            elementData = this.grow(s + numNew);
        }
        System.arraycopy(a, 0, elementData, s, numNew);
        this.size = s + numNew;
        return true;
    }

    public PoiRecord remove(int index) {
        PoiRecord[] es = this.elementData;
        PoiRecord oldValue = es[index];
        int newSize = this.size - 1;
        if (newSize > index) {
            System.arraycopy(es, index + 1, es, index, newSize - index);
        }
        this.size = newSize;
        es[this.size] = null;
        return oldValue;
    }

    @Override
    public int size() {
        return this.size;
    }

    public PoiRecord get(int index) {
        return this.elementData[index];
    }

    @Override
    public void clear() {
        PoiRecord[] es = this.elementData;
        int to = this.size;
        this.size = 0;
        for (int i = 0; i < to; ++i) {
            es[i] = null;
        }
    }

    public PoiRecord @NotNull [] toArray() {
        return Arrays.copyOf(this.elementData, this.size);
    }

    @Override
    public <T> T @NotNull [] toArray(T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.elementData, this.size, a.getClass());
        }
        System.arraycopy(this.elementData, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }

    public void sort() {
        PoiRecordSorter.sort(this.elementData, 0, this.size, null, 0, 0);
    }

    private PoiRecord[] grow() {
        return this.grow(this.size + 1);
    }

    private PoiRecord[] grow(int minCapacity) {
        int oldCapacity = this.elementData.length;
        int newCapacity = ArraysSupport.newLength(oldCapacity, minCapacity - oldCapacity, oldCapacity >> 1);
        this.elementData = Arrays.copyOf(this.elementData, newCapacity);
        return this.elementData;
    }

    public void ensureCapacity(int minCapacity) {
        if (minCapacity > this.elementData.length && minCapacity > 16) {
            this.grow(minCapacity);
        }
    }

    private class Itr
    implements Iterator<PoiRecord> {
        int cursor;
        int lastRet = -1;
        private static transient /* synthetic */ String CfhPechlLU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Itr() {
        }

        @Override
        public boolean hasNext() {
            return this.cursor != PoiRecordList.this.size;
        }

        @Override
        public PoiRecord next() {
            int i = this.cursor;
            if (i >= PoiRecordList.this.size) {
                throw new NoSuchElementException();
            }
            PoiRecord[] elementData = PoiRecordList.this.elementData;
            if (i >= elementData.length) {
                throw new ConcurrentModificationException();
            }
            this.cursor = i + 1;
            this.lastRet = i;
            return elementData[this.lastRet];
        }

        @Override
        public void remove() {
            if (this.lastRet < 0) {
                throw new IllegalStateException();
            }
            try {
                PoiRecordList.this.remove(this.lastRet);
                this.cursor = this.lastRet;
                this.lastRet = -1;
            }
            catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public void forEachRemaining(Consumer<? super PoiRecord> action) {
            int i = this.cursor;
            int size = PoiRecordList.this.size;
            if (i < size) {
                PoiRecord[] es = PoiRecordList.this.elementData;
                if (i >= es.length) {
                    throw new ConcurrentModificationException();
                }
                while (i < size) {
                    action.accept(es[i]);
                    ++i;
                }
                this.cursor = i;
                this.lastRet = i - 1;
            }
        }
    }
}

