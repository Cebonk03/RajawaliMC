// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import java.util.ListIterator;
import java.util.Spliterator;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.DoublePredicate;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.io.Serializable;
import java.util.RandomAccess;

public class DoubleArrayList extends AbstractDoubleList implements RandomAccess, Cloneable, Serializable
{
    private static final long serialVersionUID = -7046029254386353130L;
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    protected transient double[] a;
    protected int size;
    
    private static final double[] copyArraySafe(final double[] a, final int length) {
        if (length == 0) {
            return DoubleArrays.EMPTY_ARRAY;
        }
        return Arrays.copyOf(a, length);
    }
    
    private static final double[] copyArrayFromSafe(final DoubleArrayList l) {
        return copyArraySafe(l.a, l.size);
    }
    
    protected DoubleArrayList(final double[] a, final boolean wrapped) {
        this.a = a;
    }
    
    private void initArrayFromCapacity(final int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        }
        if (capacity == 0) {
            this.a = DoubleArrays.EMPTY_ARRAY;
        }
        else {
            this.a = new double[capacity];
        }
    }
    
    public DoubleArrayList(final int capacity) {
        this.initArrayFromCapacity(capacity);
    }
    
    public DoubleArrayList() {
        this.a = DoubleArrays.DEFAULT_EMPTY_ARRAY;
    }
    
    public DoubleArrayList(final Collection<? extends Double> c) {
        if (c instanceof DoubleArrayList) {
            this.a = copyArrayFromSafe((DoubleArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof DoubleList) {
                ((DoubleList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = DoubleIterators.unwrap(DoubleIterators.asDoubleIterator(c.iterator()), this.a);
            }
        }
    }
    
    public DoubleArrayList(final DoubleCollection c) {
        if (c instanceof DoubleArrayList) {
            this.a = copyArrayFromSafe((DoubleArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof DoubleList) {
                ((DoubleList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = DoubleIterators.unwrap(c.iterator(), this.a);
            }
        }
    }
    
    public DoubleArrayList(final DoubleList l) {
        if (l instanceof DoubleArrayList) {
            this.a = copyArrayFromSafe((DoubleArrayList)l);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(l.size());
            l.getElements(0, this.a, 0, this.size = l.size());
        }
    }
    
    public DoubleArrayList(final double[] a) {
        this(a, 0, a.length);
    }
    
    public DoubleArrayList(final double[] a, final int offset, final int length) {
        this(length);
        System.arraycopy(a, offset, this.a, 0, length);
        this.size = length;
    }
    
    public DoubleArrayList(final Iterator<? extends Double> i) {
        this();
        while (i.hasNext()) {
            this.add((double)i.next());
        }
    }
    
    public DoubleArrayList(final DoubleIterator i) {
        this();
        while (i.hasNext()) {
            this.add(i.nextDouble());
        }
    }
    
    public double[] elements() {
        return this.a;
    }
    
    public static DoubleArrayList wrap(final double[] a, final int length) {
        if (length > a.length) {
            throw new IllegalArgumentException("The specified length (" + length + ") is greater than the array size (" + a.length + ")");
        }
        final DoubleArrayList l = new DoubleArrayList(a, true);
        l.size = length;
        return l;
    }
    
    public static DoubleArrayList wrap(final double[] a) {
        return wrap(a, a.length);
    }
    
    public static DoubleArrayList of() {
        return new DoubleArrayList();
    }
    
    public static DoubleArrayList of(final double... init) {
        return wrap(init);
    }
    
    public static DoubleArrayList toList(final DoubleStream stream) {
        return stream.collect(DoubleArrayList::new, DoubleArrayList::add, DoubleList::addAll);
    }
    
    public static DoubleArrayList toListWithExpectedSize(final DoubleStream stream, final int expectedSize) {
        if (expectedSize <= 10) {
            return toList(stream);
        }
        return stream.collect((Supplier<DoubleArrayList>)new DoubleCollections.SizeDecreasingSupplier(expectedSize, size -> {
            if (size <= 10) {
                new(it.unimi.dsi.fastutil.doubles.DoubleArrayList.class)();
                new DoubleArrayList();
            }
            else {
                new(it.unimi.dsi.fastutil.doubles.DoubleArrayList.class)();
                new DoubleArrayList(size);
            }
            return;
        }), DoubleArrayList::add, DoubleList::addAll);
    }
    
    public void ensureCapacity(final int capacity) {
        if (capacity <= this.a.length || (this.a == DoubleArrays.DEFAULT_EMPTY_ARRAY && capacity <= 10)) {
            return;
        }
        this.a = DoubleArrays.ensureCapacity(this.a, capacity, this.size);
        assert this.size <= this.a.length;
    }
    
    private void grow(int capacity) {
        if (capacity <= this.a.length) {
            return;
        }
        if (this.a != DoubleArrays.DEFAULT_EMPTY_ARRAY) {
            capacity = (int)Math.max(Math.min(this.a.length + (long)(this.a.length >> 1), 2147483639L), capacity);
        }
        else if (capacity < 10) {
            capacity = 10;
        }
        this.a = DoubleArrays.forceCapacity(this.a, capacity, this.size);
        assert this.size <= this.a.length;
    }
    
    @Override
    public void add(final int index, final double k) {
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
    public boolean add(final double k) {
        this.grow(this.size + 1);
        this.a[this.size++] = k;
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public double getDouble(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        return this.a[index];
    }
    
    @Override
    public int indexOf(final double k) {
        final double[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            if (Double.doubleToRawLongBits(k) == Double.doubleToRawLongBits(a[i])) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final double k) {
        final double[] a = this.a;
        int i = this.size;
        while (i-- != 0) {
            if (Double.doubleToRawLongBits(k) == Double.doubleToRawLongBits(a[i])) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public double removeDouble(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final double[] a = this.a;
        final double old = a[index];
        --this.size;
        if (index != this.size) {
            System.arraycopy(a, index + 1, a, index, this.size - index);
        }
        assert this.size <= a.length;
        return old;
    }
    
    @Override
    public boolean rem(final double k) {
        final int index = this.indexOf(k);
        if (index == -1) {
            return false;
        }
        this.removeDouble(index);
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public double set(final int index, final double k) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final double old = this.a[index];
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
            this.a = DoubleArrays.forceCapacity(this.a, size, this.size);
        }
        if (size > this.size) {
            Arrays.fill(this.a, this.size, size, 0.0);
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
        final double[] t = new double[Math.max(n, this.size)];
        System.arraycopy(this.a, 0, t, 0, this.size);
        this.a = t;
        assert this.size <= this.a.length;
    }
    
    @Override
    public DoubleList subList(final int from, final int to) {
        if (from == 0 && to == this.size()) {
            return this;
        }
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from > to) {
            throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (DoubleList)new DoubleArrayList.SubList(this, from, to);
    }
    
    @Override
    public void getElements(final int from, final double[] a, final int offset, final int length) {
        DoubleArrays.ensureOffsetLength(a, offset, length);
        System.arraycopy(this.a, from, a, offset, length);
    }
    
    @Override
    public void removeElements(final int from, final int to) {
        it.unimi.dsi.fastutil.Arrays.ensureFromTo(this.size, from, to);
        System.arraycopy(this.a, to, this.a, from, this.size - to);
        this.size -= to - from;
    }
    
    @Override
    public void addElements(final int index, final double[] a, final int offset, final int length) {
        this.ensureIndex(index);
        DoubleArrays.ensureOffsetLength(a, offset, length);
        this.grow(this.size + length);
        System.arraycopy(this.a, index, this.a, index + length, this.size - index);
        System.arraycopy(a, offset, this.a, index, length);
        this.size += length;
    }
    
    @Override
    public void setElements(final int index, final double[] a, final int offset, final int length) {
        this.ensureIndex(index);
        DoubleArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size + ")");
        }
        System.arraycopy(a, offset, this.a, index, length);
    }
    
    @Override
    public void forEach(final DoubleConsumer action) {
        final double[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public boolean addAll(int index, final DoubleCollection c) {
        if (c instanceof DoubleList) {
            return this.addAll(index, (DoubleList)c);
        }
        this.ensureIndex(index);
        int n = c.size();
        if (n == 0) {
            return false;
        }
        this.grow(this.size + n);
        System.arraycopy(this.a, index, this.a, index + n, this.size - index);
        final DoubleIterator i = c.iterator();
        this.size += n;
        while (n-- != 0) {
            this.a[index++] = i.nextDouble();
        }
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public boolean addAll(final int index, final DoubleList l) {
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
    public boolean removeAll(final DoubleCollection c) {
        final double[] a = this.a;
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
    public boolean removeIf(final DoublePredicate filter) {
        final double[] a = this.a;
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
    public double[] toArray(double[] a) {
        if (a == null || a.length < this.size) {
            a = Arrays.copyOf(a, this.size);
        }
        System.arraycopy(this.a, 0, a, 0, this.size);
        return a;
    }
    
    @Override
    public DoubleListIterator listIterator(final int index) {
        this.ensureIndex(index);
        return new DoubleListIterator() {
            int pos = index;
            int last = -1;
            
            @Override
            public boolean hasNext() {
                return this.pos < DoubleArrayList.this.size;
            }
            
            @Override
            public boolean hasPrevious() {
                return this.pos > 0;
            }
            
            @Override
            public double nextDouble() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                final double[] a = DoubleArrayList.this.a;
                final int last = this.pos++;
                this.last = last;
                return a[last];
            }
            
            @Override
            public double previousDouble() {
                if (!this.hasPrevious()) {
                    throw new NoSuchElementException();
                }
                final double[] a = DoubleArrayList.this.a;
                final int n = this.pos - 1;
                this.pos = n;
                this.last = n;
                return a[n];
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
            public void add(final double k) {
                DoubleArrayList.this.add(this.pos++, k);
                this.last = -1;
            }
            
            @Override
            public void set(final double k) {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                DoubleArrayList.this.set(this.last, k);
            }
            
            @Override
            public void remove() {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                DoubleArrayList.this.removeDouble(this.last);
                if (this.last < this.pos) {
                    --this.pos;
                }
                this.last = -1;
            }
            
            @Override
            public void forEachRemaining(final DoubleConsumer action) {
                final double[] a = DoubleArrayList.this.a;
                while (this.pos < DoubleArrayList.this.size) {
                    final double[] array = a;
                    final int last = this.pos++;
                    this.last = last;
                    action.accept(array[last]);
                }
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
                this.last = this.pos;
                return n;
            }
            
            @Override
            public int skip(int n) {
                if (n < 0) {
                    throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                }
                final int remaining = DoubleArrayList.this.size - this.pos;
                if (n < remaining) {
                    this.pos += n;
                }
                else {
                    n = remaining;
                    this.pos = DoubleArrayList.this.size;
                }
                this.last = this.pos - 1;
                return n;
            }
        };
    }
    
    @Override
    public DoubleSpliterator spliterator() {
        return (DoubleSpliterator)new DoubleArrayList.Spliterator(this);
    }
    
    @Override
    public void sort(final DoubleComparator comp) {
        if (comp == null) {
            DoubleArrays.stableSort(this.a, 0, this.size);
        }
        else {
            DoubleArrays.stableSort(this.a, 0, this.size, comp);
        }
    }
    
    @Override
    public void unstableSort(final DoubleComparator comp) {
        if (comp == null) {
            DoubleArrays.unstableSort(this.a, 0, this.size);
        }
        else {
            DoubleArrays.unstableSort(this.a, 0, this.size, comp);
        }
    }
    
    public DoubleArrayList clone() {
        DoubleArrayList cloned = null;
        if (this.getClass() == DoubleArrayList.class) {
            cloned = new DoubleArrayList(copyArraySafe(this.a, this.size), false);
            cloned.size = this.size;
        }
        else {
            try {
                cloned = (DoubleArrayList)super.clone();
            }
            catch (final CloneNotSupportedException err) {
                throw new InternalError(err);
            }
            cloned.a = copyArraySafe(this.a, this.size);
        }
        return cloned;
    }
    
    public boolean equals(final DoubleArrayList l) {
        if (l == this) {
            return true;
        }
        int s = this.size();
        if (s != l.size()) {
            return false;
        }
        final double[] a1 = this.a;
        final double[] a2 = l.a;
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
        if (o instanceof DoubleArrayList) {
            return this.equals((DoubleArrayList)o);
        }
        if (o instanceof DoubleArrayList.SubList) {
            return ((DoubleArrayList.SubList)o).equals((Object)this);
        }
        return super.equals(o);
    }
    
    public int compareTo(final DoubleArrayList l) {
        final int s1 = this.size();
        final int s2 = l.size();
        final double[] a1 = this.a;
        final double[] a2 = l.a;
        if (a1 == a2 && s1 == s2) {
            return 0;
        }
        int i;
        for (i = 0; i < s1 && i < s2; ++i) {
            final double e1 = a1[i];
            final double e2 = a2[i];
            final int r;
            if ((r = Double.compare(e1, e2)) != 0) {
                return r;
            }
        }
        return (i < s2) ? -1 : ((i < s1) ? 1 : 0);
    }
    
    @Override
    public int compareTo(final List<? extends Double> l) {
        if (l instanceof DoubleArrayList) {
            return this.compareTo((DoubleArrayList)l);
        }
        if (l instanceof DoubleArrayList.SubList) {
            return -((DoubleArrayList.SubList)l).compareTo((List)this);
        }
        return super.compareTo(l);
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        final double[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            s.writeDouble(a[i]);
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        final double[] a2 = new double[this.size];
        this.a = a2;
        final double[] a = a2;
        for (int i = 0; i < this.size; ++i) {
            a[i] = s.readDouble();
        }
    }
}
