// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import java.util.function.IntUnaryOperator;
import java.util.Spliterator;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.ListIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Comparator;
import java.util.function.UnaryOperator;
import java.util.Collection;
import java.io.Serializable;
import java.util.RandomAccess;
import java.util.Random;

public final class CharLists
{
    public static final EmptyList EMPTY_LIST;
    
    private CharLists() {
    }
    
    public static CharList shuffle(final CharList l, final Random random) {
        int i = l.size();
        while (i-- != 0) {
            final int p = random.nextInt(i + 1);
            final char t = l.getChar(i);
            l.set(i, l.getChar(p));
            l.set(p, t);
        }
        return l;
    }
    
    public static CharList emptyList() {
        return CharLists.EMPTY_LIST;
    }
    
    public static CharList singleton(final char element) {
        return new Singleton(element);
    }
    
    public static CharList singleton(final Object element) {
        return new Singleton((char)element);
    }
    
    public static CharList synchronize(final CharList l) {
        return (CharList)((l instanceof RandomAccess) ? new CharLists.SynchronizedRandomAccessList(l) : new CharLists.SynchronizedList(l));
    }
    
    public static CharList synchronize(final CharList l, final Object sync) {
        return (CharList)((l instanceof RandomAccess) ? new CharLists.SynchronizedRandomAccessList(l, sync) : new CharLists.SynchronizedList(l, sync));
    }
    
    public static CharList unmodifiable(final CharList l) {
        return (CharList)((l instanceof RandomAccess) ? new CharLists.UnmodifiableRandomAccessList(l) : new CharLists.UnmodifiableList(l));
    }
    
    static {
        EMPTY_LIST = new EmptyList();
    }
    
    public static class EmptyList extends CharCollections.EmptyCollection implements CharList, RandomAccess, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptyList() {
        }
        
        public char getChar(final int i) {
            throw new IndexOutOfBoundsException();
        }
        
        public boolean rem(final char k) {
            throw new UnsupportedOperationException();
        }
        
        public char removeChar(final int i) {
            throw new UnsupportedOperationException();
        }
        
        public void add(final int index, final char k) {
            throw new UnsupportedOperationException();
        }
        
        public char set(final int index, final char k) {
            throw new UnsupportedOperationException();
        }
        
        public int indexOf(final char k) {
            return -1;
        }
        
        public int lastIndexOf(final char k) {
            return -1;
        }
        
