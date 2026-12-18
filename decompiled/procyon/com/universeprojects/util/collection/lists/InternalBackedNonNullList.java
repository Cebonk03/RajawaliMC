// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.function.Consumer;
import java.util.Spliterators;
import java.util.Spliterator;
import java.util.stream.Stream;
import java.util.Iterator;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public final class InternalBackedNonNullList extends NonNullList<ItemStack>
{
    private final ItemStack[] array;
    private final int size;
    
    public InternalBackedNonNullList(final int size) {
        super(List.of(), ItemStack.EMPTY);
        this.array = new ItemStack[size];
        this.size = size;
        for (int itr = 0; itr < size; ++itr) {
            this.array[itr] = ItemStack.EMPTY;
        }
    }
    
    @NotNull
    @Override
    public ItemStack get(final int index) {
        return this.array[index];
    }
    
    @NotNull
    @Override
    public ItemStack getFirst() {
        return this.array[0];
    }
    
    @NotNull
    @Override
    public ItemStack set(final int index, @NotNull final ItemStack value) {
        final ItemStack prev = this.array[index];
        this.array[index] = value;
        return prev;
    }
    
    @Override
    public void add(final int index, @NotNull final ItemStack value) {
        this.array[index] = value;
    }
    
    @Override
    public ItemStack remove(final int index) {
        return this.array[index] = ItemStack.EMPTY;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public void clear() {
        for (int itr = 0; itr < this.size; ++itr) {
            this.array[itr] = ItemStack.EMPTY;
        }
    }
    
    @Override
    public Object[] toArray() {
        return Arrays.copyOf(this.array, this.size, (Class<? extends Object[]>)Object[].class);
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.array, this.size, (Class<? extends T[]>)a.getClass());
        }
        System.arraycopy(this.array, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }
    
    @NotNull
    @Override
    public Iterator<ItemStack> iterator() {
        return new Iterator<ItemStack>() {
            int index = 0;
            
            @Override
            public boolean hasNext() {
                return this.index < InternalBackedNonNullList.this.size;
            }
            
            @Override
            public ItemStack next() {
                return InternalBackedNonNullList.this.array[this.index++];
            }
        };
    }
    
    @Override
    public Stream<ItemStack> stream() {
        final Stream.Builder<ItemStack> builder = Stream.builder();
        for (int itr = 0; itr < this.size; ++itr) {
            builder.add(this.array[itr]);
        }
        return builder.build();
    }
    
    @Override
    public Spliterator<ItemStack> spliterator() {
        return new Spliterators.AbstractSpliterator<ItemStack>((long)this.size, 0) {
            int index = 0;
            
            @Override
            public boolean tryAdvance(final Consumer<? super ItemStack> action) {
                if (this.index < InternalBackedNonNullList.this.size) {
                    action.accept(InternalBackedNonNullList.this.array[this.index++]);
                    return true;
                }
                return false;
            }
        };
    }
}
