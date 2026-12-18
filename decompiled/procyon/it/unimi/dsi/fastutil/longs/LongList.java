// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Iterator;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.RandomAccess;
import java.util.List;

public interface LongList extends List<Long>, Comparable<List<? extends Long>>, LongCollection
{
    LongListIterator iterator();
    
    default LongSpliterator spliterator() {
        if (this instanceof RandomAccess) {
            return (LongSpliterator)new AbstractLongList.IndexBasedSpliterator(this, 0);
        }
        return LongSpliterators.asSpliterator((LongIterator)this.iterator(), Size64.sizeOf(this), 16720);
    }
    
    LongListIterator listIterator();
    
    LongListIterator listIterator(final int p0);
    
    LongList subList(final int p0, final int p1);
    
    void size(final int p0);
    
    void getElements(final int p0, final long[] p1, final int p2, final int p3);
    
    void removeElements(final int p0, final int p1);
    
    void addElements(final int p0, final long[] p1);
    
    void addElements(final int p0, final long[] p1, final int p2, final int p3);
    
    default void setElements(final long[] a) {
        this.setElements(0, a);
    }
    
    default void setElements(final int index, final long[] a) {
        this.setElements(index, a, 0, a.length);
    }
    
    default void setElements(final int index, final long[] a, final int offset, final int length) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        }
        if (index > this.size()) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + this.size() + ")");
        }
        LongArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size()) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size() + ")");
        }
        final LongListIterator iter = this.listIterator(index);
        int i = 0;
        while (i < length) {
            iter.nextLong();
            iter.set(a[offset + i++]);
        }
    }
    
    boolean add(final long p0);
    
    void add(final int p0, final long p1);
    
    @Deprecated
    default void add(final int index, final Long key) {
        this.add(index, (long)key);
    }
    
    boolean addAll(final int p0, final LongCollection p1);
    
    long set(final int p0, final long p1);
    
    default void replaceAll(final LongUnaryOperator operator) {
        final LongListIterator iter = this.listIterator();
        while (iter.hasNext()) {
            iter.set(operator.applyAsLong(iter.nextLong()));
        }
    }
    
    default void replaceAll(final it.unimi.dsi.fastutil.longs.LongUnaryOperator operator) {
        this.replaceAll((LongUnaryOperator)operator);
    }
    
    @Deprecated
    default void replaceAll(final UnaryOperator<Long> operator) {
        Objects.requireNonNull(operator);
        LongUnaryOperator operator2;
        if (operator instanceof LongUnaryOperator) {
            operator2 = (LongUnaryOperator)operator;
        }
        else {
            Objects.requireNonNull(operator);
            operator2 = operator::apply;
        }
        this.replaceAll(operator2);
    }
    
    long getLong(final int p0);
    
    int indexOf(final long p0);
    
    int lastIndexOf(final long p0);
    
    @Deprecated
    default boolean contains(final Object key) {
        return super.contains(key);
    }
    
    @Deprecated
    default Long get(final int index) {
        return this.getLong(index);
    }
    
    @Deprecated
    default int indexOf(final Object o) {
        return this.indexOf((long)o);
    }
    
    @Deprecated
    default int lastIndexOf(final Object o) {
        return this.lastIndexOf((long)o);
    }
    
    @Deprecated
    default boolean add(final Long k) {
        return this.add((long)k);
    }
    
    long removeLong(final int p0);
    
    @Deprecated
    default boolean remove(final Object key) {
        return super.remove(key);
    }
    
    @Deprecated
    default Long remove(final int index) {
        return this.removeLong(index);
    }
    
    @Deprecated
    default Long set(final int index, final Long k) {
        return this.set(index, (long)k);
    }
    
    default boolean addAll(final int index, final LongList l) {
        return this.addAll(index, (LongCollection)l);
    }
    
    default boolean addAll(final LongList l) {
        return this.addAll(this.size(), l);
    }
    
    default LongList of() {
        return (LongList)LongImmutableList.of();
    }
    
    default LongList of(final long e) {
        return LongLists.singleton(e);
    }
    
    default LongList of(final long e0, final long e1) {
        return (LongList)LongImmutableList.of(new long[] { e0, e1 });
    }
    
    default LongList of(final long e0, final long e1, final long e2) {
        return (LongList)LongImmutableList.of(new long[] { e0, e1, e2 });
    }
    
    default LongList of(final long... a) {
        switch (a.length) {
            case 0: {
                return of();
            }
            case 1: {
                return of(a[0]);
            }
            default: {
                return (LongList)LongImmutableList.of(a);
            }
        }
    }
    
    @Deprecated
    default void sort(final Comparator<? super Long> comparator) {
        this.sort(LongComparators.asLongComparator((Comparator)comparator));
    }
    
    default void sort(final LongComparator comparator) {
        if (comparator == null) {
            this.unstableSort(comparator);
        }
        else {
            final long[] elements = this.toLongArray();
            LongArrays.stableSort(elements, comparator);
            this.setElements(elements);
        }
    }
    
    @Deprecated
    default void unstableSort(final Comparator<? super Long> comparator) {
        this.unstableSort(LongComparators.asLongComparator((Comparator)comparator));
    }
    
    default void unstableSort(final LongComparator comparator) {
        final long[] elements = this.toLongArray();
        if (comparator == null) {
            LongArrays.unstableSort(elements);
        }
        else {
            LongArrays.unstableSort(elements, comparator);
        }
        this.setElements(elements);
    }
}
