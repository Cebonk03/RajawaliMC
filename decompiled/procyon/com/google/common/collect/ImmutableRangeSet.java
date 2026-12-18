// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Collections;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import com.google.common.primitives.Ints;
import java.util.Set;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.common.annotations.J2ktIncompatible;
import com.google.errorprone.annotations.DoNotCall;
import java.util.NoSuchElementException;
import java.util.Comparator;
import com.google.common.base.Function;
import java.util.List;
import java.util.Collection;
import com.google.common.base.Preconditions;
import java.util.stream.Collector;
import com.google.j2objc.annotations.RetainedWith;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtIncompatible;
import java.io.Serializable;

@GwtIncompatible
public final class ImmutableRangeSet<C extends Comparable> extends AbstractRangeSet<C> implements Serializable
{
    private static final ImmutableRangeSet<Comparable<?>> EMPTY;
    private static final ImmutableRangeSet<Comparable<?>> ALL;
    private final transient ImmutableList<Range<C>> ranges;
    private final transient ImmutableRangeSet<C> complement;
    @LazyInit
    @RetainedWith
    private transient ImmutableRangeSet<C> lazyComplement;
    
    public static <E extends Comparable<? super E>> Collector<Range<E>, ?, ImmutableRangeSet<E>> toImmutableRangeSet() {
        return CollectCollectors.toImmutableRangeSet();
    }
    
    public static <C extends Comparable> ImmutableRangeSet<C> of() {
        return (ImmutableRangeSet<C>)ImmutableRangeSet.EMPTY;
    }
    
    public static <C extends Comparable> ImmutableRangeSet<C> of(final Range<C> range) {
        Preconditions.checkNotNull(range);
        if (range.isEmpty()) {
            return of();
        }
        if (range.equals(Range.all())) {
            return all();
        }
        return new ImmutableRangeSet<C>((ImmutableList<Range<C>>)ImmutableList.of((Range<C>)range));
    }
    
    static <C extends Comparable> ImmutableRangeSet<C> all() {
        return (ImmutableRangeSet<C>)ImmutableRangeSet.ALL;
    }
    
    public static <C extends Comparable> ImmutableRangeSet<C> copyOf(final RangeSet<C> rangeSet) {
        Preconditions.checkNotNull(rangeSet);
        if (rangeSet.isEmpty()) {
            return of();
        }
        if (rangeSet.encloses(Range.all())) {
            return all();
        }
        if (rangeSet instanceof ImmutableRangeSet) {
            final ImmutableRangeSet<C> immutableRangeSet = (ImmutableRangeSet)rangeSet;
            if (!immutableRangeSet.isPartialView()) {
                return immutableRangeSet;
            }
        }
        return new ImmutableRangeSet<C>(ImmutableList.copyOf((Collection<? extends Range<C>>)rangeSet.asRanges()));
    }
    
    public static <C extends Comparable<?>> ImmutableRangeSet<C> copyOf(final Iterable<Range<C>> ranges) {
        return new Builder<C>().addAll(ranges).build();
    }
    
    public static <C extends Comparable<?>> ImmutableRangeSet<C> unionOf(final Iterable<Range<C>> ranges) {
        return copyOf((RangeSet<C>)TreeRangeSet.create((Iterable)ranges));
    }
    
    ImmutableRangeSet(final ImmutableList<Range<C>> ranges) {
        this(ranges, null);
    }
    
    private ImmutableRangeSet(final ImmutableList<Range<C>> ranges, final ImmutableRangeSet<C> complement) {
        this.ranges = ranges;
        this.complement = complement;
    }
    
