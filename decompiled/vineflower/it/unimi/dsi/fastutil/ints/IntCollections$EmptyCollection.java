package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

public abstract class IntCollections$EmptyCollection extends AbstractIntCollection {
   protected IntCollections$EmptyCollection() {
   }

   @Override
   public boolean contains(int k) {
      return false;
   }

   @Override
   public Object[] toArray() {
      return ObjectArrays.EMPTY_ARRAY;
   }

   @Override
   public <T> T[] toArray(T[] array) {
      if (array.length > 0) {
         array[0] = null;
      }

      return array;
   }

   public IntBidirectionalIterator iterator() {
      return IntIterators.EMPTY_ITERATOR;
   }

   @Override
   public IntSpliterator spliterator() {
      return IntSpliterators.EMPTY_SPLITERATOR;
   }

   @Override
   public int size() {
      return 0;
   }

   @Override
   public void clear() {
   }

   @Override
   public int hashCode() {
      return 0;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else {
         return !(o instanceof Collection) ? false : ((Collection)o).isEmpty();
      }
   }

   @Deprecated
   @Override
   public void forEach(Consumer<? super Integer> action) {
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      return c.isEmpty();
   }

   @Override
   public boolean addAll(Collection<? extends Integer> c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeAll(Collection<?> c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean retainAll(Collection<?> c) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public boolean removeIf(Predicate<? super Integer> filter) {
      return false;
   }

   @Override
   public int[] toIntArray() {
      return IntArrays.EMPTY_ARRAY;
   }

   @Deprecated
   @Override
   public int[] toIntArray(int[] a) {
      return a;
   }

   @Override
   public void forEach(IntConsumer action) {
   }

   @Override
   public boolean containsAll(IntCollection c) {
      return c.isEmpty();
   }

   @Override
   public boolean addAll(IntCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeAll(IntCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean retainAll(IntCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeIf(IntPredicate filter) {
      return false;
   }
}