        public boolean addAll(final int i, final Collection<? extends Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public void replaceAll(final UnaryOperator<Character> operator) {
            throw new UnsupportedOperationException();
        }
        
        public void replaceAll(final CharUnaryOperator operator) {
            throw new UnsupportedOperationException();
        }
        
        public boolean addAll(final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        public boolean addAll(final int i, final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        public boolean addAll(final int i, final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public void add(final int index, final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Character get(final int index) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public boolean add(final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Character set(final int index, final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public Character remove(final int k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        public int indexOf(final Object k) {
            return -1;
        }
        
        @Deprecated
        public int lastIndexOf(final Object k) {
            return -1;
        }
        
        public void sort(final CharComparator comparator) {
        }
        
        public void unstableSort(final CharComparator comparator) {
        }
        
        @Deprecated
        public void sort(final Comparator<? super Character> comparator) {
        }
        
        @Deprecated
        public void unstableSort(final Comparator<? super Character> comparator) {
        }
        
        public CharListIterator listIterator() {
            return (CharListIterator)CharIterators.EMPTY_ITERATOR;
        }
        
        public CharListIterator iterator() {
            return (CharListIterator)CharIterators.EMPTY_ITERATOR;
        }
        
        public CharListIterator listIterator(final int i) {
            if (i == 0) {
                return (CharListIterator)CharIterators.EMPTY_ITERATOR;
            }
            throw new IndexOutOfBoundsException(String.valueOf(i));
        }
        
        public CharList subList(final int from, final int to) {
            if (from == 0 && to == 0) {
                return this;
            }
            throw new IndexOutOfBoundsException();
        }
        
        public void getElements(final int from, final char[] a, final int offset, final int length) {
            if (from == 0 && length == 0 && offset >= 0 && offset <= a.length) {
                return;
            }
            throw new IndexOutOfBoundsException();
        }
        
        public void removeElements(final int from, final int to) {
            throw new UnsupportedOperationException();
        }
        
        public void addElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        public void addElements(final int index, final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        public void setElements(final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        public void setElements(final int index, final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        public void setElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        public void size(final int s) {
            throw new UnsupportedOperationException();
        }
        
        public int compareTo(final List<? extends Character> o) {
            if (o == this) {
                return 0;
            }
            return o.isEmpty() ? 0 : -1;
        }
        
        public Object clone() {
            return CharLists.EMPTY_LIST;
        }
        
        public int hashCode() {
            return 1;
        }
        
        public boolean equals(final Object o) {
            return o instanceof List && ((List)o).isEmpty();
        }
        
        public String toString() {
            return "[]";
        }
        
        private Object readResolve() {
            return CharLists.EMPTY_LIST;
        }
    }
    
    public static class Singleton extends AbstractCharList implements RandomAccess, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        private final char element;
        
        protected Singleton(final char element) {
            this.element = element;
        }
        
        @Override
        public char getChar(final int i) {
            if (i == 0) {
                return this.element;
            }
            throw new IndexOutOfBoundsException();
        }
        
        @Override
        public boolean rem(final char k) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public char removeChar(final int i) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean contains(final char k) {
            return k == this.element;
        }
        
        @Override
        public int indexOf(final char k) {
            return (k == this.element) ? 0 : -1;
        }
        
        @Override
        public char[] toCharArray() {
            return new char[] { this.element };
        }
        
        @Override
        public CharListIterator listIterator() {
            return CharIterators.singleton(this.element);
        }
        
        @Override
        public CharListIterator iterator() {
            return this.listIterator();
        }
        
        @Override
        public CharSpliterator spliterator() {
            return CharSpliterators.singleton(this.element);
        }
        
        @Override
        public CharListIterator listIterator(final int i) {
            if (i > 1 || i < 0) {
                throw new IndexOutOfBoundsException();
            }
            final CharListIterator l = this.listIterator();
            if (i == 1) {
                l.nextChar();
            }
            return l;
        }
        
        @Override
        public CharList subList(final int from, final int to) {
            this.ensureIndex(from);
            this.ensureIndex(to);
            if (from > to) {
                throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
            }
            if (from != 0 || to != 1) {
                return CharLists.EMPTY_LIST;
            }
            return this;
        }
        
        @Deprecated
        @Override
        public void forEach(final Consumer<? super Character> action) {
            action.accept(this.element);
        }
        
        @Override
        public boolean addAll(final int i, final Collection<? extends Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean addAll(final Collection<? extends Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean removeAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean retainAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public boolean removeIf(final Predicate<? super Character> filter) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public void replaceAll(final UnaryOperator<Character> operator) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void replaceAll(final CharUnaryOperator operator) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void forEach(final CharConsumer action) {
            action.accept(this.element);
        }
        
        @Override
        public boolean addAll(final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean addAll(final int i, final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean addAll(final int i, final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean addAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean removeAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean retainAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean removeIf(final CharPredicate filter) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public IntIterator intIterator() {
            return IntIterators.singleton(this.element);
        }
        
        @Override
        public IntSpliterator intSpliterator() {
            return IntSpliterators.singleton(this.element);
        }
        
        @Deprecated
        @Override
        public Object[] toArray() {
            return new Object[] { this.element };
        }
        
        @Override
        public void sort(final CharComparator comparator) {
        }
        
        @Override
        public void unstableSort(final CharComparator comparator) {
        }
        
        @Deprecated
        @Override
        public void sort(final Comparator<? super Character> comparator) {
        }
        
        @Deprecated
        @Override
        public void unstableSort(final Comparator<? super Character> comparator) {
        }
        
        @Override
        public void getElements(final int from, final char[] a, final int offset, final int length) {
            if (offset < 0) {
                throw new ArrayIndexOutOfBoundsException("Offset (" + offset + ") is negative");
            }
            if (offset + length > a.length) {
                throw new ArrayIndexOutOfBoundsException("End index (" + (offset + length) + ") is greater than array length (" + a.length + ")");
            }
            if (from + length > this.size()) {
                throw new IndexOutOfBoundsException("End index (" + (from + length) + ") is greater than list size (" + this.size() + ")");
            }
            if (length <= 0) {
                return;
            }
            a[offset] = this.element;
        }
        
        @Override
        public void removeElements(final int from, final int to) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void addElements(final int index, final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void addElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setElements(final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setElements(final int index, final char[] a) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public int size() {
            return 1;
        }
        
        @Override
        public void size(final int size) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
        
        public Object clone() {
            return this;
        }
    }
    
    abstract static class ImmutableListBase extends AbstractCharList implements CharList
    {
        @Deprecated
        @Override
        public final void add(final int index, final char k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean add(final char k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final Collection<? extends Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final int index, final Collection<? extends Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final char removeChar(final int index) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean rem(final char k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean removeAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean retainAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean removeIf(final Predicate<? super Character> c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean removeIf(final CharPredicate c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void replaceAll(final UnaryOperator<Character> operator) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void replaceAll(final IntUnaryOperator operator) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void add(final int index, final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean add(final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final Character remove(final int index) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean remove(final Object k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final Character set(final int index, final Character k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final int index, final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean addAll(final int index, final CharList c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean removeAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final boolean retainAll(final CharCollection c) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final char set(final int index, final char k) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void clear() {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void size(final int size) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void removeElements(final int from, final int to) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void addElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void setElements(final int index, final char[] a, final int offset, final int length) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void sort(final CharComparator comp) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void unstableSort(final CharComparator comp) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void sort(final Comparator<? super Character> comparator) {
            throw new UnsupportedOperationException();
        }
        
        @Deprecated
        @Override
        public final void unstableSort(final Comparator<? super Character> comparator) {
            throw new UnsupportedOperationException();
        }
    }
}
