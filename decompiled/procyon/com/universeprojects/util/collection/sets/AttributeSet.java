// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.sets;

import java.util.NoSuchElementException;
import java.util.Collection;
import java.lang.reflect.Array;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import com.universeprojects.util.collection.maps.AttributeMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.AbstractCollection;

public final class AttributeSet extends AbstractCollection<AttributeInstance> implements Set<AttributeInstance>
{
    public final IntArraySet inner;
    public final AttributeMap map;
    
    public AttributeSet(final AttributeMap map) {
        this.map = map;
        this.inner = new IntArraySet();
    }
    
    @Override
    public boolean add(final AttributeInstance instance) {
        return this.inner.add(instance.getAttribute().attributeIndex());
    }
    
    @Override
    public boolean remove(final Object o) {
        if (o instanceof final AttributeInstance instance) {
            if (this.inner.remove(instance.getAttribute().attributeIndex())) {
                return true;
            }
        }
        return false;
    }
    
    @NotNull
    @Override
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
    public boolean contains(final Object o) {
        if (o instanceof final AttributeInstance instance) {
            return this.inner.contains(instance.getAttribute().attributeIndex());
        }
        return false;
    }
    
    @Override
    public AttributeInstance[] toArray() {
        final int[] innerClone = this.inner.toIntArray();
        final AttributeInstance[] arr = new AttributeInstance[innerClone.length];
        for (int i = 0; i < arr.length; ++i) {
            arr[i] = this.map.elements[innerClone[i]];
        }
        return arr;
    }
    
    @Override
    public <T> T[] toArray(T[] a) {
        if (a == null || (a.getClass() == AttributeInstance[].class && a.length == 0)) {
            return (T[])this.toArray();
        }
        if (a.length < this.size()) {
            a = (T[])Array.newInstance(a.getClass().getComponentType(), this.size());
        }
        System.arraycopy(this.toArray(), 0, a, 0, this.size());
        if (a.length > this.size()) {
            a[this.size()] = null;
        }
        return a;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (o instanceof Set) {
            final Set<?> s = (Set<?>)o;
            return s.size() == this.size() && this.containsAll(s);
        }
        return false;
    }
    
    private static final class CloneIterator implements Iterator<AttributeInstance>
    {
        private final int[] array;
        private int index;
        private final AttributeMap map;
        
        CloneIterator(final int[] array, final AttributeMap map) {
            this.index = 0;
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