    @Override
    public boolean intersects(final Range<C> otherRange) {
        final int ceilingIndex = SortedLists.binarySearch((List)this.ranges, (Function)Range::lowerBound, (Object)otherRange.lowerBound, (Comparator)Ordering.natural(), SortedLists.KeyPresentBehavior.ANY_PRESENT, SortedLists.KeyAbsentBehavior.NEXT_HIGHER);
        return (ceilingIndex < this.ranges.size() && this.ranges.get(ceilingIndex).isConnected(otherRange) && !this.ranges.get(ceilingIndex).intersection(otherRange).isEmpty()) || (ceilingIndex > 0 && this.ranges.get(ceilingIndex - 1).isConnected(otherRange) && !this.ranges.get(ceilingIndex - 1).intersection(otherRange).isEmpty());
    }
    
    @Override
    public boolean encloses(final Range<C> otherRange) {
        final int index = SortedLists.binarySearch((List)this.ranges, (Function)Range::lowerBound, (Object)otherRange.lowerBound, (Comparator)Ordering.natural(), SortedLists.KeyPresentBehavior.ANY_PRESENT, SortedLists.KeyAbsentBehavior.NEXT_LOWER);
        return index != -1 && this.ranges.get(index).encloses(otherRange);
    }
    
    @Override
    public Range<C> rangeContaining(final C value) {
        final int index = SortedLists.binarySearch((List)this.ranges, (Function)Range::lowerBound, (Object)Cut.belowValue((Comparable)value), (Comparator)Ordering.natural(), SortedLists.KeyPresentBehavior.ANY_PRESENT, SortedLists.KeyAbsentBehavior.NEXT_LOWER);
        if (index != -1) {
            final Range<C> range = this.ranges.get(index);
            return range.contains(value) ? range : null;
        }
        return null;
    }
    
    @Override
    public Range<C> span() {
        if (this.ranges.isEmpty()) {
            throw new NoSuchElementException();
        }
        return Range.create((com.google.common.collect.Cut<C>)this.ranges.get(0).lowerBound, (com.google.common.collect.Cut<C>)this.ranges.get(this.ranges.size() - 1).upperBound);
    }
    
