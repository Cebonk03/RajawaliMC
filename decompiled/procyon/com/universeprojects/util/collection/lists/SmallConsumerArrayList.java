// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.ListIterator;
import java.util.Spliterator;
import java.util.List;
import java.util.Comparator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import java.util.NoSuchElementException;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.lang.reflect.Array;
import java.util.function.Predicate;
import java.util.Iterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.Objects;
import java.util.RandomAccess;
import net.minecraft.world.entity.Entity;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.AbstractObjectList;

public final class SmallConsumerArrayList extends AbstractObjectList<Consumer<Entity>> implements RandomAccess
{
    private static final Consumer[] DEFAULT_EMPTY_ARRAY;
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    public transient Consumer<Entity>[] a;
    public int size;
    
    public SmallConsumerArrayList() {
        this.a = SmallConsumerArrayList.DEFAULT_EMPTY_ARRAY;
    }
    
    public Consumer<Entity>[] elements() {
        return this.a;
    }
    
    private void grow(final int capacity) {
        if (capacity <= this.a.length) {
            return;
        }
        final Consumer<Entity>[] t = new Consumer[capacity];
        System.arraycopy(this.a, 0, t, 0, this.size);
        this.a = t;
        assert this.size <= this.a.length;
    }
    
    @Override
    public void add(final int index, final Consumer<Entity> k) {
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
    public boolean add(final Consumer<Entity> k) {
        this.grow(this.size + 1);
        this.a[this.size++] = k;
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public Consumer<Entity> get(final int index) {
        return this.a[index];
    }
    
    @Override
    public int indexOf(final Object k) {
        final Object[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            if (Objects.equals(k, a[i])) {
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
            if (Objects.equals(k, a[i])) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public Consumer<Entity> remove(final int index) {
        final Consumer<Entity>[] a = this.a;
        final Consumer<Entity> old = a[index];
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
    public Consumer<Entity> set(final int index, final Consumer<Entity> k) {
        if (index >= this.size) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size);
        }
        final Consumer<Entity> old = this.a[index];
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
    
    @Override
    public ObjectList<Consumer<Entity>> subList(final int from, final int to) {
        throw new UnsupportedOperationException();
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
    public void addElements(final int index, final Consumer<Entity>[] a, final int offset, final int length) {
        this.ensureIndex(index);
        ObjectArrays.ensureOffsetLength(a, offset, length);
        this.grow(this.size + length);
        System.arraycopy(this.a, index, this.a, index + length, this.size - index);
        System.arraycopy(a, offset, this.a, index, length);
        this.size += length;
    }
    
    @Override
    public void setElements(final int index, final Consumer<Entity>[] a, final int offset, final int length) {
        this.ensureIndex(index);
        ObjectArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size);
        }
        System.arraycopy(a, offset, this.a, index, length);
    }
    
    @Override
    public void forEach(final Consumer<? super Consumer<Entity>> action) {
        final Consumer<Entity>[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            action.accept(a[i]);
        }
    }
    
    @Override
    public boolean addAll(int index, final Collection<? extends Consumer<Entity>> c) {
        if (c instanceof final ObjectList list) {
            return this.addAll(index, list);
        }
        this.ensureIndex(index);
        int n = c.size();
        if (n == 0) {
            return false;
        }
        this.grow(this.size + n);
        System.arraycopy(this.a, index, this.a, index + n, this.size - index);
        final Iterator<? extends Consumer<Entity>> i = c.iterator();
        this.size += n;
        while (n-- != 0) {
            this.a[index++] = (Consumer)i.next();
        }
        assert this.size <= this.a.length;
        return true;
    }
    
    @Override
    public boolean addAll(final int index, final ObjectList<? extends Consumer<Entity>> l) {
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
    public boolean removeIf(final Predicate<? super Consumer<Entity>> filter) {
        final Consumer<Entity>[] a = this.a;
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
    public ObjectListIterator<Consumer<Entity>> listIterator(final int index) {
        this.ensureIndex(index);
        return new ObjectListIterator<Consumer<Entity>>() {
            int pos = index;
            int last = -1;
            
            @Override
            public boolean hasNext() {
                return this.pos < SmallConsumerArrayList.this.size;
            }
            
            @Override
            public boolean hasPrevious() {
                return this.pos > 0;
            }
            
            @Override
            public Consumer<Entity> next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                final Consumer<Entity>[] a = SmallConsumerArrayList.this.a;
                final int last = this.pos++;
                this.last = last;
                return a[last];
            }
            
            @Override
            public Consumer<Entity> previous() {
                if (!this.hasPrevious()) {
                    throw new NoSuchElementException();
                }
                final Consumer<Entity>[] a = SmallConsumerArrayList.this.a;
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
            public void add(final Consumer<Entity> k) {
                SmallConsumerArrayList.this.add(this.pos++, k);
                this.last = -1;
            }
            
            @Override
            public void set(final Consumer<Entity> k) {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                SmallConsumerArrayList.this.set(this.last, k);
            }
            
            @Override
            public void remove() {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                SmallConsumerArrayList.this.remove(this.last);
                if (this.last < this.pos) {
                    --this.pos;
                }
                this.last = -1;
            }
            
            @Override
            public void forEachRemaining(final Consumer<? super Consumer<Entity>> action) {
                final Consumer<Entity>[] a = SmallConsumerArrayList.this.a;
                while (this.pos < SmallConsumerArrayList.this.size) {
                    final Consumer<Entity>[] array = a;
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
                final int remaining = SmallConsumerArrayList.this.size - this.pos;
                if (n < remaining) {
                    this.pos += n;
                }
                else {
                    n = remaining;
                    this.pos = SmallConsumerArrayList.this.size;
                }
                this.last = this.pos - 1;
                return n;
            }
        };
    }
    
    @Override
    public ObjectSpliterator<Consumer<Entity>> spliterator() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void sort(final Comparator<? super Consumer<Entity>> comp) {
        if (comp == null) {
            ObjectArrays.stableSort(this.a, 0, this.size);
        }
        else {
            ObjectArrays.stableSort(this.a, 0, this.size, (Comparator<Consumer<Entity>>)comp);
        }
    }
    
    @Override
    public void unstableSort(final Comparator<? super Consumer<Entity>> comp) {
        if (comp == null) {
            ObjectArrays.unstableSort(this.a, 0, this.size);
        }
        else {
            ObjectArrays.unstableSort(this.a, 0, this.size, (Comparator<Consumer<Entity>>)comp);
        }
    }
    
    public boolean equals(final SmallConsumerArrayList l) {
        if (l == this) {
            return true;
        }
        int s = this.size();
        if (s != l.size()) {
            return false;
        }
        final Consumer<Entity>[] a1 = this.a;
        final Consumer<Entity>[] a2 = l.a;
        if (a1 == a2 && s == l.size()) {
            return true;
        }
        while (s-- != 0) {
            if (!Objects.equals(a1[s], a2[s])) {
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
        if (o instanceof final SmallConsumerArrayList list) {
            return this.equals(list);
        }
        return super.equals(o);
    }
    
    public int compareTo(final SmallConsumerArrayList l) {
        final int s1 = this.size();
        final int s2 = l.size();
        final Consumer<Entity>[] a1 = this.a;
        final Consumer<Entity>[] a2 = l.a;
        int i;
        for (i = 0; i < s1 && i < s2; ++i) {
            final Consumer<Entity> e1 = a1[i];
            final Consumer<Entity> e2 = a2[i];
            final int r;
            if ((r = ((Comparable)e1).compareTo(e2)) != 0) {
                return r;
            }
        }
        return (i < s2) ? -1 : ((i < s1) ? 1 : 0);
    }
    
    @Override
    public int compareTo(final List<? extends Consumer<Entity>> l) {
        if (l instanceof SmallConsumerArrayList) {
            return this.compareTo(l);
        }
        return super.compareTo(l);
    }
    
    static {
        DEFAULT_EMPTY_ARRAY = new Consumer[0];
    }
}
