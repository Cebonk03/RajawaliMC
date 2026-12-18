// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.NoSuchElementException;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.Comparator;
import ca.spottedleaf.moonrise.patches.chunk_system.util.ChunkSystemSortedArraySet;
import java.util.AbstractSet;

public class SortedArraySet<T> extends AbstractSet<T> implements ChunkSystemSortedArraySet<T>
{
    private static final int DEFAULT_INITIAL_CAPACITY = 10;
    private final Comparator<T> comparator;
    T[] contents;
    int size;
    
    @Override
    public final boolean removeIf(final Predicate<? super T> filter) {
        int i = 0;
        final int len = this.size;
        final T[] backingArray = this.contents;
        while (i < len) {
            if (!filter.test(backingArray[i++])) {
                continue;
            }
            int lastIndex = i - 1;
            while (i < len) {
                final T curr = backingArray[i];
                if (!filter.test(curr)) {
                    backingArray[lastIndex++] = curr;
                }
                ++i;
            }
            Arrays.fill(backingArray, lastIndex, len, null);
            this.size = lastIndex;
            return true;
        }
        return false;
    }
    
    @Override
    public final T moonrise$replace(final T object) {
        final int index = this.findIndex(object);
        if (index >= 0) {
            final T old = this.contents[index];
            this.contents[index] = object;
            return old;
        }
        this.addInternal(object, getInsertionPosition(index));
        return object;
    }
    
    @Override
    public final T moonrise$removeAndGet(final T object) {
        final int i = this.findIndex(object);
        if (i >= 0) {
            final T ret = this.contents[i];
            this.removeInternal(i);
            return ret;
        }
        return null;
    }
    
    @Override
    public final SortedArraySet<T> moonrise$copy() {
        final SortedArraySet<T> ret = create(this.comparator, 0);
        ret.size = this.size;
        ret.contents = Arrays.copyOf(this.contents, this.size);
        return ret;
    }
    
    @Override
    public Object[] moonrise$copyBackingArray() {
        return this.contents.clone();
    }
    
    private SortedArraySet(final int initialCapacity, final Comparator<T> comparator) {
        this.comparator = comparator;
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Initial capacity (" + initialCapacity + ") is negative");
        }
        this.contents = castRawArray(new Object[initialCapacity]);
    }
    
    public static <T extends Comparable<T>> SortedArraySet<T> create() {
        return create(10);
    }
    
    public static <T extends Comparable<T>> SortedArraySet<T> create(final int initialCapacity) {
        return new SortedArraySet<T>(initialCapacity, Comparator.naturalOrder());
    }
    
    public static <T> SortedArraySet<T> create(final Comparator<T> comparator) {
        return create(comparator, 10);
    }
    
    public static <T> SortedArraySet<T> create(final Comparator<T> comparator, final int initialCapacity) {
        return new SortedArraySet<T>(initialCapacity, comparator);
    }
    
    private static <T> T[] castRawArray(final Object[] array) {
        return (T[])array;
    }
    
    private int findIndex(final T object) {
        return Arrays.binarySearch(this.contents, 0, this.size, object, this.comparator);
    }
    
    private static int getInsertionPosition(final int index) {
        return -index - 1;
    }
    
    @Override
    public boolean add(final T element) {
        final int i = this.findIndex(element);
        if (i >= 0) {
            return false;
        }
        final int insertionPosition = getInsertionPosition(i);
        this.addInternal(element, insertionPosition);
        return true;
    }
    
    private void grow(int size) {
        if (size > this.contents.length) {
            if (this.contents != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
                size = Util.growByHalf(this.contents.length, size);
            }
            else if (size < 10) {
                size = 10;
            }
            final Object[] objects = new Object[size];
            System.arraycopy(this.contents, 0, objects, 0, this.size);
            this.contents = castRawArray(objects);
        }
    }
    
    private void addInternal(final T element, final int index) {
        this.grow(this.size + 1);
        if (index != this.size) {
            System.arraycopy(this.contents, index, this.contents, index + 1, this.size - index);
        }
        this.contents[index] = element;
        ++this.size;
    }
    
    void removeInternal(final int index) {
        --this.size;
        if (index != this.size) {
            System.arraycopy(this.contents, index + 1, this.contents, index, this.size - index);
        }
        this.contents[this.size] = null;
    }
    
    private T getInternal(final int index) {
        return this.contents[index];
    }
    
    public T addOrGet(final T element) {
        final int i = this.findIndex(element);
        if (i >= 0) {
            return this.getInternal(i);
        }
        this.addInternal(element, getInsertionPosition(i));
        return element;
    }
    
    @Override
    public boolean remove(final Object element) {
        final int i = this.findIndex(element);
        if (i >= 0) {
            this.removeInternal(i);
            return true;
        }
        return false;
    }
    
    public T get(final T element) {
        final int i = this.findIndex(element);
        return (i >= 0) ? this.getInternal(i) : null;
    }
    
    public T first() {
        return this.getInternal(0);
    }
    
    public T last() {
        return this.getInternal(this.size - 1);
    }
    
    @Override
    public boolean contains(final Object element) {
        final int i = this.findIndex(element);
        return i >= 0;
    }
    
    @Override
    public Iterator<T> iterator() {
        return new ArrayIterator();
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public Object[] toArray() {
        return Arrays.copyOf(this.contents, this.size, (Class<? extends Object[]>)Object[].class);
    }
    
    @Override
    public <U> U[] toArray(final U[] output) {
        if (output.length < this.size) {
            return Arrays.copyOf(this.contents, this.size, (Class<? extends U[]>)output.getClass());
        }
        System.arraycopy(this.contents, 0, output, 0, this.size);
        if (output.length > this.size) {
            output[this.size] = null;
        }
        return output;
    }
    
    @Override
    public void clear() {
        Arrays.fill(this.contents, 0, this.size, null);
        this.size = 0;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other instanceof SortedArraySet) {
            final SortedArraySet<?> set = (SortedArraySet<?>)other;
            if (this.comparator.equals(set.comparator)) {
                return this.size == set.size && Arrays.equals(this.contents, (Object[])set.contents);
            }
        }
        return super.equals(other);
    }
    
    class ArrayIterator implements Iterator<T>
    {
        private int index;
        private int last;
        
        ArrayIterator() {
            this.last = -1;
        }
        
        @Override
        public boolean hasNext() {
            return this.index < SortedArraySet.this.size;
        }
        
        @Override
        public T next() {
            if (this.index >= SortedArraySet.this.size) {
                throw new NoSuchElementException();
            }
            this.last = this.index++;
            return SortedArraySet.this.contents[this.last];
        }
        
        @Override
        public void remove() {
            if (this.last == -1) {
                throw new IllegalStateException();
            }
            SortedArraySet.this.removeInternal(this.last);
            --this.index;
            this.last = -1;
        }
    }
}
