// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.List;
import java.util.NavigableSet;
import com.google.common.base.Predicates;
import java.util.SortedSet;
import java.util.function.Predicate;
import java.util.Objects;
import com.google.common.math.IntMath;
import java.util.stream.Stream;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Map;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Collections;
import java.util.HashSet;
import java.util.stream.Collector;
import java.util.Iterator;
import java.util.Collection;
import java.util.EnumSet;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Sets
{
    private Sets() {
    }
    
    public static <E extends Enum<E>> ImmutableSet<E> immutableEnumSet(final E anElement, final E... otherElements) {
        return ImmutableEnumSet.asImmutable((EnumSet<E>)EnumSet.of(anElement, (E[])otherElements));
    }
    
    public static <E extends Enum<E>> ImmutableSet<E> immutableEnumSet(final Iterable<E> elements) {
        if (elements instanceof ImmutableEnumSet) {
            return (ImmutableEnumSet)elements;
        }
        if (elements instanceof Collection) {
            final Collection<E> collection = (Collection)elements;
            if (collection.isEmpty()) {
                return ImmutableSet.of();
            }
            return ImmutableEnumSet.asImmutable((EnumSet<E>)EnumSet.copyOf((Collection<E>)collection));
        }
        else {
            final Iterator<E> itr = elements.iterator();
            if (itr.hasNext()) {
                final EnumSet<E> enumSet = EnumSet.of(itr.next());
                Iterators.addAll(enumSet, (Iterator<? extends E>)itr);
                return ImmutableEnumSet.asImmutable(enumSet);
            }
            return ImmutableSet.of();
        }
    }
    
    public static <E extends Enum<E>> Collector<E, ?, ImmutableSet<E>> toImmutableEnumSet() {
        return CollectCollectors.toImmutableEnumSet();
    }
    
    public static <E extends Enum<E>> EnumSet<E> newEnumSet(final Iterable<E> iterable, final Class<E> elementType) {
        final EnumSet<E> set = EnumSet.noneOf(elementType);
        Iterables.addAll(set, (Iterable<? extends E>)iterable);
        return set;
    }
    
    public static <E> HashSet<E> newHashSet() {
        return new HashSet<E>();
    }
    
    public static <E> HashSet<E> newHashSet(final E... elements) {
        final HashSet<E> set = newHashSetWithExpectedSize(elements.length);
        Collections.addAll(set, elements);
        return set;
    }
    
    public static <E> HashSet<E> newHashSet(final Iterable<? extends E> elements) {
        return (elements instanceof Collection) ? new HashSet<E>((Collection)elements) : newHashSet(elements.iterator());
    }
    
    public static <E> HashSet<E> newHashSet(final Iterator<? extends E> elements) {
        final HashSet<E> set = new HashSet<E>();
        Iterators.addAll(set, elements);
        return set;
    }
    
    public static <E> HashSet<E> newHashSetWithExpectedSize(final int expectedSize) {
        return new HashSet<E>(Maps.capacity(expectedSize));
    }
    
    public static <E> Set<E> newConcurrentHashSet() {
        return Platform.newConcurrentHashSet();
    }
    
    public static <E> Set<E> newConcurrentHashSet(final Iterable<? extends E> elements) {
        final Set<E> set = newConcurrentHashSet();
        Iterables.addAll(set, elements);
        return set;
    }
    
    public static <E> LinkedHashSet<E> newLinkedHashSet() {
        return new LinkedHashSet<E>();
    }
    
    public static <E> LinkedHashSet<E> newLinkedHashSet(final Iterable<? extends E> elements) {
        if (elements instanceof Collection) {
            return new LinkedHashSet<E>((Collection)elements);
        }
        final LinkedHashSet<E> set = new LinkedHashSet<E>();
        Iterables.addAll(set, elements);
        return set;
    }
    
    public static <E> LinkedHashSet<E> newLinkedHashSetWithExpectedSize(final int expectedSize) {
        return new LinkedHashSet<E>(Maps.capacity(expectedSize));
    }
    
    public static <E extends Comparable> TreeSet<E> newTreeSet() {
        return new TreeSet<E>();
    }
    
    public static <E extends Comparable> TreeSet<E> newTreeSet(final Iterable<? extends E> elements) {
        final TreeSet<E> set = newTreeSet();
        Iterables.addAll(set, elements);
        return set;
    }
    
    public static <E> TreeSet<E> newTreeSet(final Comparator<? super E> comparator) {
        return new TreeSet<E>(Preconditions.checkNotNull(comparator));
    }
    
    public static <E> Set<E> newIdentityHashSet() {
        return Collections.newSetFromMap((Map<E, Boolean>)Maps.newIdentityHashMap());
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static <E> CopyOnWriteArraySet<E> newCopyOnWriteArraySet() {
        return new CopyOnWriteArraySet<E>();
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static <E> CopyOnWriteArraySet<E> newCopyOnWriteArraySet(final Iterable<? extends E> elements) {
        final Collection<? extends E> elementsCollection = (Collection<? extends E>)((elements instanceof Collection) ? ((Iterable<? extends E>)elements) : Lists.newArrayList((Iterable<?>)elements));
        return new CopyOnWriteArraySet<E>(elementsCollection);
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static <E extends Enum<E>> EnumSet<E> complementOf(final Collection<E> collection) {
        if (collection instanceof EnumSet) {
            return EnumSet.complementOf((EnumSet<E>)(EnumSet)collection);
        }
        Preconditions.checkArgument(!collection.isEmpty(), (Object)"collection is empty; use the other version of this method");
        final Class<E> type = collection.iterator().next().getDeclaringClass();
        return makeComplementByHand(collection, type);
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static <E extends Enum<E>> EnumSet<E> complementOf(final Collection<E> collection, final Class<E> type) {
        Preconditions.checkNotNull(collection);
        return (collection instanceof EnumSet) ? EnumSet.complementOf((EnumSet<E>)(EnumSet)collection) : makeComplementByHand((Collection<Enum>)collection, (Class<Enum>)type);
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    private static <E extends Enum<E>> EnumSet<E> makeComplementByHand(final Collection<E> collection, final Class<E> type) {
        final EnumSet<E> result = EnumSet.allOf(type);
        result.removeAll(collection);
        return result;
    }
    
    @Deprecated
    @InlineMe(replacement = "Collections.newSetFromMap(map)", imports = { "java.util.Collections" })
    public static <E> Set<E> newSetFromMap(final Map<E, Boolean> map) {
        return Collections.newSetFromMap(map);
    }
    
    public static <E> SetView<E> union(final Set<? extends E> set1, final Set<? extends E> set2) {
        Preconditions.checkNotNull(set1, (Object)"set1");
        Preconditions.checkNotNull(set2, (Object)"set2");
        return new SetView<E>() {
            @Override
            public int size() {
                int size = set1.size();
                for (final E e : set2) {
                    if (!set1.contains(e)) {
                        ++size;
                    }
                }
                return size;
            }
            
            @Override
            public boolean isEmpty() {
                return set1.isEmpty() && set2.isEmpty();
            }
            
            @Override
            public UnmodifiableIterator<E> iterator() {
                return new AbstractIterator<E>() {
                    final Iterator<? extends E> itr1 = set1.iterator();
                    final Iterator<? extends E> itr2 = set2.iterator();
                    
                    @Override
                    protected E computeNext() {
                        if (this.itr1.hasNext()) {
                            return (E)this.itr1.next();
                        }
                        while (this.itr2.hasNext()) {
                            final E e = (E)this.itr2.next();
                            if (!set1.contains(e)) {
                                return e;
                            }
                        }
                        return this.endOfData();
                    }
                };
            }
            
            @Override
            public Stream<E> stream() {
                return Stream.concat((Stream<? extends E>)set1.stream(), (Stream<? extends E>)set2.stream().filter(e -> {
                    final Object val$set1 = set1;
                    return !set1.contains(e);
                }));
            }
            
            @Override
            public Stream<E> parallelStream() {
                return this.stream().parallel();
            }
            
            @Override
            public boolean contains(final Object object) {
                return set1.contains(object) || set2.contains(object);
            }
            
            @Override
            public <S extends Set<E>> S copyInto(final S set) {
                set.addAll(set1);
                set.addAll(set2);
                return set;
            }
            
            @Override
            int minSize() {
                return Math.max(SetView.minSize(set1), SetView.minSize(set2));
            }
            
            @Override
            int maxSize() {
                return IntMath.saturatedAdd(SetView.maxSize(set1), SetView.maxSize(set2));
            }
        };
    }
    
    public static <E> SetView<E> intersection(final Set<E> set1, final Set<?> set2) {
        Preconditions.checkNotNull(set1, (Object)"set1");
        Preconditions.checkNotNull(set2, (Object)"set2");
        return new SetView<E>() {
            @Override
            public UnmodifiableIterator<E> iterator() {
                return (UnmodifiableIterator<E>)new Sets$2.Sets$2$1(this, set1, set2);
            }
            
            @Override
            public Stream<E> stream() {
                final Stream stream = set1.stream();
                final Set val$set2 = set2;
                Objects.requireNonNull(val$set2);
                return stream.filter(val$set2::contains);
            }
            
            @Override
            public Stream<E> parallelStream() {
                final Stream parallelStream = set1.parallelStream();
                final Set val$set2 = set2;
                Objects.requireNonNull(val$set2);
                return parallelStream.filter(val$set2::contains);
            }
            
            @Override
            public int size() {
                int size = 0;
                for (final E e : set1) {
                    if (set2.contains(e)) {
                        ++size;
                    }
                }
                return size;
            }
            
            @Override
            public boolean isEmpty() {
                return Collections.disjoint(set2, set1);
            }
            
            @Override
            public boolean contains(final Object object) {
                return set1.contains(object) && set2.contains(object);
            }
            
            @Override
            public boolean containsAll(final Collection<?> collection) {
                return set1.containsAll(collection) && set2.containsAll(collection);
            }
            
            @Override
            int minSize() {
                return 0;
            }
            
            @Override
            int maxSize() {
                return Math.min(SetView.maxSize(set1), SetView.maxSize(set2));
            }
        };
    }
    
    public static <E> SetView<E> difference(final Set<E> set1, final Set<?> set2) {
        Preconditions.checkNotNull(set1, (Object)"set1");
        Preconditions.checkNotNull(set2, (Object)"set2");
        return new SetView<E>() {
            @Override
            public UnmodifiableIterator<E> iterator() {
                return new AbstractIterator<E>() {
                    final Iterator<E> itr = set1.iterator();
                    
                    @Override
                    protected E computeNext() {
                        while (this.itr.hasNext()) {
                            final E e = this.itr.next();
                            if (!set2.contains(e)) {
                                return e;
                            }
                        }
                        return this.endOfData();
                    }
                };
            }
            
            @Override
            public Stream<E> stream() {
                return set1.stream().filter(e -> {
                    final Object val$set2 = set2;
                    return !set2.contains(e);
                });
            }
            
            @Override
            public Stream<E> parallelStream() {
                return set1.parallelStream().filter(e -> {
                    final Object val$set2 = set2;
                    return !set2.contains(e);
                });
            }
            
            @Override
            public int size() {
                int size = 0;
                for (final E e : set1) {
                    if (!set2.contains(e)) {
                        ++size;
                    }
                }
                return size;
            }
            
            @Override
            public boolean isEmpty() {
                return set2.containsAll(set1);
            }
            
            @Override
            public boolean contains(final Object element) {
                return set1.contains(element) && !set2.contains(element);
            }
            
            @Override
            int minSize() {
                return Math.max(SetView.minSize(set1) - SetView.maxSize(set2), 0);
            }
            
            @Override
            int maxSize() {
                return SetView.maxSize(set1);
            }
        };
    }
    
    public static <E> SetView<E> symmetricDifference(final Set<? extends E> set1, final Set<? extends E> set2) {
        Preconditions.checkNotNull(set1, (Object)"set1");
        Preconditions.checkNotNull(set2, (Object)"set2");
        return new SetView<E>() {
            @Override
            public UnmodifiableIterator<E> iterator() {
                final Iterator<? extends E> itr1 = set1.iterator();
                final Iterator<? extends E> itr2 = set2.iterator();
                return (UnmodifiableIterator<E>)new Sets$4.Sets$4$1(this, (Iterator)itr1, set2, (Iterator)itr2, set1);
            }
            
            @Override
            public int size() {
                int size = 0;
                for (final E e : set1) {
                    if (!set2.contains(e)) {
                        ++size;
                    }
                }
                for (final E e : set2) {
                    if (!set1.contains(e)) {
                        ++size;
                    }
                }
                return size;
            }
            
            @Override
            public boolean isEmpty() {
                return set1.equals(set2);
            }
            
            @Override
            public boolean contains(final Object element) {
                return set1.contains(element) ^ set2.contains(element);
            }
            
            @Override
            int minSize() {
                final int difference = SetView.minSize(set1) - SetView.maxSize(set2);
                return (difference >= 0) ? difference : Math.max(SetView.minSize(set2) - SetView.maxSize(set1), 0);
            }
            
            @Override
            int maxSize() {
                return IntMath.saturatedAdd(SetView.maxSize(set1), SetView.maxSize(set2));
            }
        };
    }
    
    public static <E> Set<E> filter(final Set<E> unfiltered, final com.google.common.base.Predicate<? super E> predicate) {
        if (unfiltered instanceof SortedSet) {
            return (Set<E>)filter((SortedSet<Object>)(SortedSet)unfiltered, (com.google.common.base.Predicate<? super Object>)predicate);
        }
        if (unfiltered instanceof Sets.FilteredSet) {
            final Sets.FilteredSet<E> filtered = (Sets.FilteredSet<E>)unfiltered;
            final com.google.common.base.Predicate<E> combinedPredicate = Predicates.and((com.google.common.base.Predicate<? super E>)filtered.predicate, predicate);
            return (Set<E>)new Sets.FilteredSet((Set)filtered.unfiltered, (com.google.common.base.Predicate)combinedPredicate);
        }
        return (Set<E>)new Sets.FilteredSet((Set)Preconditions.checkNotNull(unfiltered), (com.google.common.base.Predicate)Preconditions.checkNotNull(predicate));
    }
    
    public static <E> SortedSet<E> filter(final SortedSet<E> unfiltered, final com.google.common.base.Predicate<? super E> predicate) {
        if (unfiltered instanceof Sets.FilteredSet) {
            final Sets.FilteredSet<E> filtered = (Sets.FilteredSet<E>)unfiltered;
            final com.google.common.base.Predicate<E> combinedPredicate = Predicates.and((com.google.common.base.Predicate<? super E>)filtered.predicate, predicate);
            return (SortedSet<E>)new Sets.FilteredSortedSet((SortedSet)filtered.unfiltered, (com.google.common.base.Predicate)combinedPredicate);
        }
        return (SortedSet<E>)new Sets.FilteredSortedSet((SortedSet)Preconditions.checkNotNull(unfiltered), (com.google.common.base.Predicate)Preconditions.checkNotNull(predicate));
    }
    
    @GwtIncompatible
    public static <E> NavigableSet<E> filter(final NavigableSet<E> unfiltered, final com.google.common.base.Predicate<? super E> predicate) {
        if (unfiltered instanceof Sets.FilteredSet) {
            final Sets.FilteredSet<E> filtered = (Sets.FilteredSet<E>)unfiltered;
            final com.google.common.base.Predicate<E> combinedPredicate = Predicates.and((com.google.common.base.Predicate<? super E>)filtered.predicate, predicate);
            return (NavigableSet<E>)new Sets.FilteredNavigableSet((NavigableSet)filtered.unfiltered, (com.google.common.base.Predicate)combinedPredicate);
        }
        return (NavigableSet<E>)new Sets.FilteredNavigableSet((NavigableSet)Preconditions.checkNotNull(unfiltered), (com.google.common.base.Predicate)Preconditions.checkNotNull(predicate));
    }
    
    public static <B> Set<List<B>> cartesianProduct(final List<? extends Set<? extends B>> sets) {
        return Sets.CartesianSet.create((List)sets);
    }
    
    @SafeVarargs
    public static <B> Set<List<B>> cartesianProduct(final Set<? extends B>... sets) {
        return cartesianProduct((List<? extends Set<? extends B>>)Arrays.asList((Set<? extends B>[])sets));
    }
    
    public static <E> Set<Set<E>> powerSet(final Set<E> set) {
        return (Set<Set<E>>)new Sets.PowerSet((Set)set);
    }
    
    public static <E> Set<Set<E>> combinations(final Set<E> set, final int size) {
        final ImmutableMap<E, Integer> index = Maps.indexMap(set);
        CollectPreconditions.checkNonnegative(size, "size");
        Preconditions.checkArgument(size <= index.size(), "size (%s) must be <= set.size() (%s)", size, index.size());
        if (size == 0) {
            return (Set<Set<E>>)ImmutableSet.of(ImmutableSet.of());
        }
        if (size == index.size()) {
            return (Set<Set<E>>)ImmutableSet.of(index.keySet());
        }
        return (Set<Set<E>>)new Sets.Sets$5(size, (ImmutableMap)index);
    }
    
    static int hashCodeImpl(final Set<?> s) {
        int hashCode = 0;
        for (final Object o : s) {
            hashCode += ((o != null) ? o.hashCode() : 0);
            hashCode = ~(~hashCode);
        }
        return hashCode;
    }
    
    static boolean equalsImpl(final Set<?> s, final Object object) {
        if (s == object) {
            return true;
        }
        if (object instanceof Set) {
            final Set<?> o = (Set<?>)object;
            try {
                return s.size() == o.size() && s.containsAll(o);
            }
            catch (final NullPointerException | ClassCastException ignored) {
                return false;
            }
        }
        return false;
    }
    
    public static <E> NavigableSet<E> unmodifiableNavigableSet(final NavigableSet<E> set) {
        if (set instanceof ImmutableCollection || set instanceof Sets.UnmodifiableNavigableSet) {
            return set;
        }
        return (NavigableSet<E>)new Sets.UnmodifiableNavigableSet((NavigableSet)set);
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    public static <E> NavigableSet<E> synchronizedNavigableSet(final NavigableSet<E> navigableSet) {
        return Synchronized.navigableSet((NavigableSet)navigableSet);
    }
    
    static boolean removeAllImpl(final Set<?> set, final Iterator<?> iterator) {
        boolean changed = false;
        while (iterator.hasNext()) {
            changed |= set.remove(iterator.next());
        }
        return changed;
    }
    
    static boolean removeAllImpl(final Set<?> set, Collection<?> collection) {
        Preconditions.checkNotNull(collection);
        if (collection instanceof Multiset) {
            collection = ((Multiset)collection).elementSet();
        }
        if (collection instanceof Set && collection.size() > set.size()) {
            return Iterators.removeAll(set.iterator(), collection);
        }
        return removeAllImpl(set, collection.iterator());
    }
    
    @GwtIncompatible
    public static <K extends Comparable<? super K>> NavigableSet<K> subSet(final NavigableSet<K> set, final Range<K> range) {
        if (set.comparator() != null && set.comparator() != Ordering.natural() && range.hasLowerBound() && range.hasUpperBound()) {
            Preconditions.checkArgument(set.comparator().compare(range.lowerEndpoint(), range.upperEndpoint()) <= 0, (Object)"set is using a custom comparator which is inconsistent with the natural ordering.");
        }
        if (range.hasLowerBound() && range.hasUpperBound()) {
            return set.subSet(range.lowerEndpoint(), range.lowerBoundType() == BoundType.CLOSED, range.upperEndpoint(), range.upperBoundType() == BoundType.CLOSED);
        }
        if (range.hasLowerBound()) {
            return set.tailSet(range.lowerEndpoint(), range.lowerBoundType() == BoundType.CLOSED);
        }
        if (range.hasUpperBound()) {
            return set.headSet(range.upperEndpoint(), range.upperBoundType() == BoundType.CLOSED);
        }
        return Preconditions.checkNotNull(set);
    }
    
    abstract static class ImprovedAbstractSet<E> extends AbstractSet<E>
    {
        @Override
        public boolean removeAll(final Collection<?> c) {
            return Sets.removeAllImpl(this, c);
        }
        
        @Override
        public boolean retainAll(final Collection<?> c) {
            return super.retainAll(Preconditions.checkNotNull(c));
        }
    }
    
    public abstract static class SetView<E> extends AbstractSet<E>
    {
        private SetView() {
        }
        
        public ImmutableSet<E> immutableCopy() {
            final int maxSize = this.maxSize();
            if (maxSize == 0) {
                return ImmutableSet.of();
            }
            final ImmutableSet.Builder<E> builder = ImmutableSet.builderWithExpectedSize(maxSize);
            for (final E element : this) {
                builder.add(Preconditions.checkNotNull(element));
            }
            return builder.build();
        }
        
        @CanIgnoreReturnValue
        public <S extends Set<E>> S copyInto(final S set) {
            set.addAll((Collection<? extends E>)this);
            return set;
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean add(@ParametricNullness final E e) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean remove(final Object object) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean addAll(final Collection<? extends E> newElements) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean removeAll(final Collection<?> oldElements) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean removeIf(final Predicate<? super E> filter) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @CanIgnoreReturnValue
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final boolean retainAll(final Collection<?> elementsToKeep) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @DoNotCall("Always throws UnsupportedOperationException")
        @Override
        public final void clear() {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public abstract UnmodifiableIterator<E> iterator();
        
        @Override
        public boolean equals(final Object object) {
            if (object == this) {
                return true;
            }
            if (!(object instanceof Set)) {
                return false;
            }
            final Set<?> that = (Set<?>)object;
            final int thatMaxSize = maxSize(that);
            if (this.minSize() > thatMaxSize) {
                return false;
            }
            final int thatMinSize = minSize(that);
            if (this.maxSize() < thatMinSize) {
                return false;
            }
            int thisSize = 0;
            for (final E e : this) {
                try {
                    if (!that.contains(e)) {
                        return false;
                    }
                }
                catch (final NullPointerException | ClassCastException ignored) {
                    return false;
                }
                ++thisSize;
            }
            if (thisSize == thatMaxSize) {
                return true;
            }
            if (thisSize < thatMinSize) {
                return false;
            }
            int thatSize = 0;
            for (final Object unused : that) {
                if (++thatSize > thisSize) {
                    return false;
                }
            }
            return true;
        }
        
        abstract int minSize();
        
        static int minSize(final Set<?> set) {
            return (set instanceof SetView) ? ((SetView)set).minSize() : set.size();
        }
        
        abstract int maxSize();
        
        static int maxSize(final Set<?> set) {
            return (set instanceof SetView) ? ((SetView)set).maxSize() : set.size();
        }
    }
}
