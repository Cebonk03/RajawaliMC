// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.SafeMath;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Collection;
import java.io.Serializable;
import java.util.RandomAccess;

public class IntImmutableList extends IntLists.ImmutableListBase implements IntList, RandomAccess, Cloneable, Serializable
{
    private static final long serialVersionUID = 0L;
    static final IntImmutableList EMPTY;
    private final int[] a;
    
    public IntImmutableList(final int[] a) {
        this.a = a;
    }
    
    public IntImmutableList(final Collection<? extends Integer> c) {
        this(c.isEmpty() ? IntArrays.EMPTY_ARRAY : IntIterators.unwrap(IntIterators.asIntIterator(c.iterator())));
    }
    
    public IntImmutableList(final IntCollection c) {
        this(c.isEmpty() ? IntArrays.EMPTY_ARRAY : IntIterators.unwrap(c.iterator()));
    }
    
    public IntImmutableList(final IntList l) {
        this(l.isEmpty() ? IntArrays.EMPTY_ARRAY : new int[l.size()]);
        l.getElements(0, this.a, 0, l.size());
    }
    
    public IntImmutableList(final int[] a, final int offset, final int length) {
        this((length == 0) ? IntArrays.EMPTY_ARRAY : new int[length]);
        System.arraycopy(a, offset, this.a, 0, length);
    }
    
    public IntImmutableList(final IntIterator i) {
        this(i.hasNext() ? IntIterators.unwrap(i) : IntArrays.EMPTY_ARRAY);
    }
    
    public static IntImmutableList of() {
        return IntImmutableList.EMPTY;
    }
    
    public static IntImmutableList of(final int... init) {
        return (init.length == 0) ? of() : new IntImmutableList(init);
    }
    
    private static IntImmutableList convertTrustedToImmutableList(final IntArrayList arrayList) {
        if (arrayList.isEmpty()) {
            return of();
        }
        int[] backingArray = arrayList.elements();
        if (arrayList.size() != backingArray.length) {
            backingArray = Arrays.copyOf(backingArray, arrayList.size());
        }
        return new IntImmutableList(backingArray);
    }
    
    public static IntImmutableList toList(final IntStream stream) {
        return convertTrustedToImmutableList(IntArrayList.toList(stream));
    }
    
    public static IntImmutableList toListWithExpectedSize(final IntStream stream, final int expectedSize) {
        return convertTrustedToImmutableList(IntArrayList.toListWithExpectedSize(stream, expectedSize));
    }
    
