// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.function.Consumer;
import java.util.NoSuchElementException;
import java.io.Serializable;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.ListIterator;
import it.unimi.dsi.fastutil.BigArrays;
import java.util.Iterator;

public final class ObjectIterators
{
    public static final EmptyIterator EMPTY_ITERATOR;
    
    private ObjectIterators() {
    }
    
    public static <K> ObjectIterator<K> emptyIterator() {
        return ObjectIterators.EMPTY_ITERATOR;
    }
    
    public static <K> ObjectListIterator<K> singleton(final K element) {
        return (ObjectListIterator<K>)new ObjectIterators.SingletonIterator((Object)element);
    }
    
    public static <K> ObjectListIterator<K> wrap(final K[] array, final int offset, final int length) {
        ObjectArrays.ensureOffsetLength(array, offset, length);
        return (ObjectListIterator<K>)new ObjectIterators.ArrayIterator((Object[])array, offset, length);
    }
    
    public static <K> ObjectListIterator<K> wrap(final K[] array) {
        return (ObjectListIterator<K>)new ObjectIterators.ArrayIterator((Object[])array, 0, array.length);
    }
    
    public static <K> int unwrap(final Iterator<? extends K> i, final K[] array, int offset, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        if (offset < 0 || offset + max > array.length) {
            throw new IllegalArgumentException();
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            array[offset++] = (K)i.next();
        }
        return max - j - 1;
    }
    
    public static <K> int unwrap(final Iterator<? extends K> i, final K[] array) {
        return unwrap(i, array, 0, array.length);
    }
    
    public static <K> K[] unwrap(final Iterator<? extends K> i, int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        K[] array = (K[])new Object[16];
        int j = 0;
        while (max-- != 0 && i.hasNext()) {
            if (j == array.length) {
                array = ObjectArrays.grow(array, j + 1);
            }
            array[j++] = (K)i.next();
        }
        return ObjectArrays.trim(array, j);
    }
    
    public static <K> K[] unwrap(final Iterator<? extends K> i) {
        return unwrap(i, Integer.MAX_VALUE);
    }
    
    public static <K> long unwrap(final Iterator<? extends K> i, final K[][] array, long offset, final long max) {
        if (max < 0L) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        if (offset < 0L || offset + max > BigArrays.length((Object[][])array)) {
            throw new IllegalArgumentException();
        }
        long j = max;
        while (j-- != 0L && i.hasNext()) {
            BigArrays.set((Object[][])array, offset++, (Object)i.next());
        }
        return max - j - 1L;
    }
    
    public static <K> long unwrap(final Iterator<? extends K> i, final K[][] array) {
        return unwrap(i, array, 0L, BigArrays.length((Object[][])array));
    }
    
