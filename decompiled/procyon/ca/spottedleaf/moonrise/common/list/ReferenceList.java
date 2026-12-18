// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.list;

import java.util.NoSuchElementException;
import java.util.Iterator;
import java.util.Arrays;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

public final class ReferenceList<E> implements Iterable<E>
{
    private static final Object[] EMPTY_LIST;
    private final Reference2IntOpenHashMap<E> referenceToIndex;
    private E[] references;
    private int count;
    
    public ReferenceList() {
        this(ReferenceList.EMPTY_LIST);
    }
    
    public ReferenceList(final E[] referenceArray) {
        this.references = referenceArray;
        (this.referenceToIndex = new Reference2IntOpenHashMap<E>(2, 0.8f)).defaultReturnValue(Integer.MIN_VALUE);
    }
    
    private ReferenceList(final E[] references, final int count, final Reference2IntOpenHashMap<E> referenceToIndex) {
        this.references = references;
        this.count = count;
        this.referenceToIndex = referenceToIndex;
    }
    
    public ReferenceList<E> copy() {
        return new ReferenceList<E>(this.references.clone(), this.count, this.referenceToIndex.clone());
    }
    
    public int size() {
        return this.count;
    }
    
    public boolean contains(final E obj) {
        return this.referenceToIndex.containsKey(obj);
    }
    
    public boolean remove(final E obj) {
        final int index = this.referenceToIndex.removeInt(obj);
        if (index == Integer.MIN_VALUE) {
            return false;
        }
        final int count = this.count - 1;
        this.count = count;
        final int endIndex = count;
        if (index != endIndex) {
            final E end = this.references[endIndex];
            this.references[index] = end;
            this.referenceToIndex.put(end, index);
        }
        this.references[endIndex] = null;
        return true;
    }
    
    public boolean add(final E obj) {
        final int count = this.count;
        final int currIndex = this.referenceToIndex.putIfAbsent(obj, count);
        if (currIndex != Integer.MIN_VALUE) {
            return false;
        }
        E[] list = this.references;
        if (list.length == count) {
            final E[] copy = Arrays.copyOf(list, (int)Math.max(4L, count * 2L));
            this.references = copy;
            list = copy;
        }
        list[count] = obj;
        this.count = count + 1;
        return true;
    }
    
    public E getChecked(final int index) {
        if (index < 0 || index >= this.count) {
            throw new IndexOutOfBoundsException("Index: " + index + " is out of bounds, size: " + this.count);
        }
        return this.references[index];
    }
    
    public E getUnchecked(final int index) {
        return this.references[index];
    }
    
    public Object[] getRawData() {
        return this.references;
    }
    
    public E[] getRawDataUnchecked() {
        return this.references;
    }
    
    public void clear() {
        this.referenceToIndex.clear();
        Arrays.fill(this.references, 0, this.count, null);
        this.count = 0;
    }
    
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private E lastRet;
            private int current;
            
            @Override
            public boolean hasNext() {
                return this.current < ReferenceList.this.count;
            }
            
            @Override
            public E next() {
                if (this.current >= ReferenceList.this.count) {
                    throw new NoSuchElementException();
                }
                return this.lastRet = ReferenceList.this.references[this.current++];
            }
            
            @Override
            public void remove() {
                final E lastRet = this.lastRet;
                if (lastRet == null) {
                    throw new IllegalStateException();
                }
                this.lastRet = null;
                ReferenceList.this.remove(lastRet);
                --this.current;
            }
        };
    }
    
    static {
        EMPTY_LIST = new Object[0];
    }
}
