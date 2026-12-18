// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.chars.CharConsumer;
import java.util.Comparator;
import java.util.function.Consumer;
import java.io.Serializable;
import it.unimi.dsi.fastutil.chars.CharSpliterator;
import it.unimi.dsi.fastutil.shorts.ShortSpliterator;
import it.unimi.dsi.fastutil.bytes.ByteSpliterator;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.Spliterator;

public final class IntSpliterators
{
    static final int BASE_SPLITERATOR_CHARACTERISTICS = 256;
    public static final int COLLECTION_SPLITERATOR_CHARACTERISTICS = 320;
    public static final int LIST_SPLITERATOR_CHARACTERISTICS = 16720;
    public static final int SET_SPLITERATOR_CHARACTERISTICS = 321;
    private static final int SORTED_CHARACTERISTICS = 20;
    public static final int SORTED_SET_SPLITERATOR_CHARACTERISTICS = 341;
    public static final EmptySpliterator EMPTY_SPLITERATOR;
    
    private IntSpliterators() {
    }
    
    public static IntSpliterator singleton(final int element) {
        return new SingletonSpliterator(element);
    }
    
    public static IntSpliterator singleton(final int element, final IntComparator comparator) {
        return new SingletonSpliterator(element, comparator);
    }
    
    public static IntSpliterator wrap(final int[] array, final int offset, final int length) {
        IntArrays.ensureOffsetLength(array, offset, length);
        return (IntSpliterator)new IntSpliterators.ArraySpliterator(array, offset, length, 0);
    }
    
    public static IntSpliterator wrap(final int[] array) {
        return (IntSpliterator)new IntSpliterators.ArraySpliterator(array, 0, array.length, 0);
    }
    
    public static IntSpliterator wrap(final int[] array, final int offset, final int length, final int additionalCharacteristics) {
        IntArrays.ensureOffsetLength(array, offset, length);
        return (IntSpliterator)new IntSpliterators.ArraySpliterator(array, offset, length, additionalCharacteristics);
    }
    
    public static IntSpliterator wrapPreSorted(final int[] array, final int offset, final int length, final int additionalCharacteristics, final IntComparator comparator) {
        IntArrays.ensureOffsetLength(array, offset, length);
        return (IntSpliterator)new IntSpliterators.ArraySpliteratorWithComparator(array, offset, length, additionalCharacteristics, comparator);
    }
    
    public static IntSpliterator wrapPreSorted(final int[] array, final int offset, final int length, final IntComparator comparator) {
        return wrapPreSorted(array, offset, length, 0, comparator);
    }
    
    public static IntSpliterator wrapPreSorted(final int[] array, final IntComparator comparator) {
        return wrapPreSorted(array, 0, array.length, comparator);
    }
    
    public static IntSpliterator asIntSpliterator(final Spliterator i) {
        if (i instanceof IntSpliterator) {
            return (IntSpliterator)i;
        }
        if (i instanceof Spliterator.OfInt) {
            return (IntSpliterator)new IntSpliterators.PrimitiveSpliteratorWrapper((Spliterator.OfInt)i);
        }
        return (IntSpliterator)new IntSpliterators.SpliteratorWrapper(i);
    }
    
    public static IntSpliterator asIntSpliterator(final Spliterator i, final IntComparator comparatorOverride) {
        if (i instanceof IntSpliterator) {
            throw new IllegalArgumentException("Cannot override comparator on instance that is already a " + IntSpliterator.class.getSimpleName());
        }
        if (i instanceof Spliterator.OfInt) {
            return (IntSpliterator)new IntSpliterators.PrimitiveSpliteratorWrapperWithComparator((Spliterator.OfInt)i, comparatorOverride);
        }
        return (IntSpliterator)new IntSpliterators.SpliteratorWrapperWithComparator(i, comparatorOverride);
    }
    
    public static void onEachMatching(final IntSpliterator spliterator, final IntPredicate predicate, final IntConsumer action) {
        Objects.requireNonNull(predicate);
        Objects.requireNonNull(action);
        spliterator.forEachRemaining(value -> {
            if (predicate.test(value)) {
                action.accept(value);
            }
        });
    }
    
    public static IntSpliterator fromTo(final int from, final int to) {
        return (IntSpliterator)new IntSpliterators.IntervalSpliterator(from, to);
    }
    
    public static IntSpliterator concat(final IntSpliterator... a) {
        return concat(a, 0, a.length);
    }
    
    public static IntSpliterator concat(final IntSpliterator[] a, final int offset, final int length) {
        return (IntSpliterator)new IntSpliterators.SpliteratorConcatenator(a, offset, length);
    }
    
    public static IntSpliterator asSpliterator(final IntIterator iter, final long size, final int additionalCharacterisitcs) {
        return (IntSpliterator)new IntSpliterators.SpliteratorFromIterator(iter, size, additionalCharacterisitcs);
    }
    
    public static IntSpliterator asSpliteratorFromSorted(final IntIterator iter, final long size, final int additionalCharacterisitcs, final IntComparator comparator) {
        return (IntSpliterator)new IntSpliterators.SpliteratorFromIteratorWithComparator(iter, size, additionalCharacterisitcs, comparator);
    }
    
