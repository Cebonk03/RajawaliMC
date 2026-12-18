// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.list;

import java.util.NoSuchElementException;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import java.util.Arrays;
import java.lang.reflect.Array;
import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;

public final class IteratorSafeOrderedReferenceSet<E>
{
    public static final int ITERATOR_FLAG_SEE_ADDITIONS = 1;
    private final Reference2IntLinkedOpenHashMap<E> indexMap;
    private int firstInvalidIndex;
    private E[] listElements;
    private int listSize;
    private final double maxFragFactor;
    private int iteratorCount;
    
    public IteratorSafeOrderedReferenceSet() {
        this(Object.class);
    }
    
    public IteratorSafeOrderedReferenceSet(final Class<? super E> arrComponent) {
        this(16, 0.75f, 16, 0.2, arrComponent);
    }
    
    public IteratorSafeOrderedReferenceSet(final int setCapacity, final float setLoadFactor, final int arrayCapacity, final double maxFragFactor) {
        this(setCapacity, setLoadFactor, arrayCapacity, maxFragFactor, Object.class);
    }
    
    public IteratorSafeOrderedReferenceSet(final int setCapacity, final float setLoadFactor, final int arrayCapacity, final double maxFragFactor, final Class<? super E> arrComponent) {
        this.firstInvalidIndex = -1;
        (this.indexMap = new Reference2IntLinkedOpenHashMap<E>(setCapacity, setLoadFactor)).defaultReturnValue(-1);
        this.maxFragFactor = maxFragFactor;
        this.listElements = (E[])Array.newInstance(arrComponent, arrayCapacity);
    }
    
    public E[] getListRaw() {
        return this.listElements;
    }
    
    public int getListSize() {
        return this.listSize;
    }
    
    private double getFragFactor() {
        return 1.0 - this.indexMap.size() / (double)this.listSize;
    }
    
    public int createRawIterator() {
        ++this.iteratorCount;
        if (this.indexMap.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        return (this.firstInvalidIndex == 0) ? this.indexMap.getInt(this.indexMap.firstKey()) : 0;
    }
    
    public int advanceRawIterator(final int index) {
        final E[] elements = this.listElements;
        for (int ret = index + 1, len = this.listSize; ret < len; ++ret) {
            if (elements[ret] != null) {
                return ret;
            }
        }
        return Integer.MAX_VALUE;
    }
    
    public void finishRawIterator() {
        final int iteratorCount = this.iteratorCount - 1;
        this.iteratorCount = iteratorCount;
        if (iteratorCount == 0 && this.getFragFactor() >= this.maxFragFactor) {
            this.defrag();
        }
    }
    
    public boolean remove(final E element) {
        final int index = this.indexMap.removeInt(element);
        if (index < 0) {
            return false;
        }
        if (this.firstInvalidIndex < 0 || index < this.firstInvalidIndex) {
            this.firstInvalidIndex = index;
        }
        if (this.listElements[index] != element) {
            throw new IllegalStateException();
        }
        this.listElements[index] = null;
        if (this.iteratorCount == 0 && this.getFragFactor() >= this.maxFragFactor) {
            this.defrag();
        }
        return true;
    }
    
    public boolean contains(final E element) {
        return this.indexMap.containsKey(element);
    }
    
    public boolean add(final E element) {
        final int listSize = this.listSize;
        final int previous = this.indexMap.putIfAbsent(element, listSize);
        if (previous != -1) {
            return false;
        }
        if (listSize >= this.listElements.length) {
            this.listElements = Arrays.copyOf(this.listElements, listSize * 2);
        }
        this.listElements[listSize] = element;
        this.listSize = listSize + 1;
        return true;
    }
    
    private void defrag() {
        if (this.firstInvalidIndex < 0) {
            return;
        }
        if (this.indexMap.isEmpty()) {
            Arrays.fill(this.listElements, 0, this.listSize, null);
            this.listSize = 0;
            this.firstInvalidIndex = -1;
            return;
        }
        final E[] backingArray = this.listElements;
        java.util.Iterator<Reference2IntMap.Entry<E>> iterator;
        int lastValidIndex;
        if (this.firstInvalidIndex == 0) {
            iterator = this.indexMap.reference2IntEntrySet().fastIterator();
            lastValidIndex = 0;
        }
        else {
            lastValidIndex = this.firstInvalidIndex;
            final E key = backingArray[lastValidIndex - 1];
            iterator = this.indexMap.reference2IntEntrySet().fastIterator(new Reference2IntMap.Entry<E>(this) {
                @Override
                public int getIntValue() {
                    throw new UnsupportedOperationException();
                }
                
                @Override
                public int setValue(final int i) {
                    throw new UnsupportedOperationException();
                }
                
                @Override
                public E getKey() {
                    return key;
                }
            });
        }
        while (iterator.hasNext()) {
            final Reference2IntMap.Entry<E> entry = iterator.next();
            final int newIndex = lastValidIndex++;
            backingArray[newIndex] = entry.getKey();
            entry.setValue(newIndex);
        }
        Arrays.fill(backingArray, lastValidIndex, this.listSize, null);
        this.listSize = lastValidIndex;
        this.firstInvalidIndex = -1;
    }
    
    public int size() {
        return this.indexMap.size();
    }
    
    public Iterator<E> iterator() {
        return this.iterator(0);
    }
    
    public Iterator<E> iterator(final int flags) {
        ++this.iteratorCount;
        return new BaseIterator<E>(this, true, ((flags & 0x1) != 0x0) ? Integer.MAX_VALUE : this.listSize);
    }
    
    public java.util.Iterator<E> unsafeIterator() {
        return this.unsafeIterator(0);
    }
    
    public java.util.Iterator<E> unsafeIterator(final int flags) {
        return new BaseIterator<E>(this, false, ((flags & 0x1) != 0x0) ? Integer.MAX_VALUE : this.listSize);
    }
    
    private static final class BaseIterator<E> implements Iterator<E>
    {
        private final IteratorSafeOrderedReferenceSet<E> set;
        private final boolean canFinish;
        private final int maxIndex;
        private int nextIndex;
        private E pendingValue;
        private boolean finished;
        private E lastReturned;
        
        private BaseIterator(final IteratorSafeOrderedReferenceSet<E> set, final boolean canFinish, final int maxIndex) {
            this.set = set;
            this.canFinish = canFinish;
            this.maxIndex = maxIndex;
        }
        
        @Override
        public boolean hasNext() {
            if (this.finished) {
                return false;
            }
            if (this.pendingValue != null) {
                return true;
            }
            final E[] elements = this.set.listElements;
            int index = this.nextIndex;
            for (int len = Math.min(this.maxIndex, this.set.listSize); index < len; ++index) {
                final E element = elements[index];
                if (element != null) {
                    this.pendingValue = element;
                    this.nextIndex = index + 1;
                    return true;
                }
            }
            this.nextIndex = index;
            return false;
        }
        
        @Override
        public E next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            final E ret = this.pendingValue;
            this.pendingValue = null;
            return this.lastReturned = ret;
        }
        
        @Override
        public void remove() {
            final E lastReturned = this.lastReturned;
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            this.lastReturned = null;
            this.set.remove(lastReturned);
        }
        
        @Override
        public void finishedIterating() {
            if (this.finished || !this.canFinish) {
                throw new IllegalStateException();
            }
            this.lastReturned = null;
            this.finished = true;
            this.set.finishRawIterator();
        }
    }
    
    public interface Iterator<E> extends java.util.Iterator<E>
    {
        void finishedIterating();
    }
}
