/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.sets;

import com.universeprojects.util.collection.maps.AttributeMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import java.lang.reflect.Array;
import java.util.AbstractCollection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.jetbrains.annotations.NotNull;

public final class AttributeSet
extends AbstractCollection<AttributeInstance>
implements Set<AttributeInstance> {
    public final IntArraySet inner;
    public final AttributeMap map;
    private static transient /* synthetic */ String rYTNVivlkV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AttributeSet(AttributeMap map) {
        this.map = map;
        this.inner = new IntArraySet();
    }

    @Override
    public boolean add(AttributeInstance instance) {
        return this.inner.add(instance.getAttribute().attributeIndex());
    }

    @Override
    public boolean remove(Object o) {
        AttributeInstance instance;
        return o instanceof AttributeInstance && this.inner.remove((instance = (AttributeInstance)o).getAttribute().attributeIndex());
    }

    @Override
    @NotNull
    public Iterator<AttributeInstance> iterator() {
        return new CloneIterator(this.inner.toIntArray(), this.map);
    }

    @Override
    public int size() {
        return this.inner.size();
    }

    @Override
    public boolean isEmpty() {
        return this.inner.isEmpty();
    }

    @Override
    public void clear() {
        this.inner.clear();
    }

    @Override
    public boolean contains(Object o) {
        if (o instanceof AttributeInstance) {
            AttributeInstance instance = (AttributeInstance)o;
            return this.inner.contains(instance.getAttribute().attributeIndex());
        }
        return false;
    }

    public AttributeInstance @NotNull [] toArray() {
        int[] innerClone = this.inner.toIntArray();
        AttributeInstance[] arr = new AttributeInstance[innerClone.length];
        for (int i = 0; i < arr.length; ++i) {
            arr[i] = this.map.elements[innerClone[i]];
        }
        return arr;
    }

    @Override
    public <T> T @NotNull [] toArray(T[] a) {
        if (a == null || a.getClass() == AttributeInstance[].class && a.length == 0) {
            return this.toArray();
        }
        if (a.length < this.size()) {
            a = (Object[])Array.newInstance(a.getClass().getComponentType(), this.size());
        }
        System.arraycopy(this.toArray(), 0, a, 0, this.size());
        if (a.length > this.size()) {
            a[this.size()] = null;
        }
        return a;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Set)) {
            return false;
        }
        Set s = (Set)o;
        if (s.size() != this.size()) {
            return false;
        }
        return this.containsAll(s);
    }

    private static final class CloneIterator
    implements Iterator<AttributeInstance> {
        private final int[] array;
        private int index = 0;
        private final AttributeMap map;
        private static transient /* synthetic */ String yoGWwfnfeK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        CloneIterator(int[] array, AttributeMap map) {
            this.array = array;
            this.map = map;
        }

        @Override
        public boolean hasNext() {
            return this.index < this.array.length;
        }

        @Override
        public AttributeInstance next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            return this.map.elements[this.array[this.index++]];
        }
    }
}

