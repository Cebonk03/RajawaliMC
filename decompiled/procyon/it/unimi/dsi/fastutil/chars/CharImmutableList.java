// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import it.unimi.dsi.fastutil.SafeMath;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.List;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Collection;
import java.io.Serializable;
import java.util.RandomAccess;

public class CharImmutableList extends CharLists.ImmutableListBase implements CharList, RandomAccess, Cloneable, Serializable
{
    private static final long serialVersionUID = 0L;
    static final CharImmutableList EMPTY;
    private final char[] a;
    
    public CharImmutableList(final char[] a) {
        this.a = a;
    }
    
    public CharImmutableList(final Collection<? extends Character> c) {
        this(c.isEmpty() ? CharArrays.EMPTY_ARRAY : CharIterators.unwrap(CharIterators.asCharIterator((Iterator)c.iterator())));
    }
    
    public CharImmutableList(final CharCollection c) {
        this(c.isEmpty() ? CharArrays.EMPTY_ARRAY : CharIterators.unwrap(c.iterator()));
    }
    
    public CharImmutableList(final CharList l) {
        this(l.isEmpty() ? CharArrays.EMPTY_ARRAY : new char[l.size()]);
        l.getElements(0, this.a, 0, l.size());
    }
    
    public CharImmutableList(final char[] a, final int offset, final int length) {
        this((length == 0) ? CharArrays.EMPTY_ARRAY : new char[length]);
        System.arraycopy(a, offset, this.a, 0, length);
    }
    
    public CharImmutableList(final CharIterator i) {
        this(i.hasNext() ? CharIterators.unwrap(i) : CharArrays.EMPTY_ARRAY);
    }
    
    public static CharImmutableList of() {
        return CharImmutableList.EMPTY;
    }
    
    public static CharImmutableList of(final char... init) {
        return (init.length == 0) ? of() : new CharImmutableList(init);
    }
    
    @Override
    public char getChar(final int index) {
        if (index >= this.a.length) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.a.length + ")");
        }
        return this.a[index];
    }
    
    @Override
    public int indexOf(final char k) {
        final char[] a = this.a;
        for (int i = 0, size = a.length; i < size; ++i) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final char k) {
        final char[] a = this.a;
        int i = a.length;
        while (i-- != 0) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int size() {
        return this.a.length;
    }
    
    @Override
    public boolean isEmpty() {
        return this.a.length == 0;
    }
    
    @Override
    public void getElements(final int from, final char[] a, final int offset, final int length) {
        CharArrays.ensureOffsetLength(a, offset, length);
        System.arraycopy(this.a, from, a, offset, length);
    }
    
    @Override
    public void forEach(final CharConsumer action) {
        final char[] a = this.a;
        for (int i = 0; i < a.length; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public char[] toCharArray() {
        if (this.a.length == 0) {
            return CharArrays.EMPTY_ARRAY;
        }
        return this.a.clone();
    }
    
    @Override
    public char[] toArray(char[] a) {
        if (a == null || a.length < this.size()) {
            a = new char[this.a.length];
        }
        System.arraycopy(this.a, 0, a, 0, this.size());
        return a;
    }
    
    @Override
    public CharListIterator listIterator(final int index) {
        this.ensureIndex(index);
        return (CharListIterator)new CharImmutableList.CharImmutableList$1(this, index);
    }
    
    @Override
    public CharSpliterator spliterator() {
        return new Spliterator();
    }
    
    @Override
    public CharList subList(final int from, final int to) {
        if (from == 0 && to == this.size()) {
            return this;
        }
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from == to) {
            return CharImmutableList.EMPTY;
        }
        if (from > to) {
            throw new IllegalArgumentException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (CharList)new CharImmutableList.ImmutableSubList(this, from, to);
    }
    
    public CharImmutableList clone() {
        return this;
    }
    
    public boolean equals(final CharImmutableList l) {
        if (l == this) {
            return true;
        }
        if (this.a == l.a) {
            return true;
        }
        final int s = this.size();
        if (s != l.size()) {
            return false;
        }
        final char[] a1 = this.a;
        final char[] a2 = l.a;
        return Arrays.equals(a1, a2);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (!(o instanceof List)) {
            return false;
        }
        if (o instanceof CharImmutableList) {
            return this.equals((CharImmutableList)o);
        }
        if (o instanceof CharImmutableList.ImmutableSubList) {
            return ((CharImmutableList.ImmutableSubList)o).equals((Object)this);
        }
        return super.equals(o);
    }
    
    public int compareTo(final CharImmutableList l) {
        if (this.a == l.a) {
            return 0;
        }
        final int s1 = this.size();
        final int s2 = l.size();
        final char[] a1 = this.a;
        final char[] a2 = l.a;
        int i;
        for (i = 0; i < s1 && i < s2; ++i) {
            final char e1 = a1[i];
            final char e2 = a2[i];
            final int r;
            if ((r = Character.compare(e1, e2)) != 0) {
                return r;
            }
        }
        return (i < s2) ? -1 : ((i < s1) ? 1 : 0);
    }
    
    @Override
    public int compareTo(final List<? extends Character> l) {
        if (l instanceof CharImmutableList) {
            return this.compareTo((CharImmutableList)l);
        }
        if (l instanceof CharImmutableList.ImmutableSubList) {
            final CharImmutableList.ImmutableSubList other = (CharImmutableList.ImmutableSubList)l;
            return -other.compareTo((List)this);
        }
        return super.compareTo(l);
    }
    
    static {
        EMPTY = new CharImmutableList(CharArrays.EMPTY_ARRAY);
    }
    
    private final class Spliterator implements CharSpliterator
    {
        int pos;
        int max;
        
        public Spliterator(final CharImmutableList x0) {
            this(0, x0.a.length);
        }
        
        private Spliterator(final int pos, final int max) {
            assert pos <= max : "pos " + pos + " must be <= max " + max;
            this.pos = pos;
            this.max = max;
        }
        
        @Override
        public int characteristics() {
            return 17744;
        }
        
        @Override
        public long estimateSize() {
            return this.max - this.pos;
        }
        
        @Override
        public boolean tryAdvance(final CharConsumer action) {
            if (this.pos >= this.max) {
                return false;
            }
            action.accept(CharImmutableList.this.a[this.pos++]);
            return true;
        }
        
        @Override
        public void forEachRemaining(final CharConsumer action) {
            final char[] a = CharImmutableList.this.a;
            while (this.pos < this.max) {
                action.accept(a[this.pos]);
                ++this.pos;
            }
        }
        
        @Override
        public long skip(long n) {
            if (n < 0L) {
                throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            }
            if (this.pos >= this.max) {
                return 0L;
            }
            final int remaining = this.max - this.pos;
            if (n < remaining) {
                this.pos = SafeMath.safeLongToInt(this.pos + n);
                return n;
            }
            n = remaining;
            this.pos = this.max;
            return n;
        }
        
        @Override
        public CharSpliterator trySplit() {
            final int retLen = this.max - this.pos >> 1;
            if (retLen <= 1) {
                return null;
            }
            final int retMax;
            final int myNewPos = retMax = this.pos + retLen;
            final int oldPos = this.pos;
            this.pos = myNewPos;
            return new Spliterator(oldPos, retMax);
        }
    }
}
