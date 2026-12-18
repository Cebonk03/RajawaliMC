// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.errorprone.annotations.InlineMeValidationDisabled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import com.google.common.base.Function;
import com.google.common.annotations.J2ktIncompatible;
import java.util.List;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.base.Preconditions;
import com.google.common.annotations.GwtCompatible;
import java.util.Comparator;

@GwtCompatible
public abstract class Ordering<T> implements Comparator<T>
{
    static final int LEFT_IS_GREATER = 1;
    static final int RIGHT_IS_GREATER = -1;
    
    public static <C extends Comparable> Ordering<C> natural() {
        return (Ordering<C>)NaturalOrdering.INSTANCE;
    }
    
    public static <T> Ordering<T> from(final Comparator<T> comparator) {
        return (comparator instanceof Ordering) ? ((Ordering)comparator) : new ComparatorOrdering<T>(comparator);
    }
    
    @Deprecated
    @InlineMe(replacement = "checkNotNull(ordering)", staticImports = { "com.google.common.base.Preconditions.checkNotNull" })
    public static <T> Ordering<T> from(final Ordering<T> ordering) {
        return Preconditions.checkNotNull(ordering);
    }
    
    public static <T> Ordering<T> explicit(final List<T> valuesInOrder) {
        return new ExplicitOrdering<T>(valuesInOrder);
    }
    
    public static <T> Ordering<T> explicit(final T leastValue, final T... remainingValuesInOrder) {
        return explicit((List<T>)Lists.asList(leastValue, (T[])remainingValuesInOrder));
    }
    
    public static Ordering<Object> allEqual() {
        return AllEqualOrdering.INSTANCE;
    }
    
    public static Ordering<Object> usingToString() {
        return UsingToStringOrdering.INSTANCE;
    }
    
    @J2ktIncompatible
    public static Ordering<Object> arbitrary() {
        return Ordering.ArbitraryOrderingHolder.ARBITRARY_ORDERING;
    }
    
    protected Ordering() {
    }
    
    public <S extends T> Ordering<S> reverse() {
        return new ReverseOrdering<S>(this);
    }
    
    public <S extends T> Ordering<S> nullsFirst() {
        return new NullsFirstOrdering<S>(this);
    }
    
    public <S extends T> Ordering<S> nullsLast() {
        return new NullsLastOrdering<S>(this);
    }
    
    public <F> Ordering<F> onResultOf(final Function<F, ? extends T> function) {
        return (Ordering<F>)new ByFunctionOrdering((Function<Object, ?>)function, (Ordering<Object>)this);
    }
    
     <T2 extends T> Ordering<Map.Entry<T2, ?>> onKeys() {
        return this.onResultOf((Function<Map.Entry<T2, ?>, ? extends T>)Maps.keyFunction());
    }
    
    public <U extends T> Ordering<U> compound(final Comparator<? super U> secondaryComparator) {
        return new CompoundOrdering<U>(this, Preconditions.checkNotNull(secondaryComparator));
    }
    
    public static <T> Ordering<T> compound(final Iterable<? extends Comparator<? super T>> comparators) {
        return new CompoundOrdering<T>(comparators);
    }
    
    public <S extends T> Ordering<Iterable<S>> lexicographical() {
        return (Ordering<Iterable<S>>)new LexicographicalOrdering((Comparator<? super Object>)this);
    }
    
    @Override
    public abstract int compare(@ParametricNullness final T left, @ParametricNullness final T right);
    
    @ParametricNullness
    public <E extends T> E min(final Iterator<E> iterator) {
        E minSoFar = iterator.next();
        while (iterator.hasNext()) {
            minSoFar = this.min(minSoFar, iterator.next());
        }
        return minSoFar;
    }
    
    @ParametricNullness
    public <E extends T> E min(final Iterable<E> iterable) {
        return this.min(iterable.iterator());
    }
    
    @ParametricNullness
    public <E extends T> E min(@ParametricNullness final E a, @ParametricNullness final E b) {
        return (this.compare(a, b) <= 0) ? a : b;
    }
    
    @ParametricNullness
    public <E extends T> E min(@ParametricNullness final E a, @ParametricNullness final E b, @ParametricNullness final E c, final E... rest) {
        E minSoFar = this.min(this.min(a, b), c);
        for (final E r : rest) {
            minSoFar = this.min(minSoFar, r);
        }
        return minSoFar;
    }
    