    @Override
    public boolean isEmpty() {
        return this.ranges.isEmpty();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void add(final Range<C> range) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void addAll(final RangeSet<C> other) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void addAll(final Iterable<Range<C>> other) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void remove(final Range<C> range) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void removeAll(final RangeSet<C> other) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public void removeAll(final Iterable<Range<C>> other) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public ImmutableSet<Range<C>> asRanges() {
        if (this.ranges.isEmpty()) {
            return ImmutableSet.of();
        }
        return new RegularImmutableSortedSet<Range<C>>(this.ranges, (Comparator<? super Range<C>>)Range.rangeLexOrdering());
    }
    
    @Override
    public ImmutableSet<Range<C>> asDescendingSetOfRanges() {
        if (this.ranges.isEmpty()) {
            return ImmutableSet.of();
        }
        return new RegularImmutableSortedSet<Range<C>>(this.ranges.reverse(), Range.rangeLexOrdering().reverse());
    }
    
    @Override
    public ImmutableRangeSet<C> complement() {
        if (this.complement != null) {
            return this.complement;
        }
        if (this.ranges.isEmpty()) {
            return all();
        }
        if (this.ranges.size() == 1 && this.ranges.get(0).equals(Range.all())) {
            return of();
        }
        return this.lazyComplement();
    }
    
    private ImmutableRangeSet<C> lazyComplement() {
        final ImmutableRangeSet<C> result = this.lazyComplement;
        return (result == null) ? (this.lazyComplement = new ImmutableRangeSet<C>((ImmutableList<Range<C>>)new ComplementRanges((ImmutableList<Range<Comparable>>)this.ranges), this)) : result;
    }
    
    public ImmutableRangeSet<C> union(final RangeSet<C> other) {
        return unionOf(Iterables.concat((Iterable<? extends Range<C>>)this.asRanges(), (Iterable<? extends Range<C>>)other.asRanges()));
    }
    
    public ImmutableRangeSet<C> intersection(final RangeSet<C> other) {
        final RangeSet<C> copy = (RangeSet<C>)TreeRangeSet.create((RangeSet)this);
        copy.removeAll(other.complement());
        return copyOf(copy);
    }
    
    public ImmutableRangeSet<C> difference(final RangeSet<C> other) {
        final RangeSet<C> copy = (RangeSet<C>)TreeRangeSet.create((RangeSet)this);
        copy.removeAll(other);
        return copyOf(copy);
    }
    
    private ImmutableList<Range<C>> intersectRanges(final Range<C> range) {
        if (this.ranges.isEmpty() || range.isEmpty()) {
            return ImmutableList.of();
        }
        if (range.encloses(this.span())) {
            return this.ranges;
        }
        int fromIndex;
        if (range.hasLowerBound()) {
            fromIndex = SortedLists.binarySearch((List)this.ranges, (Function)Range::upperBound, (Comparable)range.lowerBound, SortedLists.KeyPresentBehavior.FIRST_AFTER, SortedLists.KeyAbsentBehavior.NEXT_HIGHER);
        }
        else {
            fromIndex = 0;
        }
        int toIndex;
        if (range.hasUpperBound()) {
            toIndex = SortedLists.binarySearch((List)this.ranges, (Function)Range::lowerBound, (Comparable)range.upperBound, SortedLists.KeyPresentBehavior.FIRST_PRESENT, SortedLists.KeyAbsentBehavior.NEXT_HIGHER);
        }
        else {
            toIndex = this.ranges.size();
        }
        final int length = toIndex - fromIndex;
        if (length == 0) {
            return ImmutableList.of();
        }
        return new ImmutableList<Range<C>>() {
            @Override
            public int size() {
                return length;
            }
            
            @Override
            public Range<C> get(final int index) {
                Preconditions.checkElementIndex(index, length);
                if (index == 0 || index == length - 1) {
                    return ((Range)ImmutableRangeSet.this.ranges.get(index + fromIndex)).intersection(range);
                }
                return (Range)ImmutableRangeSet.this.ranges.get(index + fromIndex);
            }
            
            @Override
            boolean isPartialView() {
                return true;
            }
            
            @J2ktIncompatible
            @GwtIncompatible
            @Override
            Object writeReplace() {
                return super.writeReplace();
            }
        };
    }
    
    @Override
    public ImmutableRangeSet<C> subRangeSet(final Range<C> range) {
        if (!this.isEmpty()) {
            final Range<C> span = this.span();
            if (range.encloses(span)) {
                return this;
            }
            if (range.isConnected(span)) {
                return new ImmutableRangeSet<C>(this.intersectRanges(range));
            }
        }
        return of();
    }
    
    public ImmutableSortedSet<C> asSet(final DiscreteDomain<C> domain) {
        Preconditions.checkNotNull(domain);
        if (this.isEmpty()) {
            return ImmutableSortedSet.of();
        }
        final Range<C> span = this.span().canonical(domain);
        if (!span.hasLowerBound()) {
            throw new IllegalArgumentException("Neither the DiscreteDomain nor this range set are bounded below");
        }
        if (!span.hasUpperBound()) {
            try {
                domain.maxValue();
            }
            catch (final NoSuchElementException e) {
                throw new IllegalArgumentException("Neither the DiscreteDomain nor this range set are bounded above");
            }
        }
        return new AsSet(domain);
    }
    
    boolean isPartialView() {
        return this.ranges.isPartialView();
    }
    
    public static <C extends Comparable<?>> Builder<C> builder() {
        return new Builder<C>();
    }
    
    @J2ktIncompatible
    Object writeReplace() {
        return new ImmutableRangeSet.SerializedForm((ImmutableList)this.ranges);
    }
    
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
    
    static {
        EMPTY = new ImmutableRangeSet<Comparable<?>>(ImmutableList.of());
        ALL = new ImmutableRangeSet<Comparable<?>>((ImmutableList<Range<Comparable<?>>>)ImmutableList.of(Range.all()));
    }
    
    private static final class ComplementRanges<C extends Comparable> extends ImmutableList<Range<C>>
    {
        private final ImmutableList<Range<C>> ranges;
        private final boolean positiveBoundedBelow;
        private final boolean positiveBoundedAbove;
        private final int size;
        
        ComplementRanges(final ImmutableList<Range<C>> ranges) {
            this.ranges = ranges;
            this.positiveBoundedBelow = ranges.get(0).hasLowerBound();
            this.positiveBoundedAbove = Iterables.getLast(ranges).hasUpperBound();
            int size = ranges.size() - 1;
            if (this.positiveBoundedBelow) {
                ++size;
            }
            if (this.positiveBoundedAbove) {
                ++size;
            }
            this.size = size;
        }
        
        @Override
        public int size() {
            return this.size;
        }
        
        @Override
        public Range<C> get(final int index) {
            Preconditions.checkElementIndex(index, this.size);
            Cut<C> lowerBound;
            if (this.positiveBoundedBelow) {
                lowerBound = (Cut<C>)((index == 0) ? Cut.belowAll() : this.ranges.get(index - 1).upperBound);
            }
            else {
                lowerBound = (Cut<C>)this.ranges.get(index).upperBound;
            }
            Cut<C> upperBound;
            if (this.positiveBoundedAbove && index == this.size - 1) {
                upperBound = (Cut<C>)Cut.aboveAll();
            }
            else {
                upperBound = (Cut<C>)this.ranges.get(index + (this.positiveBoundedBelow ? 0 : 1)).lowerBound;
            }
            return Range.create(lowerBound, upperBound);
        }
        
        @Override
        boolean isPartialView() {
            return true;
        }
        
        @J2ktIncompatible
        @Override
        Object writeReplace() {
            return super.writeReplace();
        }
    }
    
    private final class AsSet extends ImmutableSortedSet<C>
    {
        private final DiscreteDomain<C> domain;
        @LazyInit
        private transient Integer size;
        
        AsSet(final DiscreteDomain<C> domain) {
            super(Ordering.natural());
            this.domain = domain;
        }
        
        @Override
        public int size() {
            Integer result = this.size;
            if (result == null) {
                long total = 0L;
                for (final Range<C> range : ImmutableRangeSet.this.ranges) {
                    total += ContiguousSet.create((Range)range, (DiscreteDomain)this.domain).size();
                    if (total >= 2147483647L) {
                        break;
                    }
                }
                final Integer value = Ints.saturatedCast(total);
                this.size = value;
                result = value;
            }
            return result;
        }
        
        @Override
        public UnmodifiableIterator<C> iterator() {
            return (UnmodifiableIterator<C>)new AsSet.ImmutableRangeSet$AsSet$1(this);
        }
        
        @GwtIncompatible("NavigableSet")
        @Override
        public UnmodifiableIterator<C> descendingIterator() {
            return (UnmodifiableIterator<C>)new AsSet.ImmutableRangeSet$AsSet$2(this);
        }
        
        ImmutableSortedSet<C> subSet(final Range<C> range) {
            return ImmutableRangeSet.this.subRangeSet(range).asSet(this.domain);
        }
        
        @Override
        ImmutableSortedSet<C> headSetImpl(final C toElement, final boolean inclusive) {
            return this.subSet(Range.upTo(toElement, BoundType.forBoolean(inclusive)));
        }
        
        @Override
        ImmutableSortedSet<C> subSetImpl(final C fromElement, final boolean fromInclusive, final C toElement, final boolean toInclusive) {
            if (!fromInclusive && !toInclusive && Range.compareOrThrow(fromElement, toElement) == 0) {
                return ImmutableSortedSet.of();
            }
            return this.subSet(Range.range(fromElement, BoundType.forBoolean(fromInclusive), toElement, BoundType.forBoolean(toInclusive)));
        }
        
        @Override
        ImmutableSortedSet<C> tailSetImpl(final C fromElement, final boolean inclusive) {
            return this.subSet(Range.downTo(fromElement, BoundType.forBoolean(inclusive)));
        }
        
        @Override
        public boolean contains(final Object o) {
            if (o == null) {
                return false;
            }
            try {
                final C c = (C)o;
                return ImmutableRangeSet.this.contains();
            }
            catch (final ClassCastException e) {
                return false;
            }
        }
        
        @Override
        int indexOf(final Object target) {
            if (this.contains(target)) {
                final C c = Objects.requireNonNull(target);
                long total = 0L;
                for (final Range<C> range : ImmutableRangeSet.this.ranges) {
                    if (range.contains(c)) {
                        return Ints.saturatedCast(total + ContiguousSet.create((Range)range, (DiscreteDomain)this.domain).indexOf((Object)c));
                    }
                    total += ContiguousSet.create((Range)range, (DiscreteDomain)this.domain).size();
                }
                throw new AssertionError((Object)"impossible");
            }
            return -1;
        }
        
        @Override
        ImmutableSortedSet<C> createDescendingSet() {
            return (ImmutableSortedSet<C>)new DescendingImmutableSortedSet((ImmutableSortedSet)this);
        }
        
        @Override
        boolean isPartialView() {
            return ImmutableRangeSet.this.ranges.isPartialView();
        }
        
        @Override
        public String toString() {
            return ImmutableRangeSet.this.ranges.toString();
        }
        
        @J2ktIncompatible
        @Override
        Object writeReplace() {
            return new ImmutableRangeSet.AsSetSerializedForm(ImmutableRangeSet.this.ranges, (DiscreteDomain)this.domain);
        }
        
        @J2ktIncompatible
        private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
            throw new InvalidObjectException("Use SerializedForm");
        }
    }
    
