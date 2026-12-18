// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.NoSuchElementException;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.lang.ref.WeakReference;
import java.util.Collection;

public final class WeakCollection<E> implements Collection<E>
{
    static final Object NO_VALUE;
    private final Collection<WeakReference<E>> collection;
    
    public WeakCollection() {
        this.collection = new ArrayList<WeakReference<E>>();
    }
    
    @Override
    public boolean add(final E value) {
        Preconditions.checkArgument(value != null, (Object)"Cannot add null value");
        return this.collection.add(new WeakReference<E>(value));
    }
    
    @Override
    public boolean addAll(final Collection<? extends E> collection) {
        final Collection<WeakReference<E>> values = this.collection;
        boolean ret = false;
        for (final E value : collection) {
            Preconditions.checkArgument(value != null, (Object)"Cannot add null value");
            ret |= values.add(new WeakReference<E>(value));
        }
        return ret;
    }
    
    @Override
    public void clear() {
        this.collection.clear();
    }
    
    @Override
    public boolean contains(final Object object) {
        if (object == null) {
            return false;
        }
        for (final E compare : this) {
            if (object.equals(compare)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsAll(final Collection<?> collection) {
        return this.toCollection().containsAll(collection);
    }
    
    @Override
    public boolean isEmpty() {
        return !this.iterator().hasNext();
    }
    
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            final Iterator<WeakReference<E>> it = WeakCollection.this.collection.iterator();
            Object value = WeakCollection.NO_VALUE;
            
            @Override
            public boolean hasNext() {
                Object value = this.value;
                if (value != null && value != WeakCollection.NO_VALUE) {
                    return true;
                }
                final Iterator<WeakReference<E>> it = this.it;
                value = null;
                while (it.hasNext()) {
                    final WeakReference<E> ref = it.next();
                    value = ref.get();
                    if (value != null) {
                        this.value = value;
                        return true;
                    }
                    it.remove();
                }
                return false;
            }
            
            @Override
            public E next() throws NoSuchElementException {
                if (!this.hasNext()) {
                    throw new NoSuchElementException("No more elements");
                }
                final E value = (E)this.value;
                this.value = WeakCollection.NO_VALUE;
                return value;
            }
            
            @Override
            public void remove() throws IllegalStateException {
                Preconditions.checkState(this.value == WeakCollection.NO_VALUE, (Object)"No last element");
                this.value = null;
                this.it.remove();
            }
        };
    }
    
    @Override
    public boolean remove(final Object object) {
        if (object == null) {
            return false;
        }
        final Iterator<E> it = this.iterator();
        while (it.hasNext()) {
            if (object.equals(it.next())) {
                it.remove();
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean removeAll(final Collection<?> collection) {
        final Iterator<E> it = this.iterator();
        boolean ret = false;
        while (it.hasNext()) {
            if (collection.contains(it.next())) {
                ret = true;
                it.remove();
            }
        }
        return ret;
    }
    
    @Override
    public boolean retainAll(final Collection<?> collection) {
        final Iterator<E> it = this.iterator();
        boolean ret = false;
        while (it.hasNext()) {
            if (!collection.contains(it.next())) {
                ret = true;
                it.remove();
            }
        }
        return ret;
    }
    
    @Override
    public int size() {
        int s = 0;
        for (final E value : this) {
            ++s;
        }
        return s;
    }
    
    @Override
    public Object[] toArray() {
        return this.toArray(new Object[0]);
    }
    
    @Override
    public <T> T[] toArray(final T[] array) {
        return this.toCollection().toArray(array);
    }
    
    private Collection<E> toCollection() {
        final ArrayList<E> collection = new ArrayList<E>();
        for (final E value : this) {
            collection.add(value);
        }
        return collection;
    }
    
    static {
        NO_VALUE = new Object();
    }
}
