// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.NoSuchElementException;
import java.io.Serializable;
import it.unimi.dsi.fastutil.floats.FloatIterator;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.chars.CharIterator;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import it.unimi.dsi.fastutil.bytes.ByteIterator;
import java.util.Objects;
import java.util.function.DoublePredicate;
import java.util.ListIterator;
import java.util.PrimitiveIterator;
import java.util.Iterator;
import it.unimi.dsi.fastutil.BigArrays;

public final class DoubleIterators
{
    public static final EmptyIterator EMPTY_ITERATOR;
    
    private DoubleIterators() {
    }
    
    public static DoubleListIterator singleton(final double element) {
        return (DoubleListIterator)new DoubleIterators.SingletonIterator(element);
    }
    
    public static DoubleListIterator wrap(final double[] array, final int offset, final int length) {
        DoubleArrays.ensureOffsetLength(array, offset, length);
        return (DoubleListIterator)new DoubleIterators.ArrayIterator(array, offset, length);
    }
    
    public static DoubleListIterator wrap(final double[] array) {
        return (DoubleListIterator)new DoubleIterators.ArrayIterator(array, 0, array.length);
    }
    
    public static int unwrap(final DoubleIterator i, final double[] array, int offset, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        if (offset < 0 || offset + max > array.length) {
            throw new IllegalArgumentException();
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            array[offset++] = i.nextDouble();
        }
        return max - j - 1;
    }
    
    public static int unwrap(final DoubleIterator i, final double[] array) {
        return unwrap(i, array, 0, array.length);
    }
    
    public static double[] unwrap(final DoubleIterator i, int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        double[] array = new double[16];
        int j = 0;
        while (max-- != 0 && i.hasNext()) {
            if (j == array.length) {
                array = DoubleArrays.grow(array, j + 1);
            }
            array[j++] = i.nextDouble();
        }
        return DoubleArrays.trim(array, j);
    }
    
    public static double[] unwrap(final DoubleIterator i) {
        return unwrap(i, Integer.MAX_VALUE);
    }
    
    public static long unwrap(final DoubleIterator i, final double[][] array, long offset, final long max) {
        if (max < 0L) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        if (offset < 0L || offset + max > BigArrays.length(array)) {
            throw new IllegalArgumentException();
        }
        long j = max;
        while (j-- != 0L && i.hasNext()) {
            BigArrays.set(array, offset++, i.nextDouble());
        }
        return max - j - 1L;
    }
    
    public static long unwrap(final DoubleIterator i, final double[][] array) {
        return unwrap(i, array, 0L, BigArrays.length(array));
    }
    
