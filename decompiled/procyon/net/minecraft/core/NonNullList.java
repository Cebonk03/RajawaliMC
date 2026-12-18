// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.Arrays;
import java.util.Objects;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.AbstractList;

public class NonNullList<E> extends AbstractList<E>
{
    private final List<E> list;
    private final E defaultValue;
    
    public static <E> NonNullList<E> create() {
        return new NonNullList<E>((List<E>)Lists.newArrayList(), null);
    }
    
    public static <E> NonNullList<E> createWithCapacity(final int initialCapacity) {
        return new NonNullList<E>((List<E>)Lists.newArrayListWithCapacity(initialCapacity), null);
    }
    
    public static <E> NonNullList<E> withSize(final int size, final E defaultValue) {
        Objects.requireNonNull(defaultValue);
        final Object[] objects = new Object[size];
        Arrays.fill(objects, defaultValue);
        return new NonNullList<E>(Arrays.asList((E[])objects), defaultValue);
    }
    
    @SafeVarargs
    public static <E> NonNullList<E> of(final E defaultValue, final E... elements) {
        return new NonNullList<E>(Arrays.asList(elements), defaultValue);
    }
    
    protected NonNullList(final List<E> list, final E defaultValue) {
        this.list = list;
        this.defaultValue = defaultValue;
    }
    
    @Override
    public E get(final int index) {
        return this.list.get(index);
    }
    
    @Override
    public E set(final int index, final E value) {
        Objects.requireNonNull(value);
        return this.list.set(index, value);
    }
    
    @Override
    public void add(final int index, final E value) {
        Objects.requireNonNull(value);
        this.list.add(index, value);
    }
    
    @Override
    public E remove(final int index) {
        return this.list.remove(index);
    }
    
    @Override
    public int size() {
        return this.list.size();
    }
    
    @Override
    public void clear() {
        if (this.defaultValue == null) {
            super.clear();
        }
        else {
            for (int i = 0; i < this.size(); ++i) {
                this.set(i, this.defaultValue);
            }
        }
    }
}
