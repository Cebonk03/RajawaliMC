// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.sets;

import java.util.Collection;
import java.util.Objects;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

public final class SingleElementSet<E> implements Set<E>
{
    private E element;
    private int size;
    
    public SingleElementSet() {
        this(null);
    }
    
    public SingleElementSet(final E element) {
        if (element == null) {
            this.element = null;
            this.size = 0;
        }
        else {
            this.element = element;
            this.size = 1;
        }
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    @Override
    public boolean contains(final Object o) {
        return this.size == 1 && (this.element == o || this.element.equals(o));
    }
    
    @Override
    public Iterator<E> iterator() {
        if (this.size == 0) {
            return Collections.emptyIterator();
        }
        return new Iterator<E>() {
            private boolean hasNext = true;
            
            @Override
            public boolean hasNext() {
                return this.hasNext;
            }
            
            @Override
            public E next() {
                if (!this.hasNext) {
                    throw new NoSuchElementException();
                }
                this.hasNext = false;
                return SingleElementSet.this.element;
            }
            
            @Override
            public void remove() {
                if (this.hasNext || SingleElementSet.this.size == 0) {
                    throw new IllegalStateException();
                }
                SingleElementSet.this.clear();
            }
        };
    }
    
    @Override
    public Object[] toArray() {
        return (this.size == 1) ? new Object[] { this.element } : new Object[0];
    }
    
    @Override
    public <T> T[] toArray(T[] a) {
        if (this.size == 0) {
            return Arrays.copyOf(a, 0);
        }
        if (a.length == 0) {
            a = Arrays.copyOf(a, 1);
        }
        a[0] = (T)this.element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }
    
    @Override
    public boolean add(final E e) {
        if (this.size != 1) {
            this.element = e;
            this.size = 1;
            return true;
        }
        if (Objects.equals(this.element, e)) {
            return false;
        }
        throw new IllegalStateException("SingleElementSet can only hold one element");
    }
    
    @Override
    public boolean remove(final Object o) {
        if (this.size == 1 && Objects.equals(this.element, o)) {
            this.element = null;
            this.size = 0;
            return true;
        }
        return false;
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        for (final Object obj : c) {
            if (!this.contains(obj)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean addAll(final Collection<? extends E> c) {
        if (c.isEmpty()) {
            return false;
        }
        if (c.size() > 1) {
            throw new IllegalStateException("Too many elements");
        }
        return this.add(c.iterator().next());
    }
    
    @Override
    public boolean retainAll(final Collection<?> c) {
        if (this.size == 1 && !c.contains(this.element)) {
            this.clear();
            return true;
        }
        return false;
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        if (this.size == 1 && c.contains(this.element)) {
            this.clear();
            return true;
        }
        return false;
    }
    
    @Override
    public void clear() {
        this.element = null;
        this.size = 0;
    }
    
    @Override
    public String toString() {
        return (this.size == 1) ? ("[" + String.valueOf(this.element)) : "[]";
    }
}
