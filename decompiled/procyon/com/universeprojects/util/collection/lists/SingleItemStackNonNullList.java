// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.Spliterators;
import java.util.Spliterator;
import java.util.stream.Stream;
import java.util.Iterator;
import java.lang.reflect.Array;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public final class SingleItemStackNonNullList extends NonNullList<ItemStack>
{
    private ItemStack item;
    
    public SingleItemStackNonNullList() {
        super(List.of(), ItemStack.EMPTY);
        this.item = ItemStack.EMPTY;
    }
    
    public SingleItemStackNonNullList(@NotNull final ItemStack initial) {
        super(List.of(), ItemStack.EMPTY);
        this.item = ItemStack.EMPTY;
        this.item = initial;
    }
    
    @NotNull
    @Override
    public ItemStack get(final int index) {
        return this.item;
    }
    
    @NotNull
    @Override
    public ItemStack getFirst() {
        return this.item;
    }
    
    @NotNull
    @Override
    public ItemStack set(final int index, @NotNull final ItemStack value) {
        final ItemStack prev = this.item;
        this.item = value;
        return prev;
    }
    
    @Override
    public void add(final int index, @NotNull final ItemStack value) {
        this.item = value;
    }
    
    @Override
    public ItemStack remove(final int index) {
        final ItemStack prev = this.item;
        this.item = ItemStack.EMPTY;
        return prev;
    }
    
    @Override
    public int size() {
        return 1;
    }
    
    @Override
    public void clear() {
        this.item = ItemStack.EMPTY;
    }
    
    @Override
    public Object[] toArray() {
        return new Object[] { this.item };
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        if (a.length == 0) {
            final T[] newArray = (T[])Array.newInstance(a.getClass().getComponentType(), 1);
            newArray[0] = (T)this.item;
            return newArray;
        }
        a[0] = (T)this.item;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }
    
    @NotNull
    @Override
    public Iterator<ItemStack> iterator() {
        return new Iterator<ItemStack>() {
            boolean done = false;
            
            @Override
            public boolean hasNext() {
                return !this.done;
            }
            
            @Override
            public ItemStack next() {
                this.done = true;
                return SingleItemStackNonNullList.this.item;
            }
        };
    }
    
    @Override
    public Stream<ItemStack> stream() {
        return Stream.of(this.item);
    }
    
    @Override
    public Spliterator<ItemStack> spliterator() {
        return Spliterators.spliterator(new ItemStack[] { this.item }, 0);
    }
}
