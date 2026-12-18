// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.NoSuchElementException;
import com.google.common.math.IntMath;
import java.math.RoundingMode;
import java.util.function.Predicate;
import java.io.Serializable;
import java.util.AbstractList;
import java.util.ListIterator;
import java.util.Objects;
import java.util.RandomAccess;
import com.google.common.base.Function;
import java.util.Arrays;
import java.util.List;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.LinkedList;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.primitives.Ints;
import java.util.Iterator;
import java.util.Collection;
import java.util.Collections;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Lists
{
    private Lists() {
    }
    
    public static <E> ArrayList<E> newArrayList() {
        return new ArrayList<E>();
    }
    
    @SafeVarargs
    public static <E> ArrayList<E> newArrayList(final E... elements) {
        Preconditions.checkNotNull(elements);
        final int capacity = computeArrayListCapacity(elements.length);
        final ArrayList<E> list = new ArrayList<E>(capacity);
        Collections.addAll(list, elements);
        return list;
    }
    
    public static <E> ArrayList<E> newArrayList(final Iterable<? extends E> elements) {
        Preconditions.checkNotNull(elements);
        return (elements instanceof Collection) ? new ArrayList<E>((Collection)elements) : newArrayList(elements.iterator());
    }
    
    public static <E> ArrayList<E> newArrayList(final Iterator<? extends E> elements) {
        final ArrayList<E> list = new ArrayList<E>();
        Iterators.addAll(list, elements);
        return list;
    }
    
    @VisibleForTesting
    static int computeArrayListCapacity(final int arraySize) {
        CollectPreconditions.checkNonnegative(arraySize, "arraySize");
        return Ints.saturatedCast(5L + arraySize + arraySize / 10);
    }
    
    public static <E> ArrayList<E> newArrayListWithCapacity(final int initialArraySize) {
        CollectPreconditions.checkNonnegative(initialArraySize, "initialArraySize");
        return new ArrayList<E>(initialArraySize);
    }
    
    public static <E> ArrayList<E> newArrayListWithExpectedSize(final int estimatedSize) {
        return new ArrayList<E>(computeArrayListCapacity(estimatedSize));
    }
    
    public static <E> LinkedList<E> newLinkedList() {
        return new LinkedList<E>();
    }
    
    public static <E> LinkedList<E> newLinkedList(final Iterable<? extends E> elements) {
        final LinkedList<E> list = new LinkedList<E>();
        Iterables.addAll(list, elements);
        return list;
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @InlineMe(replacement = "new CopyOnWriteArrayList<>()", imports = { "java.util.concurrent.CopyOnWriteArrayList" })
    public static <E> CopyOnWriteArrayList<E> newCopyOnWriteArrayList() {
        return new CopyOnWriteArrayList<E>();
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static <E> CopyOnWriteArrayList<E> newCopyOnWriteArrayList(final Iterable<? extends E> elements) {
        final Collection<? extends E> elementsCollection = (Collection<? extends E>)((elements instanceof Collection) ? ((Iterable<? extends E>)elements) : newArrayList((Iterable<?>)elements));
        return new CopyOnWriteArrayList<E>(elementsCollection);
    }
    
    public static <E> List<E> asList(@ParametricNullness final E first, final E[] rest) {
        return (List<E>)new Lists.OnePlusArrayList((Object)first, (Object[])rest);
    }
    
    public static <E> List<E> asList(@ParametricNullness final E first, @ParametricNullness final E second, final E[] rest) {
        return (List<E>)new Lists.TwoPlusArrayList((Object)first, (Object)second, (Object[])rest);
    }
    
    public static <B> List<List<B>> cartesianProduct(final List<? extends List<? extends B>> lists) {
        return CartesianList.create((List)lists);
    }
    
    @SafeVarargs
    public static <B> List<List<B>> cartesianProduct(final List<? extends B>... lists) {
        return cartesianProduct((List<? extends List<? extends B>>)Arrays.asList((List<? extends B>[])lists));
    }
    
    public static <F, T> List<T> transform(final List<F> fromList, final Function<? super F, ? extends T> function) {
        return (List<T>)((fromList instanceof RandomAccess) ? new TransformingRandomAccessList((List<Object>)fromList, (Function<? super Object, ?>)function) : new Lists.TransformingSequentialList((List)fromList, (Function)function));
    }
    
    public static <T> List<List<T>> partition(final List<T> list, final int size) {
        Preconditions.checkNotNull(list);
        Preconditions.checkArgument(size > 0);
        return (List<List<T>>)((list instanceof RandomAccess) ? new RandomAccessPartition<Object>(list, size) : new Partition(list, size));
    }
    
    public static ImmutableList<Character> charactersOf(final String string) {
        return new StringAsImmutableList(Preconditions.checkNotNull(string));
    }
    
    public static List<Character> charactersOf(final CharSequence sequence) {
        return (List<Character>)new Lists.CharSequenceAsList((CharSequence)Preconditions.checkNotNull(sequence));
    }
    
    public static <T> List<T> reverse(final List<T> list) {
        if (list instanceof ImmutableList) {
            final List<T> result;
            final List<?> reversed = result = ((ImmutableList)list).reverse();
            return result;
        }
        if (list instanceof ReverseList) {
            return ((ReverseList)list).getForwardList();
        }
        if (list instanceof RandomAccess) {
            return new RandomAccessReverseList<T>(list);
        }
        return new ReverseList<T>(list);
    }
    
    static int hashCodeImpl(final List<?> list) {
        int hashCode = 1;
        for (final Object o : list) {
            hashCode = 31 * hashCode + ((o == null) ? 0 : o.hashCode());
            hashCode = ~(~hashCode);
        }
        return hashCode;
    }
    
    static boolean equalsImpl(final List<?> thisList, final Object other) {
        if (other == Preconditions.checkNotNull(thisList)) {
            return true;
        }
        if (!(other instanceof List)) {
            return false;
        }
        final List<?> otherList = (List<?>)other;
        final int size = thisList.size();
        if (size != otherList.size()) {
            return false;
        }
        if (thisList instanceof RandomAccess && otherList instanceof RandomAccess) {
            for (int i = 0; i < size; ++i) {
                if (!Objects.equals(thisList.get(i), otherList.get(i))) {
                    return false;
                }
            }
            return true;
        }
        return Iterators.elementsEqual(thisList.iterator(), otherList.iterator());
    }
    
    static <E> boolean addAllImpl(final List<E> list, final int index, final Iterable<? extends E> elements) {
        boolean changed = false;
        final ListIterator<E> listIterator = list.listIterator(index);
        for (final E e : elements) {
            listIterator.add(e);
            changed = true;
        }
        return changed;
    }
    
    static int indexOfImpl(final List<?> list, final Object element) {
        if (list instanceof RandomAccess) {
            return indexOfRandomAccess(list, element);
        }
        final ListIterator<?> listIterator = list.listIterator();
        while (listIterator.hasNext()) {
            if (Objects.equals(element, listIterator.next())) {
                return listIterator.previousIndex();
            }
        }
        return -1;
    }
    
    private static int indexOfRandomAccess(final List<?> list, final Object element) {
        final int size = list.size();
        if (element == null) {
            for (int i = 0; i < size; ++i) {
                if (list.get(i) == null) {
                    return i;
                }
            }
        }
        else {
            for (int i = 0; i < size; ++i) {
                if (element.equals(list.get(i))) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    static int lastIndexOfImpl(final List<?> list, final Object element) {
        if (list instanceof RandomAccess) {
            return lastIndexOfRandomAccess(list, element);
        }
        final ListIterator<?> listIterator = list.listIterator(list.size());
        while (listIterator.hasPrevious()) {
            if (Objects.equals(element, listIterator.previous())) {
                return listIterator.nextIndex();
            }
        }
        return -1;
    }
    
    private static int lastIndexOfRandomAccess(final List<?> list, final Object element) {
        if (element == null) {
            for (int i = list.size() - 1; i >= 0; --i) {
                if (list.get(i) == null) {
                    return i;
                }
            }
        }
        else {
            for (int i = list.size() - 1; i >= 0; --i) {
                if (element.equals(list.get(i))) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    static <E> ListIterator<E> listIteratorImpl(final List<E> list, final int index) {
        return new Lists.AbstractListWrapper((List)list).listIterator(index);
    }
    
    static <E> List<E> subListImpl(final List<E> list, final int fromIndex, final int toIndex) {
        List<E> wrapper;
        if (list instanceof RandomAccess) {
            wrapper = (List<E>)new Lists.Lists$1((List)list);
        }
        else {
            wrapper = (List<E>)new Lists.Lists$2((List)list);
        }
        return wrapper.subList(fromIndex, toIndex);
    }
    
    private static final class TransformingRandomAccessList<F, T> extends AbstractList<T> implements RandomAccess, Serializable
    {
        final List<F> fromList;
        final Function<? super F, ? extends T> function;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        TransformingRandomAccessList(final List<F> fromList, final Function<? super F, ? extends T> function) {
            this.fromList = Preconditions.checkNotNull(fromList);
            this.function = Preconditions.checkNotNull(function);
        }
        
        @Override
        protected void removeRange(final int fromIndex, final int toIndex) {
            this.fromList.subList(fromIndex, toIndex).clear();
        }
        
        @ParametricNullness
        @Override
        public T get(final int index) {
            return (T)this.function.apply(this.fromList.get(index));
        }
        
        @Override
        public Iterator<T> iterator() {
            return this.listIterator();
        }
        
        @Override
        public ListIterator<T> listIterator(final int index) {
            return new TransformedListIterator<F, T>(this.fromList.listIterator(index)) {
                @Override
                T transform(final F from) {
                    return (T)TransformingRandomAccessList.this.function.apply(from);
                }
            };
        }
        
        @Override
        public boolean isEmpty() {
            return this.fromList.isEmpty();
        }
        
        @Override
        public boolean removeIf(final Predicate<? super T> filter) {
            Preconditions.checkNotNull(filter);
            return this.fromList.removeIf(element -> filter.test(this.function.apply((Object)element)));
        }
        
        @ParametricNullness
        @Override
        public T remove(final int index) {
            return (T)this.function.apply(this.fromList.remove(index));
        }
        
        @Override
        public int size() {
            return this.fromList.size();
        }
    }
    
    private static class Partition<T> extends AbstractList<List<T>>
    {
        final List<T> list;
        final int size;
        
        Partition(final List<T> list, final int size) {
            this.list = list;
            this.size = size;
        }
        
        @Override
        public List<T> get(final int index) {
            Preconditions.checkElementIndex(index, this.size());
            final int start = index * this.size;
            final int end = Math.min(start + this.size, this.list.size());
            return this.list.subList(start, end);
        }
        
        @Override
        public int size() {
            return IntMath.divide(this.list.size(), this.size, RoundingMode.CEILING);
        }
        
        @Override
        public boolean isEmpty() {
            return this.list.isEmpty();
        }
    }
    
    private static final class RandomAccessPartition<T> extends Partition<T> implements RandomAccess
    {
        RandomAccessPartition(final List<T> list, final int size) {
            super(list, size);
        }
    }
    
    private static final class StringAsImmutableList extends ImmutableList<Character>
    {
        private final String string;
        
        StringAsImmutableList(final String string) {
            this.string = string;
        }
        
        @Override
        public int indexOf(final Object object) {
            return (object instanceof Character) ? this.string.indexOf((char)object) : -1;
        }
        
        @Override
        public int lastIndexOf(final Object object) {
            return (object instanceof Character) ? this.string.lastIndexOf((char)object) : -1;
        }
        
        @Override
        public ImmutableList<Character> subList(final int fromIndex, final int toIndex) {
            Preconditions.checkPositionIndexes(fromIndex, toIndex, this.size());
            return Lists.charactersOf(this.string.substring(fromIndex, toIndex));
        }
        
        @Override
        boolean isPartialView() {
            return false;
        }
        
        @Override
        public Character get(final int index) {
            Preconditions.checkElementIndex(index, this.size());
            return this.string.charAt(index);
        }
        
        @Override
        public int size() {
            return this.string.length();
        }
        
        @J2ktIncompatible
        @GwtIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
    
    private static class ReverseList<T> extends AbstractList<T>
    {
        private final List<T> forwardList;
        
        ReverseList(final List<T> forwardList) {
            this.forwardList = Preconditions.checkNotNull(forwardList);
        }
        
        List<T> getForwardList() {
            return this.forwardList;
        }
        
        private int reverseIndex(final int index) {
            final int size = this.size();
            Preconditions.checkElementIndex(index, size);
            return size - 1 - index;
        }
        
        private int reversePosition(final int index) {
            final int size = this.size();
            Preconditions.checkPositionIndex(index, size);
            return size - index;
        }
        
        @Override
        public void add(final int index, @ParametricNullness final T element) {
            this.forwardList.add(this.reversePosition(index), element);
        }
        
        @Override
        public void clear() {
            this.forwardList.clear();
        }
        
        @ParametricNullness
        @Override
        public T remove(final int index) {
            return this.forwardList.remove(this.reverseIndex(index));
        }
        
        @Override
        protected void removeRange(final int fromIndex, final int toIndex) {
            this.subList(fromIndex, toIndex).clear();
        }
        
        @ParametricNullness
        @Override
        public T set(final int index, @ParametricNullness final T element) {
            return this.forwardList.set(this.reverseIndex(index), element);
        }
        
        @ParametricNullness
        @Override
        public T get(final int index) {
            return this.forwardList.get(this.reverseIndex(index));
        }
        
        @Override
        public int size() {
            return this.forwardList.size();
        }
        
        @Override
        public List<T> subList(final int fromIndex, final int toIndex) {
            Preconditions.checkPositionIndexes(fromIndex, toIndex, this.size());
            return Lists.reverse(this.forwardList.subList(this.reversePosition(toIndex), this.reversePosition(fromIndex)));
        }
        
        @Override
        public Iterator<T> iterator() {
            return this.listIterator();
        }
        
        @Override
        public ListIterator<T> listIterator(final int index) {
            final int start = this.reversePosition(index);
            final ListIterator<T> forwardIterator = this.forwardList.listIterator(start);
            return new ListIterator<T>() {
                boolean canRemoveOrSet;
                
                @Override
                public void add(@ParametricNullness final T e) {
                    forwardIterator.add(e);
                    forwardIterator.previous();
                    this.canRemoveOrSet = false;
                }
                
                @Override
                public boolean hasNext() {
                    return forwardIterator.hasPrevious();
                }
                
                @Override
                public boolean hasPrevious() {
                    return forwardIterator.hasNext();
                }
                
                @ParametricNullness
                @Override
                public T next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    this.canRemoveOrSet = true;
                    return forwardIterator.previous();
                }
                
                @Override
                public int nextIndex() {
                    return ReverseList.this.reversePosition(forwardIterator.nextIndex());
                }
                
                @ParametricNullness
                @Override
                public T previous() {
                    if (!this.hasPrevious()) {
                        throw new NoSuchElementException();
                    }
                    this.canRemoveOrSet = true;
                    return forwardIterator.next();
                }
                
                @Override
                public int previousIndex() {
                    return this.nextIndex() - 1;
                }
                
                @Override
                public void remove() {
                    CollectPreconditions.checkRemove(this.canRemoveOrSet);
                    forwardIterator.remove();
                    this.canRemoveOrSet = false;
                }
                
                @Override
                public void set(@ParametricNullness final T e) {
                    Preconditions.checkState(this.canRemoveOrSet);
                    forwardIterator.set(e);
                }
            };
        }
    }
    
    private static final class RandomAccessReverseList<T> extends ReverseList<T> implements RandomAccess
    {
        RandomAccessReverseList(final List<T> forwardList) {
            super(forwardList);
        }
    }
}
