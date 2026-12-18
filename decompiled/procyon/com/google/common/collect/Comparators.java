// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Optional;
import java.util.List;
import java.util.stream.Collector;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Comparators
{
    private Comparators() {
    }
    
    public static <T, S extends T> Comparator<Iterable<S>> lexicographical(final Comparator<T> comparator) {
        return (Comparator<Iterable<S>>)new LexicographicalOrdering((Comparator<? super Object>)Preconditions.checkNotNull(comparator));
    }
    
    public static <T> boolean isInOrder(final Iterable<? extends T> iterable, final Comparator<T> comparator) {
        Preconditions.checkNotNull(comparator);
        final Iterator<? extends T> it = iterable.iterator();
        if (it.hasNext()) {
            T prev = (T)it.next();
            while (it.hasNext()) {
                final T next = (T)it.next();
                if (comparator.compare(prev, next) > 0) {
                    return false;
                }
                prev = next;
            }
        }
        return true;
    }
    
    public static <T> boolean isInStrictOrder(final Iterable<? extends T> iterable, final Comparator<T> comparator) {
        Preconditions.checkNotNull(comparator);
        final Iterator<? extends T> it = iterable.iterator();
        if (it.hasNext()) {
            T prev = (T)it.next();
            while (it.hasNext()) {
                final T next = (T)it.next();
                if (comparator.compare(prev, next) >= 0) {
                    return false;
                }
                prev = next;
            }
        }
        return true;
    }
    
    public static <T> Collector<T, ?, List<T>> least(final int k, final Comparator<? super T> comparator) {
        CollectPreconditions.checkNonnegative(k, "k");
        Preconditions.checkNotNull(comparator);
        return (Collector<T, ?, List<T>>)Collector.of(() -> TopKSelector.least(k, comparator), TopKSelector::offer, TopKSelector::combine, TopKSelector::topK, Collector.Characteristics.UNORDERED);
    }
    
    public static <T> Collector<T, ?, List<T>> greatest(final int k, final Comparator<? super T> comparator) {
        return (Collector<T, ?, List<T>>)least(k, (Comparator<? super Object>)comparator.reversed());
    }
    
    public static <T> Comparator<Optional<T>> emptiesFirst(final Comparator<? super T> valueComparator) {
        Preconditions.checkNotNull(valueComparator);
        return Comparator.comparing(o -> orElseNull((Optional<Object>)o), Comparator.nullsFirst((Comparator<? super Object>)valueComparator));
    }
    
    public static <T> Comparator<Optional<T>> emptiesLast(final Comparator<? super T> valueComparator) {
        Preconditions.checkNotNull(valueComparator);
        return Comparator.comparing(o -> orElseNull((Optional<Object>)o), Comparator.nullsLast((Comparator<? super Object>)valueComparator));
    }
    
    private static <T> T orElseNull(final Optional<T> optional) {
        return optional.orElse(null);
    }
    
    public static <T extends Comparable<? super T>> T min(final T a, final T b) {
        return (a.compareTo(b) <= 0) ? a : b;
    }
    
    @ParametricNullness
    public static <T> T min(@ParametricNullness final T a, @ParametricNullness final T b, final Comparator<? super T> comparator) {
        return (comparator.compare((Object)a, (Object)b) <= 0) ? a : b;
    }
    
    public static <T extends Comparable<? super T>> T max(final T a, final T b) {
        return (a.compareTo(b) >= 0) ? a : b;
    }
    
    @ParametricNullness
    public static <T> T max(@ParametricNullness final T a, @ParametricNullness final T b, final Comparator<? super T> comparator) {
        return (comparator.compare((Object)a, (Object)b) >= 0) ? a : b;
    }
}