    public static int unwrap(final DoubleIterator i, final DoubleCollection c, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            c.add(i.nextDouble());
        }
        return max - j - 1;
    }
    
    public static double[][] unwrapBig(final DoubleIterator i, long max) {
        if (max < 0L) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        double[][] array = DoubleBigArrays.newBigArray(16L);
        long j = 0L;
        while (max-- != 0L && i.hasNext()) {
            if (j == BigArrays.length(array)) {
                array = BigArrays.grow(array, j + 1L);
            }
            BigArrays.set(array, j++, i.nextDouble());
        }
        return BigArrays.trim(array, j);
    }
    
    public static double[][] unwrapBig(final DoubleIterator i) {
        return unwrapBig(i, Long.MAX_VALUE);
    }
    
    public static long unwrap(final DoubleIterator i, final DoubleCollection c) {
        long n = 0L;
        while (i.hasNext()) {
            c.add(i.nextDouble());
            ++n;
        }
        return n;
    }
    
    public static int pour(final DoubleIterator i, final DoubleCollection s, final int max) {
        if (max < 0) {
            throw new IllegalArgumentException("The maximum number of elements (" + max + ") is negative");
        }
        int j = max;
        while (j-- != 0 && i.hasNext()) {
            s.add(i.nextDouble());
        }
        return max - j - 1;
    }
    
    public static int pour(final DoubleIterator i, final DoubleCollection s) {
        return pour(i, s, Integer.MAX_VALUE);
    }
    
    public static DoubleList pour(final DoubleIterator i, final int max) {
        final DoubleArrayList l = new DoubleArrayList();
        pour(i, l, max);
        l.trim();
        return l;
    }
    
    public static DoubleList pour(final DoubleIterator i) {
        return pour(i, Integer.MAX_VALUE);
    }
    
    public static DoubleIterator asDoubleIterator(final Iterator i) {
        if (i instanceof DoubleIterator) {
            return (DoubleIterator)i;
        }
        if (i instanceof PrimitiveIterator.OfDouble) {
            return (DoubleIterator)new DoubleIterators.PrimitiveIteratorWrapper((PrimitiveIterator.OfDouble)i);
        }
        return new IteratorWrapper(i);
    }
    
    public static DoubleListIterator asDoubleIterator(final ListIterator i) {
        if (i instanceof DoubleListIterator) {
            return (DoubleListIterator)i;
        }
        return (DoubleListIterator)new DoubleIterators.ListIteratorWrapper(i);
    }
    
    public static boolean any(final DoubleIterator iterator, final DoublePredicate predicate) {
        return indexOf(iterator, predicate) != -1;
    }
    
    public static boolean all(final DoubleIterator iterator, final DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        while (iterator.hasNext()) {
            if (!predicate.test(iterator.nextDouble())) {
                return false;
            }
        }
        return true;
    }
    
    public static int indexOf(final DoubleIterator iterator, final DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        int i = 0;
        while (iterator.hasNext()) {
            if (predicate.test(iterator.nextDouble())) {
                return i;
            }
            ++i;
        }
        return -1;
    }
    
    public static DoubleIterator concat(final DoubleIterator... a) {
        return concat(a, 0, a.length);
    }
    
    public static DoubleIterator concat(final DoubleIterator[] a, final int offset, final int length) {
        return (DoubleIterator)new DoubleIterators.IteratorConcatenator(a, offset, length);
    }
    
    public static DoubleIterator unmodifiable(final DoubleIterator i) {
        return (DoubleIterator)new DoubleIterators.UnmodifiableIterator(i);
    }
    
    public static DoubleBidirectionalIterator unmodifiable(final DoubleBidirectionalIterator i) {
        return (DoubleBidirectionalIterator)new DoubleIterators.UnmodifiableBidirectionalIterator(i);
    }
    
    public static DoubleListIterator unmodifiable(final DoubleListIterator i) {
        return (DoubleListIterator)new DoubleIterators.UnmodifiableListIterator(i);
    }
    
    public static DoubleIterator wrap(final ByteIterator iterator) {
        return (DoubleIterator)new DoubleIterators.ByteIteratorWrapper(iterator);
    }
    
    public static DoubleIterator wrap(final ShortIterator iterator) {
        return (DoubleIterator)new DoubleIterators.ShortIteratorWrapper(iterator);
    }
    
    public static DoubleIterator wrap(final CharIterator iterator) {
        return (DoubleIterator)new DoubleIterators.CharIteratorWrapper(iterator);
    }
    
    public static DoubleIterator wrap(final IntIterator iterator) {
        return (DoubleIterator)new DoubleIterators.IntIteratorWrapper(iterator);
    }
    
    public static DoubleIterator wrap(final FloatIterator iterator) {
        return (DoubleIterator)new DoubleIterators.FloatIteratorWrapper(iterator);
    }
    
    static {
        EMPTY_ITERATOR = new EmptyIterator();
    }
    
    public static class EmptyIterator implements DoubleListIterator, Serializable, Cloneable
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
        public double nextDouble() {
            throw new NoSuchElementException();
        }
        
        @Override
        public double previousDouble() {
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
        public void forEachRemaining(final DoubleConsumer action) {
        }
        
        @Deprecated
        @Override
        public void forEachRemaining(final Consumer<? super Double> action) {
        }
        
        public Object clone() {
            return DoubleIterators.EMPTY_ITERATOR;
        }
        
        private Object readResolve() {
            return DoubleIterators.EMPTY_ITERATOR;
        }
    }
    
    private static class IteratorWrapper implements DoubleIterator
    {
        final Iterator<Double> i;
        
        public IteratorWrapper(final Iterator<Double> i) {
            this.i = i;
        }
        
        @Override
        public boolean hasNext() {
            return this.i.hasNext();
        }
        
        @Override
        public void remove() {
            this.i.remove();
        }
        
        @Override
        public double nextDouble() {
            return this.i.next();
        }
        
        @Override
        public void forEachRemaining(final it.unimi.dsi.fastutil.doubles.DoubleConsumer action) {
            this.i.forEachRemaining((Consumer<? super Double>)action);
        }
        
        @Override
        public void forEachRemaining(final DoubleConsumer action) {
            Objects.requireNonNull(action);
            final Iterator<Double> i = this.i;
            Consumer<Double> action2;
            if (action instanceof Consumer) {
                action2 = (Consumer)action;
            }
            else {
                Objects.requireNonNull(action);
                action2 = action::accept;
            }
            i.forEachRemaining(action2);
        }
        
        @Deprecated
        @Override
        public void forEachRemaining(final Consumer<? super Double> action) {
            this.i.forEachRemaining(action);
        }
    }
}
