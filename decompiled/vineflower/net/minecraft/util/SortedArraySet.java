package net.minecraft.util;

import ca.spottedleaf.moonrise.patches.chunk_system.util.ChunkSystemSortedArraySet;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

public class SortedArraySet<T> extends AbstractSet<T> implements ChunkSystemSortedArraySet<T> {
   private static final int DEFAULT_INITIAL_CAPACITY = 10;
   private final Comparator<T> comparator;
   T[] contents;
   int size;

   @Override
   public final boolean removeIf(Predicate<? super T> filter) {
      int i = 0;
      int len = this.size;
      T[] backingArray = this.contents;

      while (i < len) {
         if (filter.test(backingArray[i++])) {
            int lastIndex = i - 1;

            while (i < len) {
               T curr = backingArray[i];
               if (!filter.test(curr)) {
                  backingArray[lastIndex++] = curr;
               }

               i++;
            }

            Arrays.fill(backingArray, lastIndex, len, null);
            this.size = lastIndex;
            return true;
         }
      }

      return false;
   }

   @Override
   public final T moonrise$replace(T object) {
      int index = this.findIndex(object);
      if (index >= 0) {
         T old = this.contents[index];
         this.contents[index] = object;
         return old;
      } else {
         this.addInternal(object, getInsertionPosition(index));
         return object;
      }
   }

   @Override
   public final T moonrise$removeAndGet(T object) {
      int i = this.findIndex(object);
      if (i >= 0) {
         T ret = this.contents[i];
         this.removeInternal(i);
         return ret;
      } else {
         return null;
      }
   }

   @Override
   public final SortedArraySet<T> moonrise$copy() {
      SortedArraySet<T> ret = create(this.comparator, 0);
      ret.size = this.size;
      ret.contents = (T[])Arrays.copyOf(this.contents, this.size);
      return ret;
   }

   @Override
   public Object[] moonrise$copyBackingArray() {
      return (Object[])this.contents.clone();
   }

   private SortedArraySet(int initialCapacity, Comparator<T> comparator) {
      this.comparator = comparator;
      if (initialCapacity < 0) {
         throw new IllegalArgumentException("Initial capacity (" + initialCapacity + ") is negative");
      }

      this.contents = (T[])castRawArray(new Object[initialCapacity]);
   }

   public static <T extends Comparable<T>> SortedArraySet<T> create() {
      return create(10);
   }

   public static <T extends Comparable<T>> SortedArraySet<T> create(int initialCapacity) {
      return new SortedArraySet<>(initialCapacity, Comparator.naturalOrder());
   }

   public static <T> SortedArraySet<T> create(Comparator<T> comparator) {
      return create(comparator, 10);
   }

   public static <T> SortedArraySet<T> create(Comparator<T> comparator, int initialCapacity) {
      return new SortedArraySet<>(initialCapacity, comparator);
   }

   private static <T> T[] castRawArray(Object[] array) {
      return (T[])array;
   }

   private int findIndex(T object) {
      return Arrays.binarySearch(this.contents, 0, this.size, object, this.comparator);
   }

   private static int getInsertionPosition(int index) {
      return -index - 1;
   }

   @Override
   public boolean add(T element) {
      int i = this.findIndex(element);
      if (i >= 0) {
         return false;
      }

      int insertionPosition = getInsertionPosition(i);
      this.addInternal(element, insertionPosition);
      return true;
   }

   private void grow(int size) {
      if (size > this.contents.length) {
         if (this.contents != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
            size = Util.growByHalf(this.contents.length, size);
         } else if (size < 10) {
            size = 10;
         }

         Object[] objects = new Object[size];
         System.arraycopy(this.contents, 0, objects, 0, this.size);
         this.contents = (T[])castRawArray(objects);
      }
   }

   private void addInternal(T element, int index) {
      this.grow(this.size + 1);
      if (index != this.size) {
         System.arraycopy(this.contents, index, this.contents, index + 1, this.size - index);
      }

      this.contents[index] = element;
      this.size++;
   }

   void removeInternal(int index) {
      this.size--;
      if (index != this.size) {
         System.arraycopy(this.contents, index + 1, this.contents, index, this.size - index);
      }

      this.contents[this.size] = null;
   }

   private T getInternal(int index) {
      return this.contents[index];
   }

   public T addOrGet(T element) {
      int i = this.findIndex(element);
      if (i >= 0) {
         return this.getInternal(i);
      }

      this.addInternal(element, getInsertionPosition(i));
      return element;
   }

   @Override
   public boolean remove(Object element) {
      int i = this.findIndex((T)element);
      if (i >= 0) {
         this.removeInternal(i);
         return true;
      } else {
         return false;
      }
   }

   public @Nullable T get(T element) {
      int i = this.findIndex(element);
      return i >= 0 ? this.getInternal(i) : null;
   }

   public T first() {
      return this.getInternal(0);
   }

   public T last() {
      return this.getInternal(this.size - 1);
   }

   @Override
   public boolean contains(Object element) {
      int i = this.findIndex((T)element);
      return i >= 0;
   }

   @Override
   public Iterator<T> iterator() {
      return new SortedArraySet.ArrayIterator();
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public Object[] toArray() {
      return Arrays.copyOf(this.contents, this.size, Object[].class);
   }

   @Override
   public <U> U[] toArray(U[] output) {
      if (output.length < this.size) {
         return (U[])Arrays.copyOf(this.contents, this.size, (Class<? extends T[]>)output.getClass());
      }

      System.arraycopy(this.contents, 0, output, 0, this.size);
      if (output.length > this.size) {
         output[this.size] = null;
      }

      return output;
   }

   @Override
   public void clear() {
      Arrays.fill(this.contents, 0, this.size, null);
      this.size = 0;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else {
         return other instanceof SortedArraySet<?> set && this.comparator.equals(set.comparator)
            ? this.size == set.size && Arrays.equals(this.contents, set.contents)
            : super.equals(other);
      }
   }

   class ArrayIterator implements Iterator<T> {
      private int index;
      private int last = -1;

      @Override
      public boolean hasNext() {
         return this.index < SortedArraySet.this.size;
      }

      @Override
      public T next() {
         if (this.index >= SortedArraySet.this.size) {
            throw new NoSuchElementException();
         }

         this.last = this.index++;
         return SortedArraySet.this.contents[this.last];
      }

      @Override
      public void remove() {
         if (this.last == -1) {
            throw new IllegalStateException();
         }

         SortedArraySet.this.removeInternal(this.last);
         this.index--;
         this.last = -1;
      }
   }
}
