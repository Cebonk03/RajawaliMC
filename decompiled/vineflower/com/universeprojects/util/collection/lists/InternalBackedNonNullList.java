package com.universeprojects.util.collection.lists;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class InternalBackedNonNullList extends NonNullList<ItemStack> {
   private final ItemStack[] array;
   private final int size;

   public InternalBackedNonNullList(int size) {
      super(List.of(), ItemStack.EMPTY);
      this.array = new ItemStack[size];
      this.size = size;

      for (int itr = 0; itr < size; itr++) {
         this.array[itr] = ItemStack.EMPTY;
      }
   }

   @NotNull
   public ItemStack get(int index) {
      return this.array[index];
   }

   @NotNull
   public ItemStack getFirst() {
      return this.array[0];
   }

   @NotNull
   public ItemStack set(int index, @NotNull ItemStack value) {
      ItemStack prev = this.array[index];
      this.array[index] = value;
      return prev;
   }

   public void add(int index, @NotNull ItemStack value) {
      this.array[index] = value;
   }

   public ItemStack remove(int index) {
      return this.array[index] = ItemStack.EMPTY;
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public void clear() {
      for (int itr = 0; itr < this.size; itr++) {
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
         return (T[])Arrays.copyOf(this.array, this.size, (Class<? extends T[]>)a.getClass());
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

         public ItemStack next() {
            return InternalBackedNonNullList.this.array[this.index++];
         }
      };
   }

   @Override
   public Stream<ItemStack> stream() {
      Builder<ItemStack> builder = Stream.builder();

      for (int itr = 0; itr < this.size; itr++) {
         builder.add(this.array[itr]);
      }

      return builder.build();
   }

   @Override
   public Spliterator<ItemStack> spliterator() {
      return new AbstractSpliterator<ItemStack>(this.size, 0) {
         int index = 0;

         @Override
         public boolean tryAdvance(Consumer<? super ItemStack> action) {
            if (this.index < InternalBackedNonNullList.this.size) {
               action.accept(InternalBackedNonNullList.this.array[this.index++]);
               return true;
            } else {
               return false;
            }
         }
      };
   }
}
