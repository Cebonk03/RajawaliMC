// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.ListIterator;
import java.util.Spliterator;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.lang.reflect.Array;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.util.stream.Collector;
import java.io.Serializable;
import java.util.RandomAccess;

public class ReferenceArrayList<K> extends AbstractReferenceList<K> implements RandomAccess, Cloneable, Serializable
{
    private static final long serialVersionUID = -7046029254386353131L;
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    protected final boolean wrapped;
    protected transient K[] a;
    protected int size;
    private static final Collector<Object, ?, ReferenceArrayList<Object>> TO_LIST_COLLECTOR;
    
    private static final <K> K[] copyArraySafe(final K[] a, final int length) {
        if (length == 0) {
            return (K[])ObjectArrays.EMPTY_ARRAY;
        }
        return Arrays.copyOf(a, length, (Class<? extends K[]>)Object[].class);
    }
    
    private static final <K> K[] copyArrayFromSafe(final ReferenceArrayList<K> l) {
        return copyArraySafe(l.a, l.size);
    }
    
    protected ReferenceArrayList(final K[] a, final boolean wrapped) {
        this.a = a;
        this.wrapped = wrapped;
    }
    
    private void initArrayFromCapacity(final int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        }
        if (capacity == 0) {
            this.a = (K[])ObjectArrays.EMPTY_ARRAY;
        }
        else {
            this.a = (K[])new Object[capacity];
        }
    }
    
    public ReferenceArrayList(final int capacity) {
        this.initArrayFromCapacity(capacity);
        this.wrapped = false;
    }
    
    public ReferenceArrayList() {
        this.a = (K[])ObjectArrays.DEFAULT_EMPTY_ARRAY;
        this.wrapped = false;
    }
    
    public ReferenceArrayList(final Collection<? extends K> c) {
        if (c instanceof ReferenceArrayList) {
            this.a = copyArrayFromSafe((ReferenceArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof ReferenceList) {
                ((ReferenceList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = ObjectIterators.unwrap(c.iterator(), this.a);
            }
        }
        this.wrapped = false;
    }
    
    public ReferenceArrayList(final ReferenceCollection<? extends K> c) {
        if (c instanceof ReferenceArrayList) {
            this.a = copyArrayFromSafe((ReferenceArrayList)c);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(c.size());
            if (c instanceof ReferenceList) {
                ((ReferenceList)c).getElements(0, this.a, 0, this.size = c.size());
            }
            else {
                this.size = ObjectIterators.unwrap(c.iterator(), this.a);
            }
        }
        this.wrapped = false;
    }
    
    public ReferenceArrayList(final ReferenceList<? extends K> l) {
        if (l instanceof ReferenceArrayList) {
            this.a = copyArrayFromSafe((ReferenceArrayList)l);
            this.size = this.a.length;
        }
        else {
            this.initArrayFromCapacity(l.size());
            l.getElements(0, this.a, 0, this.size = l.size());
        }
        this.wrapped = false;
    }
    
    public ReferenceArrayList(final K[] a) {
        this(a, 0, a.length);
    }
    
    public ReferenceArrayList(final K[] a, final int offset, final int length) {
        this(length);
        System.arraycopy(a, offset, this.a, 0, length);
        this.size = length;
    }
    
    public ReferenceArrayList(final Iterator<? extends K> i) {
        this();
        while (i.hasNext()) {
            this.add(i.next());
        }
    }
    
    public ReferenceArrayList(final ObjectIterator<? extends K> i) {
        this();
        while (i.hasNext()) {
            this.add(i.next());
        }
    }
    
    public K[] elements() {
        return this.a;
    }
    
    public static <K> ReferenceArrayList<K> wrap(final K[] a, final int length) {
        if (length > a.length) {
            throw new IllegalArgumentException("The specified length (" + length + ") is greater than the array size (" + a.length + ")");
        }
        final ReferenceArrayList<K> l = new ReferenceArrayList<K>(a, true);
        l.size = length;
        return l;
    }
    
    public static <K> ReferenceArrayList<K> wrap(final K[] a) {
        return wrap(a, a.length);
    }
    
    public static <K> ReferenceArrayList<K> of() {
        return new ReferenceArrayList<K>();
    }
    
    @SafeVarargs
    public static <K> ReferenceArrayList<K> of(final K... init) {
        return (ReferenceArrayList<K>)wrap((Object[])init);
    }
    
    ReferenceArrayList<K> combine(final ReferenceArrayList<? extends K> toAddFrom) {
        this.addAll(toAddFrom);
        return this;
    }
    
    public static <K> Collector<K, ?, ReferenceArrayList<K>> toList() {
        return (Collector<K, ?, ReferenceArrayList<K>>)ReferenceArrayList.TO_LIST_COLLECTOR;
    }
    
    public static <K> Collector<K, ?, ReferenceArrayList<K>> toListWithExpectedSize(final int expectedSize) {
        if (expectedSize <= 10) {
            return toList();
        }
        return (Collector<K, ?, ReferenceArrayList<K>>)Collector.of((Supplier<?>)new ReferenceCollections.SizeDecreasingSupplier(expectedSize, size -> {
            if (size <= 10) {
                new(it.unimi.dsi.fastutil.objects.ReferenceArrayList.class)();
                new ReferenceArrayList();
            }
            else {
                new(it.unimi.dsi.fastutil.objects.ReferenceArrayList.class)();
                new ReferenceArrayList(size);
            }
            return;
        }), ReferenceArrayList::add, ReferenceArrayList::combine, new Collector.Characteristics[0]);
    }
    
    public void ensureCapacity(final int capacity) {
        if (capacity <= this.a.length || (this.a == ObjectArrays.DEFAULT_EMPTY_ARRAY && capacity <= 10)) {
            return;
        }
        if (this.wrapped) {
            this.a = ObjectArrays.ensureCapacity(this.a, capacity, this.size);
        }
        else if (capacity > this.a.length) {
            final Object[] t = new Object[capacity];
            System.arraycopy(this.a, 0, t, 0, this.size);
            this.a = (K[])t;
        }
        assert this.size <= this.a.length;
    }
    
    private void grow(int capacity) {
        if (capacity <= this.a.length) {
            return;
        }
        if (this.a != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
            capacity = (int)Math.max(Math.min(this.a.length + (long)(this.a.length >> 1), 2147483639L), capacity);
        }
        else if (capacity < 10) {
            capacity = 10;
        }
        if (this.wrapped) {
            this.a = ObjectArrays.forceCapacity(this.a, capacity, this.size);
        }
        else {
            final Object[] t = new Object[capacity];
            System.arraycopy(this.a, 0, t, 0, this.size);
            this.a = (K[])t;
        }
        assert this.size <= this.a.length;
    }
    
    @Override
    public void add(final int index, final K k) {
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
    public boolean add(final K k) {
        this.grow(this.size + 1);
        this.a[this.size++] = k;
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public K get(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        return this.a[index];
    }
    
    @Override
    public int indexOf(final Object k) {
        final Object[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final Object k) {
        final Object[] a = this.a;
        int i = this.size;
        while (i-- != 0) {
            if (k == a[i]) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public K remove(final int index) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final K[] a = this.a;
        final K old = a[index];
        --this.size;
        if (index != this.size) {
            System.arraycopy(a, index + 1, a, index, this.size - index);
        }
        a[this.size] = null;
        assert this.size <= a.length;
        return old;
    }
    
    @Override
    public boolean remove(final Object k) {
        final int index = this.indexOf(k);
        if (index == -1) {
            return false;
        }
        this.remove(index);
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public K set(final int index, final K k) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
        }
        final K old = this.a[index];
        this.a[index] = k;
        return old;
    }
    
    @Override
    public void clear() {
        Arrays.fill(this.a, 0, this.size, null);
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
            this.a = ObjectArrays.forceCapacity(this.a, size, this.size);
        }
        if (size > this.size) {
            Arrays.fill(this.a, this.size, size, null);
        }
        else {
            Arrays.fill(this.a, size, this.size, null);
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
        final K[] t = (K[])new Object[Math.max(n, this.size)];
        System.arraycopy(this.a, 0, t, 0, this.size);
        this.a = t;
        assert this.size <= this.a.length;
    }
    
    @Override
    public ReferenceList<K> subList(final int from, final int to) {
        if (from == 0 && to == this.size()) {
            return this;
        }
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from > to) {
            throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (ReferenceList<K>)new ReferenceArrayList.SubList(this, from, to);
    }
    
    @Override
    public void getElements(final int from, final Object[] a, final int offset, final int length) {
        ObjectArrays.ensureOffsetLength(a, offset, length);
        System.arraycopy(this.a, from, a, offset, length);
    }
    
    @Override
    public void removeElements(final int from, final int to) {
        it.unimi.dsi.fastutil.Arrays.ensureFromTo(this.size, from, to);
        System.arraycopy(this.a, to, this.a, from, this.size - to);
        this.size -= to - from;
        int i = to - from;
        while (i-- != 0) {
            this.a[this.size + i] = null;
        }
    }
    
    @Override
    public void addElements(final int index, final K[] a, final int offset, final int length) {
        this.ensureIndex(index);
        ObjectArrays.ensureOffsetLength(a, offset, length);
        this.grow(this.size + length);
        System.arraycopy(this.a, index, this.a, index + length, this.size - index);
        System.arraycopy(a, offset, this.a, index, length);
        this.size += length;
    }
    
    @Override
    public void setElements(final int index, final K[] a, final int offset, final int length) {
        this.ensureIndex(index);
        ObjectArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size + ")");
        }
        System.arraycopy(a, offset, this.a, index, length);
    }
    
    @Override
    public void forEach(final Consumer<? super K> action) {
        final K[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public boolean addAll(int index, final Collection<? extends K> c) {
        if (c instanceof ReferenceList) {
            return this.addAll(index, (ReferenceList)c);
        }
        this.ensureIndex(index);
        int n = c.size();
        if (n == 0) {
            return false;
        }
        this.grow(this.size + n);
        System.arraycopy(this.a, index, this.a, index + n, this.size - index);
        final Iterator<? extends K> i = c.iterator();
        this.size += n;
        while (n-- != 0) {
            this.a[index++] = (K)i.next();
        }
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public boolean addAll(final int index, final ReferenceList<? extends K> l) {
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
    public boolean removeAll(final Collection<?> c) {
        final Object[] a = this.a;
        int j = 0;
        for (int i = 0; i < this.size; ++i) {
            if (!c.contains(a[i])) {
                a[j++] = a[i];
            }
        }
        Arrays.fill(a, j, this.size, null);
        final boolean modified = this.size != j;
        this.size = j;
        return modified;
    }
    
    @Override
    public boolean removeIf(final Predicate<? super K> filter) {
        final K[] a = this.a;
        int j = 0;
        for (int i = 0; i < this.size; ++i) {
            if (!filter.test(a[i])) {
                a[j++] = a[i];
            }
        }
        Arrays.fill(a, j, this.size, null);
        final boolean modified = this.size != j;
        this.size = j;
        return modified;
    }
    
    @Override
    public Object[] toArray() {
        final int size = this.size();
        if (size == 0) {
            return ObjectArrays.EMPTY_ARRAY;
        }
        return Arrays.copyOf(this.a, size, (Class<? extends Object[]>)Object[].class);
    }
    
    @Override
    public <T> T[] toArray(T[] a) {
        if (a == null) {
            a = (T[])new Object[this.size()];
        }
        else if (a.length < this.size()) {
            a = (T[])Array.newInstance(a.getClass().getComponentType(), this.size());
        }
        System.arraycopy(this.a, 0, a, 0, this.size());
        if (a.length > this.size()) {
            a[this.size()] = null;
        }
        return a;
    }
    
    @Override
    public ObjectListIterator<K> listIterator(final int index) {
        this.ensureIndex(index);
        return new ObjectListIterator<K>() {
            int pos = index;
            int last = -1;
            
            @Override
            public boolean hasNext() {
                return this.pos < ReferenceArrayList.this.size;
            }
            
            @Override
            public boolean hasPrevious() {
                return this.pos > 0;
            }
            
            @Override
            public K next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                final K[] a = ReferenceArrayList.this.a;
                final int last = this.pos++;
                this.last = last;
                return a[last];
            }
            
            @Override
            public K previous() {
                if (!this.hasPrevious()) {
                    throw new NoSuchElementException();
                }
                final K[] a = ReferenceArrayList.this.a;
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
            public void add(final K k) {
                ReferenceArrayList.this.add(this.pos++, k);
                this.last = -1;
            }
            
            @Override
            public void set(final K k) {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                ReferenceArrayList.this.set(this.last, k);
            }
            
            @Override
            public void remove() {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                ReferenceArrayList.this.remove(this.last);
                if (this.last < this.pos) {
                    --this.pos;
                }
                this.last = -1;
            }
            
            @Override
            public void forEachRemaining(final Consumer<? super K> action) {
                final K[] a = ReferenceArrayList.this.a;
                while (this.pos < ReferenceArrayList.this.size) {
                    final K[] array = a;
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
                final int remaining = ReferenceArrayList.this.size - this.pos;
                if (n < remaining) {
                    this.pos += n;
                }
                else {
                    n = remaining;
                    this.pos = ReferenceArrayList.this.size;
                }
                this.last = this.pos - 1;
                return n;
            }
        };
    }
    
    @Override
    public ObjectSpliterator<K> spliterator() {
        return (ObjectSpliterator<K>)new ReferenceArrayList.Spliterator(this);
    }
    
    @Override
    public void sort(final Comparator<? super K> comp) {
        if (comp == null) {
            ObjectArrays.stableSort(this.a, 0, this.size);
        }
        else {
            ObjectArrays.stableSort(this.a, 0, this.size, (Comparator<K>)comp);
        }
    }
    
    @Override
    public void unstableSort(final Comparator<? super K> comp) {
        if (comp == null) {
            ObjectArrays.unstableSort(this.a, 0, this.size);
        }
        else {
            ObjectArrays.unstableSort(this.a, 0, this.size, (Comparator<K>)comp);
        }
    }
    
    public ReferenceArrayList<K> clone() {
        ReferenceArrayList<K> cloned = null;
        if (this.getClass() == ReferenceArrayList.class) {
            cloned = new ReferenceArrayList<K>(copyArraySafe(this.a, this.size), false);
            cloned.size = this.size;
        }
        else {
            try {
                cloned = (ReferenceArrayList)super.clone();
            }
            catch (final CloneNotSupportedException err) {
                throw new InternalError(err);
            }
            cloned.a = copyArraySafe(this.a, this.size);
        }
        return cloned;
    }
    
    public boolean equals(final ReferenceArrayList<K> l) {
        if (l == this) {
            return true;
        }
        int s = this.size();
        if (s != l.size()) {
            return false;
        }
        final K[] a1 = this.a;
        final K[] a2 = l.a;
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
        if (o instanceof ReferenceArrayList) {
            return this.equals((ReferenceArrayList)o);
        }
        if (o instanceof ReferenceArrayList.SubList) {
            return ((ReferenceArrayList.SubList)o).equals((Object)this);
        }
        return super.equals(o);
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        final K[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            s.writeObject(a[i]);
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        final Object[] a2 = new Object[this.size];
        this.a = (K[])a2;
        final K[] a = (K[])a2;
        for (int i = 0; i < this.size; ++i) {
            a[i] = (K)s.readObject();
        }
    }
    
    static {
        TO_LIST_COLLECTOR = Collector.of(ReferenceArrayList::new, ReferenceArrayList::add, ReferenceArrayList::combine, new Collector.Characteristics[0]);
    }
}