    public static IntSpliterator asSpliteratorUnknownSize(final IntIterator iter, final int characterisitcs) {
        return (IntSpliterator)new IntSpliterators.SpliteratorFromIterator(iter, characterisitcs);
    }
    
    public static IntSpliterator asSpliteratorFromSortedUnknownSize(final IntIterator iter, final int additionalCharacterisitcs, final IntComparator comparator) {
        return (IntSpliterator)new IntSpliterators.SpliteratorFromIteratorWithComparator(iter, additionalCharacterisitcs, comparator);
    }
    
    public static IntIterator asIterator(final IntSpliterator spliterator) {
        return (IntIterator)new IntSpliterators.IteratorFromSpliterator(spliterator);
    }
    
    public static IntSpliterator wrap(final ByteSpliterator spliterator) {
        return (IntSpliterator)new IntSpliterators.ByteSpliteratorWrapper(spliterator);
    }
    
    public static IntSpliterator wrap(final ShortSpliterator spliterator) {
        return (IntSpliterator)new IntSpliterators.ShortSpliteratorWrapper(spliterator);
    }
    
    public static IntSpliterator wrap(final CharSpliterator spliterator) {
        return new CharSpliteratorWrapper(spliterator);
    }
    
    static {
        EMPTY_SPLITERATOR = new EmptySpliterator();
    }
    
    public static class EmptySpliterator implements IntSpliterator, Serializable, Cloneable
    {
        private static final long serialVersionUID = 8379247926738230492L;
        private static final int CHARACTERISTICS = 16448;
        
        protected EmptySpliterator() {
        }
        
        @Override
        public boolean tryAdvance(final IntConsumer action) {
            return false;
        }
        
        @Deprecated
        @Override
        public boolean tryAdvance(final Consumer<? super Integer> action) {
            return false;
        }
        
        @Override
        public IntSpliterator trySplit() {
            return null;
        }
        
        @Override
        public long estimateSize() {
            return 0L;
        }
        
        @Override
        public int characteristics() {
            return 16448;
        }
        
        @Override
        public void forEachRemaining(final IntConsumer action) {
        }
        
        @Deprecated
        @Override
        public void forEachRemaining(final Consumer<? super Integer> action) {
        }
        
        public Object clone() {
            return IntSpliterators.EMPTY_SPLITERATOR;
        }
        
        private Object readResolve() {
            return IntSpliterators.EMPTY_SPLITERATOR;
        }
    }
    
    private static class SingletonSpliterator implements IntSpliterator
    {
        private final int element;
        private final IntComparator comparator;
        private boolean consumed;
        private static final int CHARACTERISTICS = 17749;
        
        public SingletonSpliterator(final int element) {
            this(element, null);
        }
        
        public SingletonSpliterator(final int element, final IntComparator comparator) {
            this.consumed = false;
            this.element = element;
            this.comparator = comparator;
        }
        
        @Override
        public boolean tryAdvance(final IntConsumer action) {
            Objects.requireNonNull(action);
            if (this.consumed) {
                return false;
            }
            this.consumed = true;
            action.accept(this.element);
            return true;
        }
        
        @Override
        public IntSpliterator trySplit() {
            return null;
        }
        
        @Override
        public long estimateSize() {
            return this.consumed ? 0 : 1;
        }
        
        @Override
        public int characteristics() {
            return 17749;
        }
        
        @Override
        public void forEachRemaining(final IntConsumer action) {
            Objects.requireNonNull(action);
            if (!this.consumed) {
                this.consumed = true;
                action.accept(this.element);
            }
        }
        
        @Override
        public IntComparator getComparator() {
            return this.comparator;
        }
        
        @Override
        public long skip(final long n) {
            if (n < 0L) {
                throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            }
            if (n == 0L || this.consumed) {
                return 0L;
            }
            this.consumed = true;
            return 1L;
        }
    }
    
    private static final class CharSpliteratorWrapper implements IntSpliterator
    {
        final CharSpliterator spliterator;
        
        public CharSpliteratorWrapper(final CharSpliterator spliterator) {
            this.spliterator = spliterator;
        }
        
        @Override
        public boolean tryAdvance(final IntConsumer action) {
            Objects.requireNonNull(action);
            final CharSpliterator spliterator = this.spliterator;
            Objects.requireNonNull(action);
            return ((Spliterator.OfPrimitive<T, CharConsumer, T_SPLITR>)spliterator).tryAdvance(action::accept);
        }
        
        @Override
        public void forEachRemaining(final IntConsumer action) {
            Objects.requireNonNull(action);
            final CharSpliterator spliterator = this.spliterator;
            Objects.requireNonNull(action);
            ((Spliterator.OfPrimitive<T, CharConsumer, T_SPLITR>)spliterator).forEachRemaining(action::accept);
        }
        
        @Override
        public long estimateSize() {
            return this.spliterator.estimateSize();
        }
        
        @Override
        public int characteristics() {
            return this.spliterator.characteristics();
        }
        
        @Override
        public long skip(final long n) {
            return this.spliterator.skip(n);
        }
        
        @Override
        public IntSpliterator trySplit() {
            final CharSpliterator possibleSplit = this.spliterator.trySplit();
            if (possibleSplit == null) {
                return null;
            }
            return new CharSpliteratorWrapper(possibleSplit);
        }
    }
}
