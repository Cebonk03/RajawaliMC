// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.ListIterator;
import java.util.Spliterator;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.function.LongPredicate;
import java.util.function.LongConsumer;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.io.Serializable;
import java.util.RandomAccess;

public class LongArrayList extends AbstractLongList implements RandomAccess, Cloneable, Serializable
{
    private static final long serialVersionUID = -7046029254386353130L;
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    protected transient long[] a;
    protected int size;
    
    private static final long[] copyArraySafe(final long[] a, final int length) {
        if (length == 0) {
            return LongArrays.EMPTY_ARRAY;
        }
        return Arrays.copyOf(a, length);
    }
    
    private static final long[] copyArrayFromSafe(final LongArrayList l) {
        return copyArraySafe(l.a, l.size);
    }
    
    protected LongArrayList(final long[] a, final boolean wrapped) {
        this.a = a;
    }
    
    private void initArrayFromCapacity(final int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        }
        if (capacity == 0) {
            this.a = LongArrays.EMPTY_ARRAY;
        }
        else {
            this.a = new long[capacity];
        }
    }
    
    public LongArrayList(final int capacity) {
        this.initArrayFromCapacity(capacity);
    }
    
    public LongArrayList() {
        this.a = LongArrays.DEFAULT_EMPTY_ARRAY;
    }
    
    public LongArrayList(final Collection<? extends Long> c) {
        if (c instanceof LongArrayList) {
            this.a = copyArrayFromSafe((LongArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof LongList) {
                ((LongList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = LongIterators.unwrap(LongIterators.asLongIterator((Iterator)c.iterator()), this.a);
            }
        }
    }
    
    public LongArrayList(final LongCollection c) {
        if (c instanceof LongArrayList) {
            this.a = copyArrayFromSafe((LongArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof LongList) {
                ((LongList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = LongIterators.unwrap(c.iterator(), this.a);
            }
        }
    }
    
    public LongArrayList(final LongList l) {
        if (l instanceof LongArrayList) {
            this.a = copyArrayFromSafe((LongArrayList)l);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(l.size());
            l.getElements(0, this.a, 0, this.size = l.size());
        }
    }
    
    public LongArrayList(final long[] a) {
        this(a, 0, a.length);
    }
    
    public LongArrayList(final long[] a, final int offset, final int length) {
        this(length);
        System.arraycopy(a, offset, this.a, 0, length);
        this.size = length;
    }
    
    public LongArrayList(final Iterator<? extends Long> i) {
        this();
        while (i.hasNext()) {
            this.add((long)i.next());
        }
    }
    
    public LongArrayList(final LongIterator i) {
        this();
        while (i.hasNext()) {
            this.add(i.nextLong());
        }
    }
    
    public long[] elements() {
        return this.a;
    }
    
    public static LongArrayList wrap(final long[] a, final int length) {
        if (length > a.length) {
            throw new IllegalArgumentException("The specified length (" + length + ") is greater than the array size (" + a.length + ")");
        }
        final LongArrayList l = new LongArrayList(a, true);
        l.size = length;
        return l;
    }
    
    public static LongArrayList wrap(final long[] a) {
        return wrap(a, a.length);
    }
    
    public static LongArrayList of() {
        return new LongArrayList();
    }
    
    public static LongArrayList of(final long... init) {
        return wrap(init);
    }
    
    public static LongArrayList toList(final LongStream stream) {
        return stream.collect(LongArrayList::new, LongArrayList::add, LongList::addAll);
    }
    
    public static LongArrayList toListWithExpectedSize(final LongStream stream, final int expectedSize) {
        if (expectedSize <= 10) {
            return toList(stream);
        }
        return stream.collect((Supplier<LongArrayList>)new LongCollections.SizeDecreasingSupplier(expectedSize, size -> {
            if (size <= 10) {
                new(it.unimi.dsi.fastutil.longs.LongArrayList.class)();
                new LongArrayList();
            }
            else {
                new(it.unimi.dsi.fastutil.longs.LongArrayList.class)();
                new LongArrayList(size);
            }
            return;
        }), LongArrayList::add, LongList::addAll);
    }
    
    public void ensureCapacity(final int capacity) {
        if (capacity <= this.a.length || (this.a == LongArrays.DEFAULT_EMPTY_ARRAY && capacity <= 10)) {
            return;
        }
        this.a = LongArrays.ensureCapacity(this.a, capacity, this.size);
        assert this.size <= this.a.length;
    }
    
    private void grow(int capacity) {
        if (capacity <= this.a.length) {
            return;
        }
        if (this.a != LongArrays.DEFAULT_EMPTY_ARRAY) {
            capacity = (int)Math.max(Math.min(this.a.length + (long)(this.a.length >> 1), 2147483639L), capacity);
        }
        else if (capacity < 10) {
            capacity = 10;
        }
        this.a = LongArrays.forceCapacity(this.a, capacity, this.size);
        assert this.size <= this.a.length;
    }
    
    @Override
    public void add(final int index, final long k) {
        this.ensureIndex(index);
        this.grow(this.size + 1);
        if (index != this.size) {
            System.arraycopy(this.a, index, this.a, index + 1, this.size - index);
        }
        this.a[index] = k;
        ++this.size;
        assert this.size <= this.a.length;
    }
    
    @Override
    public boolean add(final long k) {
        this.grow(this.size + 1);
        this.a[this.size++] = k;
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public long getLong(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        return this.a[index];
    }
    
    @Override
    public int indexOf(final long k) {
        final long[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final long k) {
        final long[] a = this.a;
        int i = this.size;
        while (i-- != 0) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public long removeLong(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final long[] a = this.a;
        final long old = a[index];
        --this.size;
        if (index != this.size) {
            System.arraycopy(a, index + 1, a, index, this.size - index);
        }
        assert this.size <= a.length;
        return old;
    }
    
    @Override
    public boolean rem(final long k) {
        final int index = this.indexOf(k);
        if (index == -1) {
            return false;
        }
        this.removeLong(index);
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public long set(final int index, final long k) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final long old = this.a[index];
        this.a[index] = k;
        return old;
    }
    
    @Override
    public void clear() {
        this.size = 0;
        assert this.size <= this.a.length;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public void size(final int size) {
        if (size > this.a.length) {
            this.a = LongArrays.forceCapacity(this.a, size, this.size);
        }
        if (size > this.size) {
            Arrays.fill(this.a, this.size, size, 0L);
        }
        this.size = size;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    public void trim() {
        this.trim(0);
    }
    
    public void trim(final int n) {
        if (n >= this.a.length || this.size == this.a.length) {
            return;
        }
        final long[] t = new long[Math.max(n, this.size)];
        System.arraycopy(this.a, 0, t, 0, this.size);
        this.a = t;
        assert this.size <= this.a.length;
    }
    
    @Override
    public LongList subList(final int from, final int to) {
        if (from == 0 && to == this.size()) {
            return this;
        }
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from > to) {
            throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (LongList)new LongArrayList.SubList(this, from, to);
    }
    
    @Override
    public void getElements(final int from, final long[] a, final int offset, final int length) {
        LongArrays.ensureOffsetLength(a, offset, length);
        System.arraycopy(this.a, from, a, offset, length);
    }
    
    @Override
    public void removeElements(final int from, final int to) {
        it.unimi.dsi.fastutil.Arrays.ensureFromTo(this.size, from, to);
        System.arraycopy(this.a, to, this.a, from, this.size - to);
        this.size -= to - from;
    }
    
    @Override
    public void addElements(final int index, final long[] a, final int offset, final int length) {
        this.ensureIndex(index);
        LongArrays.ensureOffsetLength(a, offset, length);
        this.grow(this.size + length);
        System.arraycopy(this.a, index, this.a, index + length, this.size - index);
        System.arraycopy(a, offset, this.a, index, length);
        this.size += length;
    }
    
    @Override
    public void setElements(final int index, final long[] a, final int offset, final int length) {
        this.ensureIndex(index);
        LongArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size + ")");
        }
        System.arraycopy(a, offset, this.a, index, length);
    }
    
    @Override
    public void forEach(final LongConsumer action) {
        final long[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public boolean addAll(int index, final LongCollection c) {
        if (c instanceof LongList) {
            return this.addAll(index, (LongList)c);
        }
        this.ensureIndex(index);
        int n = c.size();
        if (n == 0) {
            return false;
        }
        this.grow(this.size + n);
        System.arraycopy(this.a, index, this.a, index + n, this.size - index);
        final LongIterator i = c.iterator();
        this.size += n;
        while (n-- != 0) {
            this.a[index++] = i.nextLong();
        }
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public boolean addAll(final int index, final LongList l) {
        this.ensureIndex(index);
        final int n = l.size();
        if (n == 0) {
            return false;
        }
        this.grow(this.size + n);
        System.arraycopy(this.a, index, this.a, index + n, this.size - index);
        l.getElements(0, this.a, index, n);
        this.size += n;
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public boolean removeAll(final LongCollection c) {
        final long[] a = this.a;
        int j = 0;
        for (int i = 0; i < this.size; ++i) {
            if (!c.contains(a[i])) {
                a[j++] = a[i];
            }
        }
        final boolean modified = this.size != j;
        this.size = j;
        return modified;
    }
    
    @Override
    public boolean removeIf(final LongPredicate filter) {
        final long[] a = this.a;
        int j = 0;
        for (int i = 0; i < this.size; ++i) {
            if (!filter.test(a[i])) {
                a[j++] = a[i];
            }
        }
        final boolean modified = this.size != j;
        this.size = j;
        return modified;
    }
    
    @Override
    public long[] toArray(long[] a) {
        if (a == null || a.length < this.size) {
            a = Arrays.copyOf(a, this.size);
        }
        System.arraycopy(this.a, 0, a, 0, this.size);
        return a;
    }
    
    @Override
    public LongListIterator listIterator(final int index) {
        this.ensureIndex(index);
        return (LongListIterator)new LongArrayList.LongArrayList$1(this, index);
    }
    
    @Override
    public LongSpliterator spliterator() {
        return (LongSpliterator)new LongArrayList.Spliterator(this);
    }
    
    @Override
    public void sort(final LongComparator comp) {
        if (comp == null) {
            LongArrays.stableSort(this.a, 0, this.size);
        }
        else {
            LongArrays.stableSort(this.a, 0, this.size, comp);
        }
    }
    
    @Override
    public void unstableSort(final LongComparator comp) {
        if (comp == null) {
            LongArrays.unstableSort(this.a, 0, this.size);
        }
        else {
            LongArrays.unstableSort(this.a, 0, this.size, comp);
        }
    }
    
    public LongArrayList clone() {
        LongArrayList cloned = null;
        if (this.getClass() == LongArrayList.class) {
            cloned = new LongArrayList(copyArraySafe(this.a, this.size), false);
            cloned.size = this.size;
        }
        else {
            try {
                cloned = (LongArrayList)super.clone();
            }
            catch (final CloneNotSupportedException err) {
                throw new InternalError(err);
            }
            cloned.a = copyArraySafe(this.a, this.size);
        }
        return cloned;
    }
    
    public boolean equals(final LongArrayList l) {
        if (l == this) {
            return true;
        }
        int s = this.size();
        if (s != l.size()) {
            return false;
        }
        final long[] a1 = this.a;
        final long[] a2 = l.a;
        if (a1 == a2 && s == l.size()) {
            return true;
        }
        while (s-- != 0) {
            if (a1[s] != a2[s]) {
                return false;
            }
        }
        return true;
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
        if (o instanceof LongArrayList) {
            return this.equals((LongArrayList)o);
        }
        if (o instanceof LongArrayList.SubList) {
            return ((LongArrayList.SubList)o).equals((Object)this);
        }
        return super.equals(o);
    }
    
    public int compareTo(final LongArrayList l) {
        final int s1 = this.size();
        final int s2 = l.size();
        final long[] a1 = this.a;
        final long[] a2 = l.a;
        if (a1 == a2 && s1 == s2) {
            return 0;
        }
        int i;
        for (i = 0; i < s1 && i < s2; ++i) {
            final long e1 = a1[i];
            final long e2 = a2[i];
            final int r;
            if ((r = Long.compare(e1, e2)) != 0) {
                return r;
            }
        }
        return (i < s2) ? -1 : ((i < s1) ? 1 : 0);
    }
    
    @Override
    public int compareTo(final List<? extends Long> l) {
        if (l instanceof LongArrayList) {
            return this.compareTo((LongArrayList)l);
        }
        if (l instanceof LongArrayList.SubList) {
            return -((LongArrayList.SubList)l).compareTo((List)this);
        }
        return super.compareTo(l);
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        final long[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            s.writeLong(a[i]);
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        final long[] a2 = new long[this.size];
        this.a = a2;
        final long[] a = a2;
        for (int i = 0; i < this.size; ++i) {
            a[i] = s.readLong();
        }
    }
}
