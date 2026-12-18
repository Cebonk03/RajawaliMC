/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.lists;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class ArrayBackedNonNullList
extends NonNullList<ItemStack> {
    private final ItemStack[] array;
    private final int size;
    private static transient /* synthetic */ String RnQHENliqR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ArrayBackedNonNullList(ItemStack[] array, int size) {
        super(List.of(), ItemStack.EMPTY);
        this.array = array;
        this.size = size;
    }

    @Override
    @NotNull
    public ItemStack get(int index) {
        return this.array[index];
    }

    @Override
    @NotNull
    public ItemStack getFirst() {
        return this.array[0];
    }

    @Override
    @NotNull
    public ItemStack set(int index, @NotNull ItemStack value) {
        ItemStack prev = this.array[index];
        this.array[index] = value;
        return prev;
    }

    @Override
    public void add(int index, @NotNull ItemStack value) {
        this.array[index] = value;
    }

    @Override
    public ItemStack remove(int index) {
        this.array[index] = ItemStack.EMPTY;
        return this.array[index];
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
    public Object @NotNull [] toArray() {
        return Arrays.copyOf(this.array, this.size, Object[].class);
    }

    @Override
    public <T> T @NotNull [] toArray(T[] a) {
        if (a.length < this.size) {
            return Arrays.copyOf(this.array, this.size, a.getClass());
        }
        System.arraycopy(this.array, 0, a, 0, this.size);
        if (a.length > this.size) {
            a[this.size] = null;
        }
        return a;
    }

    @Override
    @NotNull
    public Iterator<ItemStack> iterator() {
        return new Iterator<ItemStack>(){
            int index = 0;
            private static transient /* synthetic */ String tfiTgUhbiw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public boolean hasNext() {
                return this.index < ArrayBackedNonNullList.this.size;
            }

            @Override
            public ItemStack next() {
                return ArrayBackedNonNullList.this.array[this.index++];
            }
        };
    }

    @Override
    public Stream<ItemStack> stream() {
        Stream.Builder<ItemStack> builder = Stream.builder();
        for (int itr = 0; itr < this.size; ++itr) {
            builder.add(this.array[itr]);
        }
        return builder.build();
    }

    @Override
    public Spliterator<ItemStack> spliterator() {
        return new Spliterators.AbstractSpliterator<ItemStack>((long)this.size, 0){
            int index;
            private static transient /* synthetic */ String rgkaYvSREd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            {
                this.index = 0;
            }

            @Override
            public boolean tryAdvance(Consumer<? super ItemStack> action) {
                if (this.index < ArrayBackedNonNullList.this.size) {
                    action.accept(ArrayBackedNonNullList.this.array[this.index++]);
                    return true;
                }
                return false;
            }
        };
    }
}