    @Override
    public int getInt(final int index) {
        if (index >= this.a.length) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.a.length + ")");
        }
        return this.a[index];
    }
    
    @Override
    public int indexOf(final int k) {
        final int[] a = this.a;
        for (int i = 0, size = a.length; i < size; ++i) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final int k) {
        final int[] a = this.a;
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
    public void getElements(final int from, final int[] a, final int offset, final int length) {
        IntArrays.ensureOffsetLength(a, offset, length);
        System.arraycopy(this.a, from, a, offset, length);
    }
    
    @Override
    public void forEach(final IntConsumer action) {
        final int[] a = this.a;
        for (int i = 0; i < a.length; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public int[] toIntArray() {
        if (this.a.length == 0) {
            return IntArrays.EMPTY_ARRAY;
        }
        return this.a.clone();
    }
    
    @Override
    public int[] toArray(int[] a) {
        if (a == null || a.length < this.size()) {
            a = new int[this.a.length];
        }
        System.arraycopy(this.a, 0, a, 0, this.size());
        return a;
    }
    
    @Override
    public IntListIterator listIterator(final int index) {
        this.ensureIndex(index);
        return new IntListIterator() {
            int pos = index;
            
            @Override
            public boolean hasNext() {
                return this.pos < IntImmutableList.this.a.length;
            }
            
            @Override
            public boolean hasPrevious() {
                return this.pos > 0;
            }
            
            @Override
            public int nextInt() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                return IntImmutableList.this.a[this.pos++];
            }
            
            @Override
            public int previousInt() {
                if (!this.hasPrevious()) {
                    throw new NoSuchElementException();
                }
                final int[] access$000 = IntImmutableList.this.a;
                final int pos = this.pos - 1;
                this.pos = pos;
                return access$000[pos];
            }
            
            @Override
            public int nextIndex() {
                return this.pos;
            }
            
            @Override
            public int previousIndex() {
                return this.pos - 1;
            }
            
            @Override
            public void forEachRemaining(final IntConsumer action) {
                final int[] a = IntImmutableList.this.a;
                while (this.pos < a.length) {
                    action.accept(a[this.pos++]);
                }
            }
            
            @Override
            public void add(final int k) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public void set(final int k) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public int back(int n) {
                if (n < 0) {
                    throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                }
                final int remaining = this.pos;
                if (n < remaining) {
                    this.pos -= n;
                }
                else {
                    n = remaining;
                    this.pos = 0;
                }
                return n;
            }
            
            @Override
            public int skip(int n) {
                if (n < 0) {
                    throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                }
                final int remaining = IntImmutableList.this.a.length - this.pos;
                if (n < remaining) {
                    this.pos += n;
                }
                else {
                    n = remaining;
                    this.pos = IntImmutableList.this.a.length;
                }
                return n;
            }
        };
    }
    
    @Override
    public IntSpliterator spliterator() {
        return new Spliterator();
    }
    
    @Override
    public IntList subList(final int from, final int to) {
        if (from == 0 && to == this.size()) {
            return this;
        }
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from == to) {
            return IntImmutableList.EMPTY;
        }
        if (from > to) {
            throw new IllegalArgumentException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (IntList)new IntImmutableList.ImmutableSubList(this, from, to);
    }
    
    public IntImmutableList clone() {
        return this;
    }
    
    public boolean equals(final IntImmutableList l) {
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
        final int[] a1 = this.a;
        final int[] a2 = l.a;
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
        if (o instanceof IntImmutableList) {
            return this.equals((IntImmutableList)o);
        }
        if (o instanceof IntImmutableList.ImmutableSubList) {
            return ((IntImmutableList.ImmutableSubList)o).equals((Object)this);
        }
        return super.equals(o);
    }
    
    public int compareTo(final IntImmutableList l) {
        if (this.a == l.a) {
            return 0;
        }
        final int s1 = this.size();
        final int s2 = l.size();
        final int[] a1 = this.a;
        final int[] a2 = l.a;
        int i;
        for (i = 0; i < s1 && i < s2; ++i) {
            final int e1 = a1[i];
            final int e2 = a2[i];
            final int r;
            if ((r = Integer.compare(e1, e2)) != 0) {
                return r;
            }
        }
        return (i < s2) ? -1 : ((i < s1) ? 1 : 0);
    }
    
    @Override
    public int compareTo(final List<? extends Integer> l) {
        if (l instanceof IntImmutableList) {
            return this.compareTo((IntImmutableList)l);
        }
        if (l instanceof IntImmutableList.ImmutableSubList) {
            final IntImmutableList.ImmutableSubList other = (IntImmutableList.ImmutableSubList)l;
            return -other.compareTo((List)this);
        }
        return super.compareTo(l);
    }
    
    static {
        EMPTY = new IntImmutableList(IntArrays.EMPTY_ARRAY);
    }
    
    private final class Spliterator implements IntSpliterator
    {
        int pos;
        int max;
        
        public Spliterator(final IntImmutableList x0) {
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
        public boolean tryAdvance(final IntConsumer action) {
            if (this.pos >= this.max) {
                return false;
            }
            action.accept(IntImmutableList.this.a[this.pos++]);
            return true;
        }
        
        @Override
        public void forEachRemaining(final IntConsumer action) {
            final int[] a = IntImmutableList.this.a;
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
        public IntSpliterator trySplit() {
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
