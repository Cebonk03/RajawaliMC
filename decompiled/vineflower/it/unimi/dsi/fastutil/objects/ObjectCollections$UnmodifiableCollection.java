package it.unimi.dsi.fastutil.objects;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

class ObjectCollections$UnmodifiableCollection<K> implements ObjectCollection<K>, Serializable {
   private static final long serialVersionUID = -7046029254386353129L;
   protected final ObjectCollection<? extends K> collection;

   protected ObjectCollections$UnmodifiableCollection(ObjectCollection<? extends K> c) {
      this.collection = Objects.requireNonNull(c);
   }

   @Override
   public boolean add(K k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean remove(Object k) {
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
   public boolean contains(Object o) {
      return this.collection.contains(o);
   }

   @Override
   public ObjectIterator<K> iterator() {
      return ObjectIterators.unmodifiable(this.collection.iterator());
   }

   @Override
   public ObjectSpliterator<K> spliterator() {
      return (ObjectSpliterator<K>)this.collection.spliterator();
   }

   @Override
   public Stream<K> stream() {
      return (Stream<K>)this.collection.stream();
   }

   @Override
   public Stream<K> parallelStream() {
      return (Stream<K>)this.collection.parallelStream();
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
   public void forEach(Consumer<? super K> action) {
      this.collection.forEach(action);
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      return this.collection.containsAll(c);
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
      throw new UnsupportedOperationException();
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
