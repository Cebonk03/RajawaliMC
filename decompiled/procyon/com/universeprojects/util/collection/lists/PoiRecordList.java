// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.function.Consumer;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
import com.universeprojects.util.collection.arrays.ArraysSupport;
import com.universeprojects.util.collection.sorting.PoiRecordSorter;
import java.util.Arrays;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import java.util.RandomAccess;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import java.util.AbstractCollection;

public final class PoiRecordList extends AbstractCollection<PoiRecord> implements RandomAccess
{
    private static final int DEFAULT_CAPACITY = 16;
    private PoiRecord[] elementData;
    private int size;
    
    public PoiRecordList(final int initialCapacity) {
        this.elementData = new PoiRecord[initialCapacity];
    }
    
    public PoiRecordList() {
        this(16);
    }
    
    @NotNull
    @Override
    public Iterator<PoiRecord> iterator() {
        return new Itr();
    }
    
    @Override
    public boolean add(final PoiRecord record) {
        if (this.size == this.elementData.length) {
            this.grow();
        }
        this.elementData[this.size++] = record;
        return true;
    }
    
    @Override
    public boolean addAll(final Collection<? extends PoiRecord> c) {
        final Object[] a = c.toArray();
        final int numNew = a.length;
        if (numNew == 0) {
            return false;
        }
        Object[] elementData;
        final int s;
        if (numNew > ((PoiRecord[])(elementData = this.elementData)).length - (s = this.size)) {
            elementData = this.grow(s + numNew);
        }
        System.arraycopy(a, 0, elementData, s, numNew);
        this.size = s + numNew;
        return true;
    }
    
    public PoiRecord remove(final int index) {
        final PoiRecord[] es = this.elementData;
        final PoiRecord oldValue = es[index];
        final int newSize;
        if ((newSize = this.size - 1) > index) {
            System.arraycopy(es, index + 1, es, index, newSize - index);
        }
        es[this.size = newSize] = null;
        return oldValue;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    public PoiRecord get(final int index) {
        return this.elementData[index];
    }
    
    @Override
    public void clear() {
        final Object[] es = this.elementData;
        final int to = this.size;
        final boolean size = false;
        this.size = (size ? 1 : 0);
        for (int i = size ? 1 : 0; i < to; ++i) {
            es[i] = null;
        }
    }
    
    @Override
    public PoiRecord[] toArray() {
        return Arrays.copyOf(this.elementData, this.size);
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.elementData, this.size, (Class<? extends T[]>)a.getClass());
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
    
    private PoiRecord[] grow(final int minCapacity) {
        final int oldCapacity = this.elementData.length;
        final int newCapacity = ArraysSupport.newLength(oldCapacity, minCapacity - oldCapacity, oldCapacity >> 1);
        return this.elementData = Arrays.copyOf(this.elementData, newCapacity);
    }
    
    public void ensureCapacity(final int minCapacity) {
        if (minCapacity > this.elementData.length && minCapacity > 16) {
            this.grow(minCapacity);
        }
    }
    
    private class Itr implements Iterator<PoiRecord>
    {
        int cursor;
        int lastRet;
        
        Itr() {
            this.lastRet = -1;
        }
        
        @Override
        public boolean hasNext() {
            return this.cursor != PoiRecordList.this.size;
        }
        
        @Override
        public PoiRecord next() {
            final int i = this.cursor;
            if (i >= PoiRecordList.this.size) {
                throw new NoSuchElementException();
            }
            final PoiRecord[] elementData = PoiRecordList.this.elementData;
            if (i >= elementData.length) {
                throw new ConcurrentModificationException();
            }
            this.cursor = i + 1;
            final PoiRecord[] array = elementData;
            final int lastRet = i;
            this.lastRet = lastRet;
            return array[lastRet];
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
            catch (final IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super PoiRecord> action) {
            final int size = PoiRecordList.this.size;
            int i = this.cursor;
            if (i < size) {
                final PoiRecord[] es = PoiRecordList.this.elementData;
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
