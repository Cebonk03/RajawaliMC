// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.errorprone.annotations.InlineMe;
import java.util.Iterator;
import java.util.Comparator;
import java.util.SortedSet;
import com.google.common.base.Preconditions;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import com.google.errorprone.annotations.Immutable;
import java.io.Serializable;
import com.google.common.base.Predicate;

@Immutable(containerOf = { "C" })
@GwtCompatible
public final class Range<C extends Comparable> implements Predicate<C>, Serializable
{
    private static final Range<Comparable> ALL;
    final Cut<C> lowerBound;
    final Cut<C> upperBound;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    static <C extends Comparable<?>> Ordering<Range<C>> rangeLexOrdering() {
        return Range.RangeLexOrdering.INSTANCE;
    }
    
    static <C extends Comparable<?>> Range<C> create(final Cut<C> lowerBound, final Cut<C> upperBound) {
        return new Range<C>(lowerBound, upperBound);
    }
    
    public static <C extends Comparable<?>> Range<C> open(final C lower, final C upper) {
        return create((com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)lower), (com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)upper));
    }
    
    public static <C extends Comparable<?>> Range<C> closed(final C lower, final C upper) {
        return create((com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)lower), (com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)upper));
    }
    
    public static <C extends Comparable<?>> Range<C> closedOpen(final C lower, final C upper) {
        return create((com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)lower), (com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)upper));
    }
    
    public static <C extends Comparable<?>> Range<C> openClosed(final C lower, final C upper) {
        return create((com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)lower), (com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)upper));
    }
    
    public static <C extends Comparable<?>> Range<C> range(final C lower, final BoundType lowerType, final C upper, final BoundType upperType) {
        Preconditions.checkNotNull(lowerType);
        Preconditions.checkNotNull(upperType);
        final Cut<C> lowerBound = (Cut<C>)((lowerType == BoundType.OPEN) ? Cut.aboveValue((Comparable)lower) : Cut.belowValue((Comparable)lower));
        final Cut<C> upperBound = (Cut<C>)((upperType == BoundType.OPEN) ? Cut.belowValue((Comparable)upper) : Cut.aboveValue((Comparable)upper));
        return create(lowerBound, upperBound);
    }
    
    public static <C extends Comparable<?>> Range<C> lessThan(final C endpoint) {
        return create((com.google.common.collect.Cut<C>)Cut.belowAll(), (com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)endpoint));
    }
    
    public static <C extends Comparable<?>> Range<C> atMost(final C endpoint) {
        return create((com.google.common.collect.Cut<C>)Cut.belowAll(), (com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)endpoint));
    }
    
    public static <C extends Comparable<?>> Range<C> upTo(final C endpoint, final BoundType boundType) {
        switch (Range.Range$1.$SwitchMap$com$google$common$collect$BoundType[boundType.ordinal()]) {
            case 1: {
                return lessThan(endpoint);
            }
            case 2: {
                return atMost(endpoint);
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public static <C extends Comparable<?>> Range<C> greaterThan(final C endpoint) {
        return create((com.google.common.collect.Cut<C>)Cut.aboveValue((Comparable)endpoint), (com.google.common.collect.Cut<C>)Cut.aboveAll());
    }
    
    public static <C extends Comparable<?>> Range<C> atLeast(final C endpoint) {
        return create((com.google.common.collect.Cut<C>)Cut.belowValue((Comparable)endpoint), (com.google.common.collect.Cut<C>)Cut.aboveAll());
    }
    
    public static <C extends Comparable<?>> Range<C> downTo(final C endpoint, final BoundType boundType) {
        switch (Range.Range$1.$SwitchMap$com$google$common$collect$BoundType[boundType.ordinal()]) {
            case 1: {
                return greaterThan(endpoint);
            }
            case 2: {
                return atLeast(endpoint);
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public static <C extends Comparable<?>> Range<C> all() {
        return (Range<C>)Range.ALL;
    }
    
    public static <C extends Comparable<?>> Range<C> singleton(final C value) {
        return closed(value, value);
    }
    
    public static <C extends Comparable<?>> Range<C> encloseAll(final Iterable<C> values) {
        Preconditions.checkNotNull(values);
        if (values instanceof SortedSet) {
            final SortedSet<C> set = (SortedSet)values;
            final Comparator<?> comparator = set.comparator();
            if (Ordering.natural().equals(comparator) || comparator == null) {
                return closed(set.first(), set.last());
            }
        }
        final Iterator<C> valueIterator = values.iterator();
        C max;
        C min = max = Preconditions.checkNotNull(valueIterator.next());
        while (valueIterator.hasNext()) {
            final C value = Preconditions.checkNotNull(valueIterator.next());
            min = Ordering.natural().min(min, value);
            max = Ordering.natural().max(max, value);
        }
        return closed(min, max);
    }
    
    private Range(final Cut<C> lowerBound, final Cut<C> upperBound) {
        this.lowerBound = Preconditions.checkNotNull(lowerBound);
        this.upperBound = Preconditions.checkNotNull(upperBound);
        if (lowerBound.compareTo((Cut)upperBound) > 0 || lowerBound == Cut.aboveAll() || upperBound == Cut.belowAll()) {
            throw new IllegalArgumentException("Invalid range: " + toString(lowerBound, upperBound));
        }
    }
    
    public boolean hasLowerBound() {
        return this.lowerBound != Cut.belowAll();
    }
    
    public C lowerEndpoint() {
        return (C)this.lowerBound.endpoint();
    }
    
    public BoundType lowerBoundType() {
        return this.lowerBound.typeAsLowerBound();
    }
    
    public boolean hasUpperBound() {
        return this.upperBound != Cut.aboveAll();
    }
    
    public C upperEndpoint() {
        return (C)this.upperBound.endpoint();
    }
    
    public BoundType upperBoundType() {
        return this.upperBound.typeAsUpperBound();
    }
    
    public boolean isEmpty() {
        return this.lowerBound.equals((Object)this.upperBound);
    }
    
    public boolean contains(final C value) {
        Preconditions.checkNotNull(value);
        return this.lowerBound.isLessThan((Comparable)value) && !this.upperBound.isLessThan((Comparable)value);
    }
    
    @Deprecated
    @InlineMe(replacement = "this.contains(input)")
    @Override
    public boolean apply(final C input) {
        return this.contains(input);
    }
    
    @Deprecated
    @InlineMe(replacement = "this.contains(input)")
    @Override
    public boolean test(final C input) {
        return this.contains(input);
    }
    
    public boolean containsAll(final Iterable<? extends C> values) {
        if (Iterables.isEmpty(values)) {
            return true;
        }
        if (values instanceof SortedSet) {
            final SortedSet<? extends C> set = (SortedSet)values;
            final Comparator<?> comparator = set.comparator();
            if (Ordering.natural().equals(comparator) || comparator == null) {
                return this.contains((C)set.first()) && this.contains((C)set.last());
            }
        }
        for (final C value : values) {
            if (!this.contains(value)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean encloses(final Range<C> other) {
        return this.lowerBound.compareTo((Cut)other.lowerBound) <= 0 && this.upperBound.compareTo((Cut)other.upperBound) >= 0;
    }
    
    public boolean isConnected(final Range<C> other) {
        return this.lowerBound.compareTo((Cut)other.upperBound) <= 0 && other.lowerBound.compareTo((Cut)this.upperBound) <= 0;
    }
    
    public Range<C> intersection(final Range<C> connectedRange) {
        final int lowerCmp = this.lowerBound.compareTo((Cut)connectedRange.lowerBound);
        final int upperCmp = this.upperBound.compareTo((Cut)connectedRange.upperBound);
        if (lowerCmp >= 0 && upperCmp <= 0) {
            return this;
        }
        if (lowerCmp <= 0 && upperCmp >= 0) {
            return connectedRange;
        }
        final Cut<C> newLower = (lowerCmp >= 0) ? this.lowerBound : connectedRange.lowerBound;
        final Cut<C> newUpper = (upperCmp <= 0) ? this.upperBound : connectedRange.upperBound;
        Preconditions.checkArgument(newLower.compareTo((Cut)newUpper) <= 0, "intersection is undefined for disconnected ranges %s and %s", this, connectedRange);
        return create(newLower, newUpper);
    }
    
    public Range<C> gap(final Range<C> otherRange) {
        if (this.lowerBound.compareTo((Cut)otherRange.upperBound) < 0 && otherRange.lowerBound.compareTo((Cut)this.upperBound) < 0) {
            throw new IllegalArgumentException("Ranges have a nonempty intersection: " + this + ", " + otherRange);
        }
        final boolean isThisFirst = this.lowerBound.compareTo((Cut)otherRange.lowerBound) < 0;
        final Range<C> firstRange = isThisFirst ? this : otherRange;
        final Range<C> secondRange = isThisFirst ? otherRange : this;
        return create(firstRange.upperBound, secondRange.lowerBound);
    }
    
    public Range<C> span(final Range<C> other) {
        final int lowerCmp = this.lowerBound.compareTo((Cut)other.lowerBound);
        final int upperCmp = this.upperBound.compareTo((Cut)other.upperBound);
        if (lowerCmp <= 0 && upperCmp >= 0) {
            return this;
        }
        if (lowerCmp >= 0 && upperCmp <= 0) {
            return other;
        }
        final Cut<C> newLower = (lowerCmp <= 0) ? this.lowerBound : other.lowerBound;
        final Cut<C> newUpper = (upperCmp >= 0) ? this.upperBound : other.upperBound;
        return create(newLower, newUpper);
    }
    
    public Range<C> canonical(final DiscreteDomain<C> domain) {
        Preconditions.checkNotNull(domain);
        final Cut<C> lower = (Cut<C>)this.lowerBound.canonical((DiscreteDomain)domain);
        final Cut<C> upper = (Cut<C>)this.upperBound.canonical((DiscreteDomain)domain);
        return (lower == this.lowerBound && upper == this.upperBound) ? this : create(lower, upper);
    }
    
    @Override
    public boolean equals(final Object object) {
        if (object instanceof Range) {
            final Range<?> other = (Range<?>)object;
            return this.lowerBound.equals((Object)other.lowerBound) && this.upperBound.equals((Object)other.upperBound);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.lowerBound.hashCode() * 31 + this.upperBound.hashCode();
    }
    
    @Override
    public String toString() {
        return toString(this.lowerBound, this.upperBound);
    }
    
    private static String toString(final Cut<?> lowerBound, final Cut<?> upperBound) {
        final StringBuilder sb = new StringBuilder(16);
        lowerBound.describeAsLowerBound(sb);
        sb.append("..");
        upperBound.describeAsUpperBound(sb);
        return sb.toString();
    }
    
    Cut<C> lowerBound() {
        return this.lowerBound;
    }
    
    Cut<C> upperBound() {
        return this.upperBound;
    }
    
    Object readResolve() {
        if (this.equals(Range.ALL)) {
            return all();
        }
        return this;
    }
    
    static int compareOrThrow(final Comparable left, final Comparable right) {
        return left.compareTo(right);
    }
    
    static {
        ALL = new Range<Comparable>((com.google.common.collect.Cut<Comparable>)Cut.belowAll(), (com.google.common.collect.Cut<Comparable>)Cut.aboveAll());
    }
}
