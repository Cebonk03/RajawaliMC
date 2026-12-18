// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import it.unimi.dsi.fastutil.SafeMath;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.RandomAccess;
import java.util.List;

public interface CharList extends List<Character>, Comparable<List<? extends Character>>, CharCollection
{
    CharListIterator iterator();
    
    default CharSpliterator spliterator() {
        if (this instanceof RandomAccess) {
            return (CharSpliterator)new AbstractCharList.IndexBasedSpliterator(this, 0);
        }
        return CharSpliterators.asSpliterator((CharIterator)this.iterator(), Size64.sizeOf(this), 16720);
    }
    
    CharListIterator listIterator();
    
    CharListIterator listIterator(final int p0);
    
    CharList subList(final int p0, final int p1);
    
    void size(final int p0);
    
    void getElements(final int p0, final char[] p1, final int p2, final int p3);
    
    void removeElements(final int p0, final int p1);
    
    void addElements(final int p0, final char[] p1);
    
    void addElements(final int p0, final char[] p1, final int p2, final int p3);
    
    default void setElements(final char[] a) {
        this.setElements(0, a);
    }
    
    default void setElements(final int index, final char[] a) {
        this.setElements(index, a, 0, a.length);
    }
    
    default void setElements(final int index, final char[] a, final int offset, final int length) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        }
        if (index > this.size()) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + this.size() + ")");
        }
        CharArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size()) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size() + ")");
        }
        final CharListIterator iter = this.listIterator(index);
        int i = 0;
        while (i < length) {
            iter.nextChar();
            iter.set(a[offset + i++]);
        }
    }
    
    boolean add(final char p0);
    
    void add(final int p0, final char p1);
    
    @Deprecated
    default void add(final int index, final Character key) {
        this.add(index, (char)key);
    }
    
    boolean addAll(final int p0, final CharCollection p1);
    
    char set(final int p0, final char p1);
    
    default void replaceAll(final CharUnaryOperator operator) {
        final CharListIterator iter = this.listIterator();
        while (iter.hasNext()) {
            iter.set(operator.apply(iter.nextChar()));
        }
    }
    
    default void replaceAll(final IntUnaryOperator operator) {
        this.replaceAll((operator instanceof CharUnaryOperator) ? ((CharUnaryOperator)operator) : (x -> SafeMath.safeIntToChar(operator.applyAsInt(x))));
    }
    
    @Deprecated
    default void replaceAll(final UnaryOperator<Character> operator) {
        Objects.requireNonNull(operator);
        CharUnaryOperator operator2;
        if (operator instanceof CharUnaryOperator) {
            operator2 = (CharUnaryOperator)operator;
        }
        else {
            Objects.requireNonNull(operator);
            operator2 = operator::apply;
        }
        this.replaceAll(operator2);
    }
    
    char getChar(final int p0);
    
    int indexOf(final char p0);
    
    int lastIndexOf(final char p0);
    
    @Deprecated
    default boolean contains(final Object key) {
        return super.contains(key);
    }
    
    @Deprecated
    default Character get(final int index) {
        return this.getChar(index);
    }
    
    @Deprecated
    default int indexOf(final Object o) {
        return this.indexOf((char)o);
    }
    
    @Deprecated
    default int lastIndexOf(final Object o) {
        return this.lastIndexOf((char)o);
    }
    
    @Deprecated
    default boolean add(final Character k) {
        return this.add((char)k);
    }
    
    char removeChar(final int p0);
    
    @Deprecated
    default boolean remove(final Object key) {
        return super.remove(key);
    }
    
    @Deprecated
    default Character remove(final int index) {
        return this.removeChar(index);
    }
    
    @Deprecated
    default Character set(final int index, final Character k) {
        return this.set(index, (char)k);
    }
    
    default boolean addAll(final int index, final CharList l) {
        return this.addAll(index, (CharCollection)l);
    }
    
    default boolean addAll(final CharList l) {
        return this.addAll(this.size(), l);
    }
    
    default CharList of() {
        return CharImmutableList.of();
    }
    
    default CharList of(final char e) {
        return CharLists.singleton(e);
    }
    
    default CharList of(final char e0, final char e1) {
        return CharImmutableList.of(new char[] { e0, e1 });
    }
    
    default CharList of(final char e0, final char e1, final char e2) {
        return CharImmutableList.of(new char[] { e0, e1, e2 });
    }
    
    default CharList of(final char... a) {
        switch (a.length) {
            case 0: {
                return of();
            }
            case 1: {
                return of(a[0]);
            }
            default: {
                return CharImmutableList.of(a);
            }
        }
    }
    
    @Deprecated
    default void sort(final Comparator<? super Character> comparator) {
        this.sort(CharComparators.asCharComparator((Comparator)comparator));
    }
    
    default void sort(final CharComparator comparator) {
        if (comparator == null) {
            this.unstableSort(comparator);
        }
        else {
            final char[] elements = this.toCharArray();
            CharArrays.stableSort(elements, comparator);
            this.setElements(elements);
        }
    }
    
    @Deprecated
    default void unstableSort(final Comparator<? super Character> comparator) {
        this.unstableSort(CharComparators.asCharComparator((Comparator)comparator));
    }
    
    default void unstableSort(final CharComparator comparator) {
        final char[] elements = this.toCharArray();
        if (comparator == null) {
            CharArrays.unstableSort(elements);
        }
        else {
            CharArrays.unstableSort(elements, comparator);
        }
        this.setElements(elements);
    }
}