    @ParametricNullness
    public <E extends T> E max(final Iterator<E> iterator) {
        E maxSoFar = iterator.next();
        while (iterator.hasNext()) {
            maxSoFar = this.max(maxSoFar, iterator.next());
        }
        return maxSoFar;
    }
    
    @ParametricNullness
    public <E extends T> E max(final Iterable<E> iterable) {
        return this.max(iterable.iterator());
    }
    
    @ParametricNullness
    public <E extends T> E max(@ParametricNullness final E a, @ParametricNullness final E b) {
        return (this.compare(a, b) >= 0) ? a : b;
    }
    
    @ParametricNullness
    public <E extends T> E max(@ParametricNullness final E a, @ParametricNullness final E b, @ParametricNullness final E c, final E... rest) {
        E maxSoFar = this.max(this.max(a, b), c);
        for (final E r : rest) {
            maxSoFar = this.max(maxSoFar, r);
        }
        return maxSoFar;
    }
    
    public <E extends T> List<E> leastOf(final Iterable<E> iterable, final int k) {
        if (iterable instanceof Collection) {
            final Collection<E> collection = (Collection)iterable;
            if (collection.size() <= 2L * k) {
                E[] array = (E[])collection.toArray();
                Arrays.sort(array, this);
                if (array.length > k) {
                    array = Arrays.copyOf(array, k);
                }
                return Collections.unmodifiableList((List<? extends E>)Arrays.asList((T[])array));
            }
        }
        return this.leastOf(iterable.iterator(), k);
    }
    
    public <E extends T> List<E> leastOf(final Iterator<E> iterator, final int k) {
        Preconditions.checkNotNull(iterator);
        CollectPreconditions.checkNonnegative(k, "k");
        if (k == 0 || !iterator.hasNext()) {
            return Collections.emptyList();
        }
        if (k >= 1073741823) {
            final ArrayList<E> list = Lists.newArrayList((Iterator<? extends E>)iterator);
            Collections.sort(list, this);
            if (list.size() > k) {
                list.subList(k, list.size()).clear();
            }
            list.trimToSize();
            return Collections.unmodifiableList((List<? extends E>)list);
        }
        final TopKSelector<E> selector = (TopKSelector<E>)TopKSelector.least(k, (Comparator)this);
        selector.offerAll((Iterator)iterator);
        return selector.topK();
    }
    
    public <E extends T> List<E> greatestOf(final Iterable<E> iterable, final int k) {
        return (List<E>)this.reverse().leastOf((Iterable<Object>)iterable, k);
    }
    
    public <E extends T> List<E> greatestOf(final Iterator<E> iterator, final int k) {
        return (List<E>)this.reverse().leastOf((Iterator<Object>)iterator, k);
    }
    
    public <E extends T> List<E> sortedCopy(final Iterable<E> elements) {
        final E[] array = (E[])Iterables.toArray(elements);
        Arrays.sort(array, this);
        return new ArrayList<E>((Collection<? extends E>)Arrays.asList(array));
    }
    
    public <E extends T> ImmutableList<E> immutableSortedCopy(final Iterable<E> elements) {
        return ImmutableList.sortedCopyOf((Comparator<? super E>)this, (Iterable<? extends E>)elements);
    }
    
    public boolean isOrdered(final Iterable<? extends T> iterable) {
        final Iterator<? extends T> it = iterable.iterator();
        if (it.hasNext()) {
            T prev = (T)it.next();
            while (it.hasNext()) {
                final T next = (T)it.next();
                if (this.compare(prev, next) > 0) {
                    return false;
                }
                prev = next;
            }
        }
        return true;
    }
    
    public boolean isStrictlyOrdered(final Iterable<? extends T> iterable) {
        final Iterator<? extends T> it = iterable.iterator();
        if (it.hasNext()) {
            T prev = (T)it.next();
            while (it.hasNext()) {
                final T next = (T)it.next();
                if (this.compare(prev, next) >= 0) {
                    return false;
                }
                prev = next;
            }
        }
        return true;
    }
    
    @Deprecated
    @InlineMe(replacement = "Collections.binarySearch(sortedList, key, this)", imports = { "java.util.Collections" })
    @InlineMeValidationDisabled("While binarySearch() is not final, the inlining is still safe as long as any overrides follow the contract.")
    public int binarySearch(final List<? extends T> sortedList, @ParametricNullness final T key) {
        return Collections.binarySearch(sortedList, key, this);
    }
}
