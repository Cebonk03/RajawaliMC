// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Spliterator;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Objects;
import java.util.Iterator;
import java.util.Set;
import java.util.Collection;
import java.io.Serializable;

public class ObjectArraySet<K> extends AbstractObjectSet<K> implements Serializable, Cloneable
{
    private static final long serialVersionUID = 1L;
    protected transient Object[] a;
    protected int size;
    
    public ObjectArraySet(final Object[] a) {
        this.a = a;
        this.size = a.length;
    }
    
    public ObjectArraySet() {
        this.a = ObjectArrays.EMPTY_ARRAY;
    }
    
    public ObjectArraySet(final int capacity) {
        this.a = new Object[capacity];
    }
    
    public ObjectArraySet(final ObjectCollection<K> c) {
        this(c.size());
        this.addAll((Collection<? extends K>)c);
    }
    
    public ObjectArraySet(final Collection<? extends K> c) {
        this(c.size());
        this.addAll(c);
    }
    
    public ObjectArraySet(final ObjectSet<K> c) {
        this(c.size());
        int i = 0;
        for (final Object x : c) {
            this.a[i] = x;
            ++i;
        }
        this.size = i;
    }
    
    public ObjectArraySet(final Set<? extends K> c) {
        this(c.size());
        int i = 0;
        for (final K x : c) {
            this.a[i] = x;
            ++i;
        }
        this.size = i;
    }
    
    public ObjectArraySet(final Object[] a, final int size) {
        this.a = a;
        this.size = size;
        if (size > a.length) {
            throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the array size (" + a.length + ")");
        }
    }
    
    public static <K> ObjectArraySet<K> of() {
        return (ObjectArraySet<K>)ofUnchecked();
    }
    
    public static <K> ObjectArraySet<K> of(final K e) {
        return ofUnchecked(e);
    }
    
    @SafeVarargs
    public static <K> ObjectArraySet<K> of(final K... a) {
        if (a.length == 2) {
            if (Objects.equals(a[0], a[1])) {
                throw new IllegalArgumentException("Duplicate element: " + a[1]);
            }
        }
        else if (a.length > 2) {
            ObjectOpenHashSet.of(a);
        }
        return (ObjectArraySet<K>)ofUnchecked((Object[])a);
    }
    
    public static <K> ObjectArraySet<K> ofUnchecked() {
        return new ObjectArraySet<K>();
    }
    
    @SafeVarargs
    public static <K> ObjectArraySet<K> ofUnchecked(final K... a) {
        return new ObjectArraySet<K>(a);
    }
    
    private int findKey(final Object o) {
        final Object[] a = this.a;
        int i = this.size;
        while (i-- != 0) {
            if (Objects.equals(a[i], o)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public ObjectIterator<K> iterator() {
        return (ObjectIterator<K>)new ObjectArraySet.ObjectArraySet$1(this);
    }
    
    @Override
    public ObjectSpliterator<K> spliterator() {
        return (ObjectSpliterator<K>)new ObjectArraySet.Spliterator(this);
    }
    
    @Override
    public boolean contains(final Object k) {
        return this.findKey(k) != -1;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public boolean remove(final Object k) {
        final int pos = this.findKey(k);
        if (pos == -1) {
            return false;
        }
        for (int tail = this.size - pos - 1, i = 0; i < tail; ++i) {
            this.a[pos + i] = this.a[pos + i + 1];
        }
        --this.size;
        this.a[this.size] = null;
        return true;
    }
    
    @Override
    public boolean add(final K k) {
        final int pos = this.findKey(k);
        if (pos != -1) {
            return false;
        }
        if (this.size == this.a.length) {
            final Object[] b = new Object[(this.size == 0) ? 2 : (this.size * 2)];
            int i = this.size;
            while (i-- != 0) {
                b[i] = this.a[i];
            }
            this.a = b;
        }
        this.a[this.size++] = k;
        return true;
    }
    
    @Override
    public void clear() {
        Arrays.fill(this.a, 0, this.size, null);
        this.size = 0;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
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
            a = (T[])new Object[this.size];
        }
        else if (a.length < this.size) {
            a = (T[])Array.newInstance(a.getClass().getComponentType(), this.size);
        }
        System.arraycopy(this.a, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }
    
    public ObjectArraySet<K> clone() {
        ObjectArraySet<K> c;
        try {
            c = (ObjectArraySet)super.clone();
        }
        catch (final CloneNotSupportedException cantHappen) {
            throw new InternalError();
        }
        c.a = this.a.clone();
        return c;
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        final Object[] a = this.a;
        for (int i = 0; i < this.size; ++i) {
            s.writeObject(a[i]);
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        final Object[] a2 = new Object[this.size];
        this.a = a2;
        final Object[] a = a2;
        for (int i = 0; i < this.size; ++i) {
            a[i] = s.readObject();
        }
    }
}
