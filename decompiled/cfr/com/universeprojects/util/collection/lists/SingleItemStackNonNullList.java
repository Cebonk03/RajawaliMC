/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.lists;

import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class SingleItemStackNonNullList
extends NonNullList<ItemStack> {
    private ItemStack item = ItemStack.EMPTY;
    private static transient /* synthetic */ String RqJoLNJmsB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SingleItemStackNonNullList() {
        super(List.of(), ItemStack.EMPTY);
    }

    public SingleItemStackNonNullList(@NotNull ItemStack initial) {
        super(List.of(), ItemStack.EMPTY);
        this.item = initial;
    }

    @Override
    @NotNull
    public ItemStack get(int index) {
        return this.item;
    }

    @Override
    @NotNull
    public ItemStack getFirst() {
        return this.item;
    }

    @Override
    @NotNull
    public ItemStack set(int index, @NotNull ItemStack value) {
        ItemStack prev = this.item;
        this.item = value;
        return prev;
    }

    @Override
    public void add(int index, @NotNull ItemStack value) {
        this.item = value;
    }

    @Override
    public ItemStack remove(int index) {
        ItemStack prev = this.item;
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
    public Object @NotNull [] toArray() {
        return new Object[]{this.item};
    }

    @Override
    public <T> T @NotNull [] toArray(T[] a) {
        if (a.length == 0) {
            Object[] newArray = (Object[])Array.newInstance(a.getClass().getComponentType(), 1);
            newArray[0] = this.item;
            return newArray;
        }
        a[0] = this.item;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }

    @Override
    @NotNull
    public Iterator<ItemStack> iterator() {
        return new Iterator<ItemStack>(){
            boolean done = false;
            private static transient /* synthetic */ String WJbpSYClfw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
        return Spliterators.spliterator(new ItemStack[]{this.item}, 0);
    }
}

