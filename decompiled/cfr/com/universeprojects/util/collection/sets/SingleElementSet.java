/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.sets;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public final class SingleElementSet<E>
implements Set<E> {
    private E element;
    private int size;
    private static transient /* synthetic */ String jSziujllYe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SingleElementSet() {
        this(null);
    }

    public SingleElementSet(E element) {
        if (element == null) {
            this.element = null;
            this.size = 0;
        } else {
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
    public boolean contains(Object o) {
        return this.size == 1 && (this.element == o || this.element.equals(o));
    }

    @Override
    public Iterator<E> iterator() {
        if (this.size == 0) {
            return Collections.emptyIterator();
        }
        return new Iterator<E>(){
            private boolean hasNext = true;
            private static transient /* synthetic */ String mfeJdglIAi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
        Object[] objectArray;
        if (this.size == 1) {
            Object[] objectArray2 = new Object[1];
            objectArray = objectArray2;
            objectArray2[0] = this.element;
        } else {
            objectArray = new Object[]{};
        }
        return objectArray;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (this.size == 0) {
            return Arrays.copyOf(a, 0);
        }
        if (a.length == 0) {
            a = Arrays.copyOf(a, 1);
        }
        a[0] = this.element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }

    @Override
    public boolean add(E e) {
        if (this.size == 1) {
            if (Objects.equals(this.element, e)) {
                return false;
            }
            throw new IllegalStateException("SingleElementSet can only hold one element");
        }
        this.element = e;
        this.size = 1;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (this.size == 1 && Objects.equals(this.element, o)) {
            this.element = null;
            this.size = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object obj : c) {
            if (this.contains(obj)) continue;
            return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) {
            return false;
        }
        if (c.size() > 1) {
            throw new IllegalStateException("Too many elements");
        }
        return this.add(c.iterator().next());
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (this.size == 1 && !c.contains(this.element)) {
            this.clear();
            return true;
        }
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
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

    public String toString() {
        return this.size == 1 ? "[" + String.valueOf(this.element) + "]" : "[]";
    }
}

