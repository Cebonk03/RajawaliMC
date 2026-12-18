// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.util.Set;
import java.util.Arrays;
import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Collections;
import java.util.Iterator;
import java.util.Collection;
import java.util.function.ToIntFunction;
import java.util.function.Function;
import java.util.stream.Collector;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public abstract class ImmutableMultiset<E> extends ImmutableCollection<E> implements Multiset<E>
{
    @LazyInit
    private transient ImmutableList<E> asList;
    @LazyInit
    private transient ImmutableSet<Multiset.Entry<E>> entrySet;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = -889275714L;
    
    public static <E> Collector<E, ?, ImmutableMultiset<E>> toImmutableMultiset() {
        return CollectCollectors.toImmutableMultiset((Function<? super E, ? extends E>)Function.identity(), e -> 1);
    }
    
    public static <T, E> Collector<T, ?, ImmutableMultiset<E>> toImmutableMultiset(final Function<? super T, ? extends E> elementFunction, final ToIntFunction<? super T> countFunction) {
        return CollectCollectors.toImmutableMultiset(elementFunction, countFunction);
    }
    
    public static <E> ImmutableMultiset<E> of() {
        return RegularImmutableMultiset.EMPTY;
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1) {
        return copyFromElements(e1);
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1, final E e2) {
        return copyFromElements(e1, e2);
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1, final E e2, final E e3) {
        return copyFromElements(e1, e2, e3);
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1, final E e2, final E e3, final E e4) {
        return copyFromElements(e1, e2, e3, e4);
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1, final E e2, final E e3, final E e4, final E e5) {
        return copyFromElements(e1, e2, e3, e4, e5);
    }
    
    public static <E> ImmutableMultiset<E> of(final E e1, final E e2, final E e3, final E e4, final E e5, final E e6, final E... others) {
        return new ImmutableMultiset.Builder().add((Object)e1).add((Object)e2).add((Object)e3).add((Object)e4).add((Object)e5).add((Object)e6).add((Object[])others).build();
    }
    
    public static <E> ImmutableMultiset<E> copyOf(final E[] elements) {
        return (ImmutableMultiset<E>)copyFromElements((Object[])elements);
    }
    
    public static <E> ImmutableMultiset<E> copyOf(final Iterable<? extends E> elements) {
        if (elements instanceof ImmutableMultiset) {
            final ImmutableMultiset<E> result = (ImmutableMultiset)elements;
            if (!result.isPartialView()) {
                return result;
            }
        }
        final Multiset<? extends E> multiset = (Multiset<? extends E>)((elements instanceof Multiset) ? ((Iterable<? extends E>)elements) : LinkedHashMultiset.create((Iterable)elements));
        return copyFromEntries((Collection<? extends Multiset.Entry<? extends E>>)multiset.entrySet());
    }
    
    public static <E> ImmutableMultiset<E> copyOf(final Iterator<? extends E> elements) {
        final Multiset<E> multiset = (Multiset<E>)LinkedHashMultiset.create();
        Iterators.addAll(multiset, elements);
        return copyFromEntries((Collection<? extends Multiset.Entry<? extends E>>)multiset.entrySet());
    }
    
    private static <E> ImmutableMultiset<E> copyFromElements(final E... elements) {
        final Multiset<E> multiset = (Multiset<E>)LinkedHashMultiset.create();
        Collections.addAll(multiset, elements);
        return copyFromEntries((Collection<? extends Multiset.Entry<? extends E>>)multiset.entrySet());
    }
    
    static <E> ImmutableMultiset<E> copyFromEntries(final Collection<? extends Multiset.Entry<? extends E>> entries) {
        if (entries.isEmpty()) {
            return of();
        }
        return RegularImmutableMultiset.create((Collection)entries);
    }
    
    ImmutableMultiset() {
    }
    
    @Override
    public UnmodifiableIterator<E> iterator() {
        final Iterator<Multiset.Entry<E>> entryIterator = this.entrySet().iterator();
        return (UnmodifiableIterator<E>)new ImmutableMultiset.ImmutableMultiset$1(this, (Iterator)entryIterator);
    }
    
    @Override
    public ImmutableList<E> asList() {
        final ImmutableList<E> result = this.asList;
        return (result == null) ? (this.asList = super.asList()) : result;
    }
    
    @Override
    public boolean contains(final Object object) {
        return this.count(object) > 0;
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final int add(final E element, final int occurrences) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final int remove(final Object element, final int occurrences) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final int setCount(final E element, final int count) {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated
    @CanIgnoreReturnValue
    @DoNotCall("Always throws UnsupportedOperationException")
    @Override
    public final boolean setCount(final E element, final int oldCount, final int newCount) {
        throw new UnsupportedOperationException();
    }
    
    @GwtIncompatible
    @Override
    int copyIntoArray(final Object[] dst, int offset) {
        for (final Multiset.Entry<E> entry : this.entrySet()) {
            Arrays.fill(dst, offset, offset + entry.getCount(), entry.getElement());
            offset += entry.getCount();
        }
        return offset;
    }
    
    @Override
    public boolean equals(final Object object) {
        return Multisets.equalsImpl((Multiset)this, object);
    }
    
    @Override
    public int hashCode() {
        return Sets.hashCodeImpl(this.entrySet());
    }
    
    @Override
    public String toString() {
        return this.entrySet().toString();
    }
    
    @Override
    public abstract ImmutableSet<E> elementSet();
    
    @Override
    public ImmutableSet<Multiset.Entry<E>> entrySet() {
        final ImmutableSet<Multiset.Entry<E>> es = this.entrySet;
        return (es == null) ? (this.entrySet = this.createEntrySet()) : es;
    }
    
    private ImmutableSet<Multiset.Entry<E>> createEntrySet() {
        return (ImmutableSet<Multiset.Entry<E>>)(this.isEmpty() ? ImmutableSet.of() : new ImmutableMultiset.EntrySet(this, (ImmutableMultiset.ImmutableMultiset$1)null));
    }
    
    abstract Multiset.Entry<E> getEntry(final int index);
    
    @GwtIncompatible
    @J2ktIncompatible
    @Override
    Object writeReplace() {
        return new ImmutableMultiset.SerializedForm((Multiset)this);
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
    
    public static <E> ImmutableMultiset.Builder<E> builder() {
        return (ImmutableMultiset.Builder<E>)new ImmutableMultiset.Builder();
    }
}