    public static <K> int unwrap(final Iterator<K> i, final ObjectCollection<? super K> c, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            c.add(i.next());
        }
        return max - j - 1;
    }
    
    public static <K> K[][] unwrapBig(final Iterator<? extends K> i, long max) {
        if (max < 0L) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        K[][] array = (K[][])ObjectBigArrays.newBigArray(16L);
        long j = 0L;
        while (max-- != 0L && i.hasNext()) {
            if (j == BigArrays.length((Object[][])array)) {
                array = (K[][])BigArrays.grow((Object[][])array, j + 1L);
            }
            BigArrays.set((Object[][])array, j++, (Object)i.next());
        }
        return (K[][])BigArrays.trim((Object[][])array, j);
    }
    
    public static <K> K[][] unwrapBig(final Iterator<? extends K> i) {
        return unwrapBig(i, Long.MAX_VALUE);
    }
    
    public static <K> long unwrap(final Iterator<K> i, final ObjectCollection<? super K> c) {
        long n = 0L;
        while (i.hasNext()) {
            c.add(i.next());
            ++n;
        }
        return n;
    }
    
    public static <K> int pour(final Iterator<K> i, final ObjectCollection<? super K> s, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            s.add(i.next());
        }
        return max - j - 1;
    }
    
    public static <K> int pour(final Iterator<K> i, final ObjectCollection<? super K> s) {
        return pour(i, s, Integer.MAX_VALUE);
    }
    
    public static <K> ObjectList<K> pour(final Iterator<K> i, final int max) {
        final ObjectArrayList<K> l = new ObjectArrayList<K>();
        pour(i, l, max);
        l.trim();
        return l;
    }
    
    public static <K> ObjectList<K> pour(final Iterator<K> i) {
        return pour(i, Integer.MAX_VALUE);
    }
    
    public static <K> ObjectIterator<K> asObjectIterator(final Iterator<K> i) {
        if (i instanceof ObjectIterator) {
            return (ObjectIterator)i;
        }
        return (ObjectIterator<K>)new ObjectIterators.IteratorWrapper((Iterator)i);
    }
    
    public static <K> ObjectListIterator<K> asObjectIterator(final ListIterator<K> i) {
        if (i instanceof ObjectListIterator) {
            return (ObjectListIterator)i;
        }
        return (ObjectListIterator<K>)new ObjectIterators.ListIteratorWrapper((ListIterator)i);
    }
    
    public static <K> boolean any(final Iterator<K> iterator, final Predicate<? super K> predicate) {
        return indexOf(iterator, predicate) != -1;
    }
    
    public static <K> boolean all(final Iterator<K> iterator, final Predicate<? super K> predicate) {
        Objects.requireNonNull(predicate);
        while (iterator.hasNext()) {
            if (!predicate.test(iterator.next())) {
                return false;
            }
        }
        return true;
    }
    
    public static <K> int indexOf(final Iterator<K> iterator, final Predicate<? super K> predicate) {
        Objects.requireNonNull(predicate);
        int i = 0;
        while (iterator.hasNext()) {
            if (predicate.test(iterator.next())) {
                return i;
            }
            ++i;
        }
        return -1;
    }
    
    @SafeVarargs
    public static <K> ObjectIterator<K> concat(final ObjectIterator<? extends K>... a) {
        return concat(a, 0, a.length);
    }
    
    public static <K> ObjectIterator<K> concat(final ObjectIterator<? extends K>[] a, final int offset, final int length) {
        return (ObjectIterator<K>)new ObjectIterators.IteratorConcatenator((ObjectIterator[])a, offset, length);
    }
    
    public static <K> ObjectIterator<K> unmodifiable(final ObjectIterator<? extends K> i) {
        return (ObjectIterator<K>)new ObjectIterators.UnmodifiableIterator((ObjectIterator)i);
    }
    
    public static <K> ObjectBidirectionalIterator<K> unmodifiable(final ObjectBidirectionalIterator<? extends K> i) {
        return (ObjectBidirectionalIterator<K>)new ObjectIterators.UnmodifiableBidirectionalIterator((ObjectBidirectionalIterator)i);
    }
    
    public static <K> ObjectListIterator<K> unmodifiable(final ObjectListIterator<? extends K> i) {
        return (ObjectListIterator<K>)new ObjectIterators.UnmodifiableListIterator((ObjectListIterator)i);
    }
    
    static {
        EMPTY_ITERATOR = new EmptyIterator();
    }
    
    public static class EmptyIterator<K> implements ObjectListIterator<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyIterator() {
        }
        
        @Override
        public boolean hasNext() {
            return false;
        }
        
        @Override
        public boolean hasPrevious() {
            return false;
        }
        
        @Override
        public K next() {
            throw new NoSuchElementException();
        }
        
        @Override
        public K previous() {
            throw new NoSuchElementException();
        }
        
        @Override
        public int nextIndex() {
            return 0;
        }
        
        @Override
        public int previousIndex() {
            return -1;
        }
        
        @Override
        public int skip(final int n) {
            return 0;
        }
        
        @Override
        public int back(final int n) {
            return 0;
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super K> action) {
        }
        
        public Object clone() {
            return ObjectIterators.EMPTY_ITERATOR;
        }
        
        private Object readResolve() {
            return ObjectIterators.EMPTY_ITERATOR;
        }
    }
}
