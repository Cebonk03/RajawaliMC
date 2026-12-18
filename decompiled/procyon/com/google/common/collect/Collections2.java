// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.Spliterator;
import com.google.common.base.Predicates;
import java.util.AbstractCollection;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;
import com.google.common.base.Function;
import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;
import java.util.Collection;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Collections2
{
    private Collections2() {
    }
    
    public static <E> Collection<E> filter(final Collection<E> unfiltered, final Predicate<? super E> predicate) {
        if (unfiltered instanceof FilteredCollection) {
            return ((FilteredCollection)unfiltered).createCombined(predicate);
        }
        return new FilteredCollection<E>(Preconditions.checkNotNull(unfiltered), Preconditions.checkNotNull(predicate));
    }
    
    static boolean safeContains(final Collection<?> collection, final Object object) {
        Preconditions.checkNotNull(collection);
        try {
            return collection.contains(object);
        }
        catch (final ClassCastException | NullPointerException e) {
            return false;
        }
    }
    
    static boolean safeRemove(final Collection<?> collection, final Object object) {
        Preconditions.checkNotNull(collection);
        try {
            return collection.remove(object);
        }
        catch (final ClassCastException | NullPointerException e) {
            return false;
        }
    }
    
    public static <F, T> Collection<T> transform(final Collection<F> fromCollection, final Function<? super F, T> function) {
        return (Collection<T>)new TransformedCollection((Collection<Object>)fromCollection, (Function<? super Object, ?>)function);
    }
    
    static boolean containsAllImpl(final Collection<?> self, final Collection<?> c) {
        for (final Object o : c) {
            if (!self.contains(o)) {
                return false;
            }
        }
        return true;
    }
    
    static String toStringImpl(final Collection<?> collection) {
        final StringBuilder sb = newStringBuilderForCollection(collection.size()).append('[');
        boolean first = true;
        for (final Object o : collection) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            if (o == collection) {
                sb.append("(this Collection)");
            }
            else {
                sb.append(o);
            }
        }
        return sb.append(']').toString();
    }
    
    static StringBuilder newStringBuilderForCollection(final int size) {
        CollectPreconditions.checkNonnegative(size, "size");
        return new StringBuilder((int)Math.min(size * 8L, 1073741824L));
    }
    
    public static <E extends Comparable<? super E>> Collection<List<E>> orderedPermutations(final Iterable<E> elements) {
        return orderedPermutations(elements, Ordering.natural());
    }
    
    public static <E> Collection<List<E>> orderedPermutations(final Iterable<E> elements, final Comparator<? super E> comparator) {
        return (Collection<List<E>>)new Collections2.OrderedPermutationCollection((Iterable)elements, (Comparator)comparator);
    }
    
    public static <E> Collection<List<E>> permutations(final Collection<E> elements) {
        return (Collection<List<E>>)new Collections2.PermutationCollection((ImmutableList)ImmutableList.copyOf((Collection<?>)elements));
    }
    
    private static boolean isPermutation(final List<?> first, final List<?> second) {
        if (first.size() != second.size()) {
            return false;
        }
        final Multiset<?> firstMultiset = (Multiset<?>)HashMultiset.create((Iterable)first);
        final Multiset<?> secondMultiset = (Multiset<?>)HashMultiset.create((Iterable)second);
        return firstMultiset.equals(secondMultiset);
    }
    
    static class FilteredCollection<E> extends AbstractCollection<E>
    {
        final Collection<E> unfiltered;
        final Predicate<? super E> predicate;
        
        FilteredCollection(final Collection<E> unfiltered, final Predicate<? super E> predicate) {
            this.unfiltered = unfiltered;
            this.predicate = predicate;
        }
        
        FilteredCollection<E> createCombined(final Predicate<? super E> newPredicate) {
            return new FilteredCollection<E>(this.unfiltered, Predicates.and(this.predicate, newPredicate));
        }
        
        @Override
        public boolean add(@ParametricNullness final E element) {
            Preconditions.checkArgument(this.predicate.apply(element));
            return this.unfiltered.add(element);
        }
        
        @Override
        public boolean addAll(final Collection<? extends E> collection) {
            for (final E element : collection) {
                Preconditions.checkArgument(this.predicate.apply(element));
            }
            return this.unfiltered.addAll(collection);
        }
        
        @Override
        public void clear() {
            Iterables.removeIf(this.unfiltered, this.predicate);
        }
        
        @Override
        public boolean contains(final Object element) {
            if (Collections2.safeContains(this.unfiltered, element)) {
                final E e = (E)element;
                return this.predicate.apply(e);
            }
            return false;
        }
        
        @Override
        public boolean containsAll(final Collection<?> collection) {
            return Collections2.containsAllImpl(this, collection);
        }
        
        @Override
        public boolean isEmpty() {
            return !Iterables.any(this.unfiltered, this.predicate);
        }
        
        @Override
        public Iterator<E> iterator() {
            return Iterators.filter(this.unfiltered.iterator(), this.predicate);
        }
        
        @Override
        public Spliterator<E> spliterator() {
            return CollectSpliterators.filter(this.unfiltered.spliterator(), this.predicate);
        }
        
        @Override
        public void forEach(final Consumer<? super E> action) {
            Preconditions.checkNotNull(action);
            this.unfiltered.forEach(e -> {
                if (this.predicate.test((Object)e)) {
                    action.accept(e);
                }
            });
        }
        
        @Override
        public boolean remove(final Object element) {
            return this.contains(element) && this.unfiltered.remove(element);
        }
        
        @Override
        public boolean removeAll(final Collection<?> collection) {
            Objects.requireNonNull(collection);
            return this.removeIf(collection::contains);
        }
        
        @Override
        public boolean retainAll(final Collection<?> collection) {
            return this.removeIf(element -> !collection.contains(element));
        }
        
        @Override
        public boolean removeIf(final java.util.function.Predicate<? super E> filter) {
            Preconditions.checkNotNull(filter);
            return this.unfiltered.removeIf(element -> this.predicate.apply((Object)element) && filter.test(element));
        }
        
        @Override
        public int size() {
            int size = 0;
            for (final E e : this.unfiltered) {
                if (this.predicate.apply(e)) {
                    ++size;
                }
            }
            return size;
        }
        
        @Override
        public Object[] toArray() {
            return Lists.newArrayList(this.iterator()).toArray();
        }
        
        @Override
        public <T> T[] toArray(final T[] array) {
            return Lists.newArrayList(this.iterator()).toArray(array);
        }
    }
    
    private static final class TransformedCollection<F, T> extends AbstractCollection<T>
    {
        final Collection<F> fromCollection;
        final Function<? super F, ? extends T> function;
        
        TransformedCollection(final Collection<F> fromCollection, final Function<? super F, ? extends T> function) {
            this.fromCollection = Preconditions.checkNotNull(fromCollection);
            this.function = Preconditions.checkNotNull(function);
        }
        
        @Override
        public void clear() {
            this.fromCollection.clear();
        }
        
        @Override
        public boolean isEmpty() {
            return this.fromCollection.isEmpty();
        }
        
        @Override
        public Iterator<T> iterator() {
            return Iterators.transform(this.fromCollection.iterator(), this.function);
        }
        
        @Override
        public Spliterator<T> spliterator() {
            return CollectSpliterators.map(this.fromCollection.spliterator(), (java.util.function.Function<? super F, ? extends T>)this.function);
        }
        
        @Override
        public void forEach(final Consumer<? super T> action) {
            Preconditions.checkNotNull(action);
            this.fromCollection.forEach(f -> action.accept(this.function.apply((Object)f)));
        }
        
        @Override
        public boolean removeIf(final java.util.function.Predicate<? super T> filter) {
            Preconditions.checkNotNull(filter);
            return this.fromCollection.removeIf(element -> filter.test(this.function.apply((Object)element)));
        }
        
        @Override
        public int size() {
            return this.fromCollection.size();
        }
    }
}
