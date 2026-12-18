package it.unimi.dsi.fastutil.ints;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

class IntCollections$UnmodifiableCollection implements IntCollection, Serializable {
   private static final long serialVersionUID = -7046029254386353129L;
   protected final IntCollection collection;

   protected IntCollections$UnmodifiableCollection(IntCollection c) {
      this.collection = Objects.requireNonNull(c);
   }

   @Override
   public boolean add(int k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean rem(int k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int size() {
      return this.collection.size();
   }

   @Override
   public boolean isEmpty() {
      return this.collection.isEmpty();
   }

   @Override
   public boolean contains(int o) {
      return this.collection.contains(o);
   }

   @Override
   public IntIterator iterator() {
      return IntIterators.unmodifiable(this.collection.iterator());
   }

   @Override
   public IntSpliterator spliterator() {
      return this.collection.spliterator();
   }

   @Deprecated
   @Override
   public Stream<Integer> stream() {
      return this.collection.stream();
   }

   @Deprecated
   @Override
   public Stream<Integer> parallelStream() {
      return this.collection.parallelStream();
   }

   @Override
   public void clear() {
      throw new UnsupportedOperationException();
   }

   @Override
   public <T> T[] toArray(T[] a) {
      return (T[])this.collection.toArray(a);
   }

   @Override
   public Object[] toArray() {
      return this.collection.toArray();
   }

   @Override
   public void forEach(IntConsumer action) {
      this.collection.forEach(action);
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      return this.collection.containsAll(c);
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

   @Override
   public boolean removeIf(IntPredicate filter) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public boolean add(Integer k) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public boolean contains(Object k) {
      return this.collection.contains(k);
   }

   @Deprecated
   @Override
   public boolean remove(Object k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int[] toIntArray() {
      return this.collection.toIntArray();
   }

   @Deprecated
   @Override
   public int[] toIntArray(int[] a) {
      return this.toArray(a);
   }

   @Override
   public int[] toArray(int[] a) {
      return this.collection.toArray(a);
   }

   @Override
   public boolean containsAll(IntCollection c) {
      return this.collection.containsAll(c);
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
   public IntIterator intIterator() {
      return this.collection.intIterator();
   }

   @Override
   public IntSpliterator intSpliterator() {
      return this.collection.intSpliterator();
   }

   @Override
   public IntStream intStream() {
      return this.collection.intStream();
   }

   @Override
   public IntStream intParallelStream() {
      return this.collection.intParallelStream();
   }

   @Override
   public String toString() {
      return this.collection.toString();
   }

   @Override
   public int hashCode() {
      return this.collection.hashCode();
   }

   @Override
   public boolean equals(Object o) {
      return o == this ? true : this.collection.equals(o);
   }
}
