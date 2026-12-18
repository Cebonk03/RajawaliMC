// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Comparator;
import java.util.Enumeration;
import com.google.common.base.Function;
import com.google.common.base.Optional;
import com.google.common.base.Predicates;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Arrays;
import com.google.common.annotations.GwtIncompatible;
import java.util.List;
import java.util.Objects;
import com.google.common.base.Predicate;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Collection;
import com.google.common.primitives.Ints;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Iterators
{
    private Iterators() {
    }
    
    static <T> UnmodifiableIterator<T> emptyIterator() {
        return (UnmodifiableIterator<T>)emptyListIterator();
    }
    
    static <T> UnmodifiableListIterator<T> emptyListIterator() {
        return (UnmodifiableListIterator<T>)ArrayItr.EMPTY;
    }
    
    static <T> Iterator<T> emptyModifiableIterator() {
        return (Iterator<T>)Iterators.EmptyModifiableIterator.INSTANCE;
    }
    
    public static <T> UnmodifiableIterator<T> unmodifiableIterator(final Iterator<? extends T> iterator) {
        Preconditions.checkNotNull(iterator);
        if (iterator instanceof UnmodifiableIterator) {
            final UnmodifiableIterator<T> result = (UnmodifiableIterator)iterator;
            return result;
        }
        return new UnmodifiableIterator<T>() {
            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }
            
            @ParametricNullness
            @Override
            public T next() {
                return iterator.next();
            }
        };
    }
    
    @Deprecated
    @InlineMe(replacement = "checkNotNull(iterator)", staticImports = { "com.google.common.base.Preconditions.checkNotNull" })
    public static <T> UnmodifiableIterator<T> unmodifiableIterator(final UnmodifiableIterator<T> iterator) {
        return Preconditions.checkNotNull(iterator);
    }
    
    public static int size(final Iterator<?> iterator) {
        long count = 0L;
        while (iterator.hasNext()) {
            iterator.next();
            ++count;
        }
        return Ints.saturatedCast(count);
    }
    
    public static boolean contains(final Iterator<?> iterator, final Object element) {
        if (element == null) {
            while (iterator.hasNext()) {
                if (iterator.next() == null) {
                    return true;
                }
            }
        }
        else {
            while (iterator.hasNext()) {
                if (element.equals(iterator.next())) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @CanIgnoreReturnValue
    public static boolean removeAll(final Iterator<?> removeFrom, final Collection<?> elementsToRemove) {
        Preconditions.checkNotNull(elementsToRemove);
        boolean result = false;
        while (removeFrom.hasNext()) {
            if (elementsToRemove.contains(removeFrom.next())) {
                removeFrom.remove();
                result = true;
            }
        }
        return result;
    }
    
    @CanIgnoreReturnValue
    public static <T> boolean removeIf(final Iterator<T> removeFrom, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(predicate);
        boolean modified = false;
        while (removeFrom.hasNext()) {
            if (predicate.apply(removeFrom.next())) {
                removeFrom.remove();
                modified = true;
            }
        }
        return modified;
    }
    
    @CanIgnoreReturnValue
    public static boolean retainAll(final Iterator<?> removeFrom, final Collection<?> elementsToRetain) {
        Preconditions.checkNotNull(elementsToRetain);
        boolean result = false;
        while (removeFrom.hasNext()) {
            if (!elementsToRetain.contains(removeFrom.next())) {
                removeFrom.remove();
                result = true;
            }
        }
        return result;
    }
    
    public static boolean elementsEqual(final Iterator<?> iterator1, final Iterator<?> iterator2) {
        while (iterator1.hasNext()) {
            if (!iterator2.hasNext()) {
                return false;
            }
            final Object o1 = iterator1.next();
            final Object o2 = iterator2.next();
            if (!Objects.equals(o1, o2)) {
                return false;
            }
        }
        return !iterator2.hasNext();
    }
    
    public static String toString(final Iterator<?> iterator) {
        final StringBuilder sb = new StringBuilder().append('[');
        boolean first = true;
        while (iterator.hasNext()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(iterator.next());
        }
        return sb.append(']').toString();
    }
    
    @ParametricNullness
    public static <T> T getOnlyElement(final Iterator<T> iterator) {
        final T first = iterator.next();
        if (!iterator.hasNext()) {
            return first;
        }
        final StringBuilder sb = new StringBuilder().append("expected one element but was: <").append(first);
        for (int i = 0; i < 4 && iterator.hasNext(); ++i) {
            sb.append(", ").append(iterator.next());
        }
        if (iterator.hasNext()) {
            sb.append(", ...");
        }
        sb.append('>');
        throw new IllegalArgumentException(sb.toString());
    }
    
    @ParametricNullness
    public static <T> T getOnlyElement(final Iterator<? extends T> iterator, @ParametricNullness final T defaultValue) {
        return iterator.hasNext() ? getOnlyElement((Iterator<T>)iterator) : defaultValue;
    }
    
    @GwtIncompatible
    public static <T> T[] toArray(final Iterator<? extends T> iterator, final Class<T> type) {
        final List<T> list = (List<T>)Lists.newArrayList((Iterator<?>)iterator);
        return Iterables.toArray((Iterable<? extends T>)list, type);
    }
    
    @CanIgnoreReturnValue
    public static <T> boolean addAll(final Collection<T> addTo, final Iterator<? extends T> iterator) {
        Preconditions.checkNotNull(addTo);
        Preconditions.checkNotNull(iterator);
        boolean wasModified = false;
        while (iterator.hasNext()) {
            wasModified |= addTo.add((T)iterator.next());
        }
        return wasModified;
    }
    
    public static int frequency(final Iterator<?> iterator, final Object element) {
        int count = 0;
        while (contains(iterator, element)) {
            ++count;
        }
        return count;
    }
    
    public static <T> Iterator<T> cycle(final Iterable<T> iterable) {
        Preconditions.checkNotNull(iterable);
        return (Iterator<T>)new Iterators.Iterators$2((Iterable)iterable);
    }
    
    @SafeVarargs
    public static <T> Iterator<T> cycle(final T... elements) {
        return cycle(Lists.newArrayList(elements));
    }
    
    private static <I extends Iterator<?>> Iterator<I> consumingForArray(final I... elements) {
        return (Iterator<I>)new Iterators.Iterators$3((Iterator[])elements);
    }
    
    public static <T> Iterator<T> concat(final Iterator<? extends T> a, final Iterator<? extends T> b) {
        Preconditions.checkNotNull(a);
        Preconditions.checkNotNull(b);
        return concat((Iterator<? extends Iterator<? extends T>>)consumingForArray(a, b));
    }
    
    public static <T> Iterator<T> concat(final Iterator<? extends T> a, final Iterator<? extends T> b, final Iterator<? extends T> c) {
        Preconditions.checkNotNull(a);
        Preconditions.checkNotNull(b);
        Preconditions.checkNotNull(c);
        return concat((Iterator<? extends Iterator<? extends T>>)consumingForArray(a, b, c));
    }
    
    public static <T> Iterator<T> concat(final Iterator<? extends T> a, final Iterator<? extends T> b, final Iterator<? extends T> c, final Iterator<? extends T> d) {
        Preconditions.checkNotNull(a);
        Preconditions.checkNotNull(b);
        Preconditions.checkNotNull(c);
        Preconditions.checkNotNull(d);
        return concat((Iterator<? extends Iterator<? extends T>>)consumingForArray(a, b, c, d));
    }
    
    @SafeVarargs
    public static <T> Iterator<T> concat(final Iterator<? extends T>... inputs) {
        return (Iterator<T>)concatNoDefensiveCopy((Iterator<?>[])Arrays.copyOf((Iterator<? extends T>[])inputs, inputs.length));
    }
    
    public static <T> Iterator<T> concat(final Iterator<? extends Iterator<? extends T>> inputs) {
        return (Iterator<T>)new Iterators.ConcatenatedIterator((Iterator)inputs);
    }
    
    static <T> Iterator<T> concatNoDefensiveCopy(final Iterator<? extends T>... inputs) {
        for (final Iterator<? extends T> input : Preconditions.checkNotNull(inputs)) {
            Preconditions.checkNotNull(input);
        }
        return concat((Iterator<? extends Iterator<? extends T>>)consumingForArray((Iterator<? extends T>[])inputs));
    }
    
    public static <T> UnmodifiableIterator<List<T>> partition(final Iterator<T> iterator, final int size) {
        return partitionImpl(iterator, size, false);
    }
    
    public static <T> UnmodifiableIterator<List<T>> paddedPartition(final Iterator<T> iterator, final int size) {
        return partitionImpl(iterator, size, true);
    }
    
    private static <T> UnmodifiableIterator<List<T>> partitionImpl(final Iterator<T> iterator, final int size, final boolean pad) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkArgument(size > 0);
        return new UnmodifiableIterator<List<T>>() {
            @Override
            public boolean hasNext() {
                return iterator.hasNext();
            }
            
            @Override
            public List<T> next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                final T[] array = (T[])new Object[size];
                int count;
                for (count = 0; count < size && iterator.hasNext(); ++count) {
                    array[count] = iterator.next();
                }
                for (int i = count; i < size; ++i) {
                    array[i] = null;
                }
                final List<T> list = Collections.unmodifiableList((List<? extends T>)Arrays.asList((T[])array));
                if (pad || count == size) {
                    return list;
                }
                return list.subList(0, count);
            }
        };
    }
    
    public static <T> UnmodifiableIterator<T> filter(final Iterator<T> unfiltered, final Predicate<? super T> retainIfTrue) {
        Preconditions.checkNotNull(unfiltered);
        Preconditions.checkNotNull(retainIfTrue);
        return new AbstractIterator<T>() {
            @Override
            protected T computeNext() {
                while (unfiltered.hasNext()) {
                    final T element = unfiltered.next();
                    if (retainIfTrue.apply(element)) {
                        return element;
                    }
                }
                return this.endOfData();
            }
        };
    }
    
    @GwtIncompatible
    public static <T> UnmodifiableIterator<T> filter(final Iterator<?> unfiltered, final Class<T> desiredType) {
        return filter(unfiltered, Predicates.instanceOf(desiredType));
    }
    
    public static <T> boolean any(final Iterator<T> iterator, final Predicate<? super T> predicate) {
        return indexOf(iterator, predicate) != -1;
    }
    
    public static <T> boolean all(final Iterator<T> iterator, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(predicate);
        while (iterator.hasNext()) {
            final T element = iterator.next();
            if (!predicate.apply(element)) {
                return false;
            }
        }
        return true;
    }
    
    @ParametricNullness
    public static <T> T find(final Iterator<T> iterator, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkNotNull(predicate);
        while (iterator.hasNext()) {
            final T t = iterator.next();
            if (predicate.apply(t)) {
                return t;
            }
        }
        throw new NoSuchElementException();
    }
    
    public static <T> T find(final Iterator<? extends T> iterator, final Predicate<? super T> predicate, final T defaultValue) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkNotNull(predicate);
        while (iterator.hasNext()) {
            final T t = (T)iterator.next();
            if (predicate.apply(t)) {
                return t;
            }
        }
        return defaultValue;
    }
    
    public static <T> Optional<T> tryFind(final Iterator<T> iterator, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkNotNull(predicate);
        while (iterator.hasNext()) {
            final T t = iterator.next();
            if (predicate.apply(t)) {
                return Optional.of(t);
            }
        }
        return Optional.absent();
    }
    
    public static <T> int indexOf(final Iterator<T> iterator, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(predicate, (Object)"predicate");
        int i = 0;
        while (iterator.hasNext()) {
            final T current = iterator.next();
            if (predicate.apply(current)) {
                return i;
            }
            ++i;
        }
        return -1;
    }
    
    public static <F, T> Iterator<T> transform(final Iterator<F> fromIterator, final Function<? super F, ? extends T> function) {
        Preconditions.checkNotNull(function);
        return new TransformedIterator<F, T>(fromIterator) {
            @ParametricNullness
            @Override
            T transform(@ParametricNullness final F from) {
                return function.apply(from);
            }
        };
    }
    
    @ParametricNullness
    public static <T> T get(final Iterator<T> iterator, final int position) {
        checkNonnegative(position);
        final int skipped = advance(iterator, position);
        if (!iterator.hasNext()) {
            throw new IndexOutOfBoundsException("position (" + position + ") must be less than the number of elements that remained (" + skipped + ")");
        }
        return iterator.next();
    }
    
    @ParametricNullness
    public static <T> T get(final Iterator<? extends T> iterator, final int position, @ParametricNullness final T defaultValue) {
        checkNonnegative(position);
        advance(iterator, position);
        return getNext(iterator, defaultValue);
    }
    
    static void checkNonnegative(final int position) {
        if (position < 0) {
            throw new IndexOutOfBoundsException("position (" + position + ") must not be negative");
        }
    }
    
    @ParametricNullness
    public static <T> T getNext(final Iterator<? extends T> iterator, @ParametricNullness final T defaultValue) {
        return iterator.hasNext() ? iterator.next() : defaultValue;
    }
    
    @ParametricNullness
    public static <T> T getLast(final Iterator<T> iterator) {
        T current;
        do {
            current = iterator.next();
        } while (iterator.hasNext());
        return current;
    }
    
    @ParametricNullness
    public static <T> T getLast(final Iterator<? extends T> iterator, @ParametricNullness final T defaultValue) {
        return iterator.hasNext() ? getLast((Iterator<T>)iterator) : defaultValue;
    }
    
    @CanIgnoreReturnValue
    public static int advance(final Iterator<?> iterator, final int numberToAdvance) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkArgument(numberToAdvance >= 0, (Object)"numberToAdvance must be nonnegative");
        int i;
        for (i = 0; i < numberToAdvance && iterator.hasNext(); ++i) {
            iterator.next();
        }
        return i;
    }
    
    public static <T> Iterator<T> limit(final Iterator<T> iterator, final int limitSize) {
        Preconditions.checkNotNull(iterator);
        Preconditions.checkArgument(limitSize >= 0, (Object)"limit is negative");
        return (Iterator<T>)new Iterators.Iterators$7(limitSize, (Iterator)iterator);
    }
    
    public static <T> Iterator<T> consumingIterator(final Iterator<T> iterator) {
        Preconditions.checkNotNull(iterator);
        return (Iterator<T>)new Iterators.Iterators$8((Iterator)iterator);
    }
    
    static <T> T pollNext(final Iterator<T> iterator) {
        if (iterator.hasNext()) {
            final T result = iterator.next();
            iterator.remove();
            return result;
        }
        return null;
    }
    
    static void clear(final Iterator<?> iterator) {
        Preconditions.checkNotNull(iterator);
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }
    
    @SafeVarargs
    public static <T> UnmodifiableIterator<T> forArray(final T... array) {
        return forArrayWithPosition(array, 0);
    }
    
    static <T> UnmodifiableListIterator<T> forArrayWithPosition(final T[] array, final int position) {
        if (array.length == 0) {
            Preconditions.checkPositionIndex(position, array.length);
            return emptyListIterator();
        }
        return new ArrayItr<T>(array, position);
    }
    
    public static <T> UnmodifiableIterator<T> singletonIterator(@ParametricNullness final T value) {
        return new SingletonIterator<T>(value);
    }
    
    public static <T> UnmodifiableIterator<T> forEnumeration(final Enumeration<T> enumeration) {
        Preconditions.checkNotNull(enumeration);
        return new UnmodifiableIterator<T>() {
            @Override
            public boolean hasNext() {
                return enumeration.hasMoreElements();
            }
            
            @ParametricNullness
            @Override
            public T next() {
                return enumeration.nextElement();
            }
        };
    }
    
    public static <T> Enumeration<T> asEnumeration(final Iterator<T> iterator) {
        Preconditions.checkNotNull(iterator);
        return (Enumeration<T>)new Iterators.Iterators$10((Iterator)iterator);
    }
    
    public static <T> PeekingIterator<T> peekingIterator(final Iterator<? extends T> iterator) {
        if (iterator instanceof Iterators.PeekingImpl) {
            final Iterators.PeekingImpl<T> peeking = (Iterators.PeekingImpl<T>)iterator;
            return (PeekingIterator<T>)peeking;
        }
        return (PeekingIterator<T>)new Iterators.PeekingImpl((Iterator)iterator);
    }
    
    @Deprecated
    @InlineMe(replacement = "checkNotNull(iterator)", staticImports = { "com.google.common.base.Preconditions.checkNotNull" })
    public static <T> PeekingIterator<T> peekingIterator(final PeekingIterator<T> iterator) {
        return Preconditions.checkNotNull(iterator);
    }
    
    public static <T> UnmodifiableIterator<T> mergeSorted(final Iterable<? extends Iterator<? extends T>> iterators, final Comparator<? super T> comparator) {
        Preconditions.checkNotNull(iterators, (Object)"iterators");
        Preconditions.checkNotNull(comparator, (Object)"comparator");
        return new MergingIterator<T>(iterators, comparator);
    }
    
    private static final class ArrayItr<T> extends AbstractIndexedListIterator<T>
    {
        static final UnmodifiableListIterator<Object> EMPTY;
        private final T[] array;
        
        ArrayItr(final T[] array, final int position) {
            super(array.length, position);
            this.array = array;
        }
        
        @ParametricNullness
        @Override
        protected T get(final int index) {
            return this.array[index];
        }
        
        static {
            EMPTY = new ArrayItr<Object>(new Object[0], 0);
        }
    }
    
    private static final class SingletonIterator<T> extends UnmodifiableIterator<T>
    {
        private final T value;
        private boolean done;
        
        SingletonIterator(final T value) {
            this.value = value;
        }
        
        @Override
        public boolean hasNext() {
            return !this.done;
        }
        
        @ParametricNullness
        @Override
        public T next() {
            if (this.done) {
                throw new NoSuchElementException();
            }
            this.done = true;
            return this.value;
        }
    }
    
    private static final class MergingIterator<T> extends UnmodifiableIterator<T>
    {
        final Queue<MergingIterator.IndexedIterator<T>> queue;
        
        MergingIterator(final Iterable<? extends Iterator<? extends T>> iterators, final Comparator<? super T> itemComparator) {
            final Comparator<MergingIterator.IndexedIterator<T>> heapComparator = (o1, o2) -> ComparisonChain.start().compare(o1.iterator.peek(), o2.iterator.peek(), itemComparator).compare(o1.index, o2.index).result();
            this.queue = new PriorityQueue<MergingIterator.IndexedIterator<T>>(2, heapComparator);
            int index = 0;
            for (final Iterator<? extends T> iterator : iterators) {
                if (iterator.hasNext()) {
                    this.queue.add((MergingIterator.IndexedIterator<T>)new MergingIterator.IndexedIterator((PeekingIterator)Iterators.peekingIterator((Iterator<?>)iterator), index++));
                }
            }
        }
        
        @Override
        public boolean hasNext() {
            return !this.queue.isEmpty();
        }
        
        @ParametricNullness
        @Override
        public T next() {
            final MergingIterator.IndexedIterator<T> nextIndexed = this.queue.remove();
            final PeekingIterator<T> nextIter = nextIndexed.iterator;
            final T next = nextIter.next();
            if (nextIter.hasNext()) {
                this.queue.add(nextIndexed);
            }
            return next;
        }
    }
}
