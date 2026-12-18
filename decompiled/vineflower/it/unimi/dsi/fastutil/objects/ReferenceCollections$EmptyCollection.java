package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class ReferenceCollections$EmptyCollection<K> extends AbstractReferenceCollection<K> {
   protected ReferenceCollections$EmptyCollection() {
   }

   @Override
   public boolean contains(Object k) {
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

   public ObjectBidirectionalIterator<K> iterator() {
      return ObjectIterators.EMPTY_ITERATOR;
   }

   @Override
   public ObjectSpliterator<K> spliterator() {
      return ObjectSpliterators.EMPTY_SPLITERATOR;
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

   @Override
   public void forEach(Consumer<? super K> action) {
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      return c.isEmpty();
   }

   @Override
   public boolean addAll(Collection<? extends K> c) {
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

   @Override
   public boolean removeIf(Predicate<? super K> filter) {
      return false;
   }
}