    public static class Builder<C extends Comparable<?>>
    {
        private final List<Range<C>> ranges;
        
        public Builder() {
            this.ranges = new ArrayList<Range<C>>();
        }
        
        @CanIgnoreReturnValue
        public Builder<C> add(final Range<C> range) {
            Preconditions.checkArgument(!range.isEmpty(), "range must not be empty, but was %s", range);
            this.ranges.add(range);
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder<C> addAll(final RangeSet<C> ranges) {
            return this.addAll(ranges.asRanges());
        }
        
        @CanIgnoreReturnValue
        public Builder<C> addAll(final Iterable<Range<C>> ranges) {
            for (final Range<C> range : ranges) {
                this.add(range);
            }
            return this;
        }
        
        @CanIgnoreReturnValue
        Builder<C> combine(final Builder<C> builder) {
            this.addAll(builder.ranges);
            return this;
        }
        
        public ImmutableRangeSet<C> build() {
            final ImmutableList.Builder<Range<C>> mergedRangesBuilder = new ImmutableList.Builder<Range<C>>(this.ranges.size());
            Collections.sort(this.ranges, (Comparator<? super Range<C>>)Range.rangeLexOrdering());
            final PeekingIterator<Range<C>> peekingItr = Iterators.peekingIterator((Iterator<? extends Range<C>>)this.ranges.iterator());
            while (peekingItr.hasNext()) {
                Range<C> range = peekingItr.next();
                while (peekingItr.hasNext()) {
                    final Range<C> nextRange = peekingItr.peek();
                    if (!range.isConnected(nextRange)) {
                        break;
                    }
                    Preconditions.checkArgument(range.intersection(nextRange).isEmpty(), "Overlapping ranges not permitted but found %s overlapping %s", range, nextRange);
                    range = range.span(peekingItr.next());
                }
                mergedRangesBuilder.add(range);
            }
            final ImmutableList<Range<C>> mergedRanges = mergedRangesBuilder.build();
            if (mergedRanges.isEmpty()) {
                return ImmutableRangeSet.of();
            }
            if (mergedRanges.size() == 1 && Iterables.getOnlyElement(mergedRanges).equals(Range.all())) {
                return ImmutableRangeSet.all();
            }
            return new ImmutableRangeSet<C>(mergedRanges);
        }
    }
}
