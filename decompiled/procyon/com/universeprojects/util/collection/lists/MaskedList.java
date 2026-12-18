// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.function.Consumer;
import java.util.Spliterators;
import java.util.Spliterator;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.BitSet;
import java.util.AbstractList;

public class MaskedList<E> extends AbstractList<E>
{
    private E[] allElements;
    private int allElementsLen;
    private final BitSet visibleMask;
    private final Object2IntOpenHashMap<E> element2Index;
    private final boolean defaultVisibility;
    private int numCleared;
    
    public MaskedList(final ObjectArrayList<E> allElements, final boolean defaultVisibility) {
        this.allElements = (E[])new Object[16];
        this.visibleMask = new BitSet();
        this.defaultVisibility = defaultVisibility;
        (this.element2Index = new Object2IntOpenHashMap<E>()).defaultReturnValue(-1);
        for (int itr = 0, len = allElements.size(); itr < len; ++itr) {
            this.add(allElements.get(itr));
        }
    }
    
    public MaskedList() {
        this((ObjectArrayList)new ObjectArrayList(), true);
    }
    
    public int totalSize() {
        return this.allElementsLen;
    }
    
    public void addOrSet(final E element, final boolean visible) {
        final int index = this.element2Index.getInt(element);
        if (index != -1) {
            this.visibleMask.set(index, visible);
        }
        else {
            this.add(element);
            this.setVisible(element, visible);
        }
    }
    
    public void setVisible(final E element, final boolean visible) {
        final int index = this.element2Index.getInt(element);
        if (index != -1) {
            this.visibleMask.set(index, visible);
        }
    }
    
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int nextIndex = 0;
            int cachedNext = -1;
            
            @Override
            public boolean hasNext() {
                final int nextSetBit = MaskedList.this.visibleMask.nextSetBit(this.nextIndex);
                this.cachedNext = nextSetBit;
                return nextSetBit != -1;
            }
            
            @Override
            public E next() {
                final int index = this.cachedNext;
                this.cachedNext = -1;
                this.nextIndex = index + 1;
                return MaskedList.this.allElements[index];
            }
        };
    }
    
    @Override
    public Spliterator<E> spliterator() {
        return new Spliterators.AbstractSpliterator<E>(Long.MAX_VALUE, 272) {
            int nextIndex = 0;
            
            @Override
            public boolean tryAdvance(final Consumer<? super E> action) {
                final int index = MaskedList.this.visibleMask.nextSetBit(this.nextIndex);
                if (index == -1) {
                    return false;
                }
                this.nextIndex = index + 1;
                action.accept(MaskedList.this.allElements[index]);
                return true;
            }
        };
    }
    
    @Override
    public boolean add(final E e) {
        this.element2Index.put(e, this.allElementsLen);
        this.visibleMask.set(this.allElementsLen, this.defaultVisibility);
        if (this.allElementsLen >= this.allElements.length) {
            final E[] newArray = (E[])new Object[this.allElementsLen * 2];
            System.arraycopy(this.allElements, 0, newArray, 0, this.allElementsLen);
            this.allElements = newArray;
        }
        this.allElements[this.allElementsLen++] = e;
        return true;
    }
    
    @Override
    public boolean remove(final Object o) {
        final int index = this.element2Index.removeInt(o);
        if (index == -1) {
            return false;
        }
        this.visibleMask.clear(index);
        this.allElements[index] = null;
        ++this.numCleared;
        if (this.numCleared * 2 > this.allElementsLen) {
            int writeIndex = 0;
            for (int readIndex = 0; readIndex < this.allElementsLen; ++readIndex) {
                final E element = this.allElements[readIndex];
                if (element != null) {
                    if (writeIndex != readIndex) {
                        this.allElements[writeIndex] = element;
                        this.visibleMask.set(writeIndex, this.visibleMask.get(readIndex));
                    }
                    this.element2Index.put(element, writeIndex);
                    ++writeIndex;
                }
            }
            for (int itr = writeIndex; itr < this.allElementsLen; ++itr) {
                this.allElements[itr] = null;
            }
            this.visibleMask.clear(writeIndex, this.visibleMask.length());
            this.allElementsLen = writeIndex;
            this.numCleared = 0;
        }
        return true;
    }
    
    @Override
    public E get(int index) {
        int i;
        for (i = 0; index >= 0; --index, i = this.visibleMask.nextSetBit(i + 1)) {}
        return this.allElements[i];
    }
    
    @Override
    public int size() {
        return this.visibleMask.cardinality();
    }
}
