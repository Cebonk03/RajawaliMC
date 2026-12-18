package it.unimi.dsi.fastutil.chars;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class CharCollections$EmptyCollection extends AbstractCharCollection {
   protected CharCollections$EmptyCollection() {
   }

   @Override
   public boolean contains(char k) {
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

   public CharBidirectionalIterator iterator() {
      return CharIterators.EMPTY_ITERATOR;
   }

   @Override
   public CharSpliterator spliterator() {
      return CharSpliterators.EMPTY_SPLITERATOR;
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
   public void forEach(Consumer<? super Character> action) {
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      return c.isEmpty();
   }

   @Override
   public boolean addAll(Collection<? extends Character> c) {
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
   public boolean removeIf(Predicate<? super Character> filter) {
      return false;
   }

   @Override
   public char[] toCharArray() {
      return CharArrays.EMPTY_ARRAY;
   }

   @Deprecated
   @Override
   public char[] toCharArray(char[] a) {
      return a;
   }

   @Override
   public void forEach(CharConsumer action) {
   }

   @Override
   public boolean containsAll(CharCollection c) {
      return c.isEmpty();
   }

   @Override
   public boolean addAll(CharCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeAll(CharCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean retainAll(CharCollection c) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean removeIf(CharPredicate filter) {
      return false;
   }

   @Override
   public IntIterator intIterator() {
      return IntIterators.EMPTY_ITERATOR;
   }

   @Override
   public IntSpliterator intSpliterator() {
      return IntSpliterators.EMPTY_SPLITERATOR;
   }
}
