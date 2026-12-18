package com.google.common.collect;

import com.google.common.annotations.GwtCompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

@GwtCompatible
public final class LinkedHashMultimap<K, V> extends AbstractSetMultimap<K, V> {
   private static final int DEFAULT_KEY_CAPACITY = 16;
   private static final int DEFAULT_VALUE_SET_CAPACITY = 2;
   @VisibleForTesting
   static final double VALUE_SET_LOAD_FACTOR = 1.0;
   @VisibleForTesting
   transient int valueSetCapacity;
   private transient LinkedHashMultimap.MultimapIterationChain<K, V> multimapIterationChain = new LinkedHashMultimap.MultimapIterationChain<>();
   @GwtIncompatible
   @J2ktIncompatible
   private static final long serialVersionUID = 1L;

   public static <K, V> LinkedHashMultimap<K, V> create() {
      return new LinkedHashMultimap<>(16, 2);
   }

   public static <K, V> LinkedHashMultimap<K, V> create(int expectedKeys, int expectedValuesPerKey) {
      return new LinkedHashMultimap<>(Maps.capacity(expectedKeys), Maps.capacity(expectedValuesPerKey));
   }

   public static <K, V> LinkedHashMultimap<K, V> create(Multimap<? extends K, ? extends V> multimap) {
      LinkedHashMultimap<K, V> result = create(multimap.keySet().size(), 2);
      result.putAll(multimap);
      return result;
   }

   private LinkedHashMultimap(int keyCapacity, int valueSetCapacity) {
      super(Platform.newLinkedHashMapWithExpectedSize(keyCapacity));
      CollectPreconditions.checkNonnegative(valueSetCapacity, "expectedValuesPerKey");
      this.valueSetCapacity = valueSetCapacity;
   }

   @Override
   Set<V> createCollection() {
      return Platform.newLinkedHashSetWithExpectedSize(this.valueSetCapacity);
   }

   @Override
   Collection<V> createCollection(@ParametricNullness K key) {
      return new LinkedHashMultimap.ValueSet(key, this.valueSetCapacity);
   }

   @CanIgnoreReturnValue
   @Override
   public Set<V> replaceValues(@ParametricNullness K key, Iterable<? extends V> values) {
      return super.replaceValues(key, values);
   }

   @Override
   public Set<Entry<K, V>> entries() {
      return super.entries();
   }

   @Override
   public Set<K> keySet() {
      return super.keySet();
   }

   @Override
   public Collection<V> values() {
      return super.values();
   }

   @Override
   Iterator<Entry<K, V>> entryIterator() {
      return new Iterator<Entry<K, V>>() {
         LinkedHashMultimap.@Nullable ValueEntry<K, V> nextEntry = LinkedHashMultimap.this.multimapIterationChain.firstEntry;
         LinkedHashMultimap.@Nullable ValueEntry<K, V> toRemove;

         @Override
         public boolean hasNext() {
            return this.nextEntry != null;
         }

         public Entry<K, V> next() {
            LinkedHashMultimap.ValueEntry<K, V> entry = this.nextEntry;
            if (entry == null) {
               throw new NoSuchElementException();
            }

            this.toRemove = entry;
            this.nextEntry = entry.successorInMultimap;
            return entry;
         }

         @Override
         public void remove() {
            Preconditions.checkState(this.toRemove != null, "no calls to next() since the last call to remove()");
            LinkedHashMultimap.this.remove(this.toRemove.getKey(), this.toRemove.getValue());
            this.toRemove = null;
         }
      };
   }

   @Override
   Spliterator<Entry<K, V>> entrySpliterator() {
      return Spliterators.spliterator(this.entries(), 17);
   }

   @Override
   Iterator<V> valueIterator() {
      return Maps.valueIterator(this.entryIterator());
   }

   @Override
   Spliterator<V> valueSpliterator() {
      return CollectSpliterators.map(this.entrySpliterator(), Entry::getValue);
   }

   @GwtIncompatible
   @J2ktIncompatible
   private void writeObject(ObjectOutputStream stream) throws IOException {
      stream.defaultWriteObject();
      stream.writeInt(this.keySet().size());

      for (K key : this.keySet()) {
         stream.writeObject(key);
      }

      stream.writeInt(this.size());

      for (Entry<K, V> entry : this.entries()) {
         stream.writeObject(entry.getKey());
         stream.writeObject(entry.getValue());
      }
   }

   @GwtIncompatible
   @J2ktIncompatible
   private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
      stream.defaultReadObject();
      this.multimapIterationChain = new LinkedHashMultimap.MultimapIterationChain<>();
      this.valueSetCapacity = 2;
      int distinctKeys = stream.readInt();
      Map<K, Collection<V>> map = Platform.newLinkedHashMapWithExpectedSize(12);

      for (int i = 0; i < distinctKeys; i++) {
         K key = (K)stream.readObject();
         map.put(key, this.createCollection(key));
      }

      int entries = stream.readInt();

      for (int i = 0; i < entries; i++) {
         K key = (K)stream.readObject();
         V value = (V)stream.readObject();
         Objects.requireNonNull(map.get(key)).add(value);
      }

      this.setMap(map);
   }

   private static final class MultimapIterationChain<K, V> {
      LinkedHashMultimap.@Nullable ValueEntry<K, V> firstEntry;
      LinkedHashMultimap.@Nullable ValueEntry<K, V> lastEntry;

      private MultimapIterationChain() {
      }

      void succeeds(LinkedHashMultimap.@Nullable ValueEntry<K, V> pred, LinkedHashMultimap.@Nullable ValueEntry<K, V> succ) {
         if (pred == null) {
            this.firstEntry = succ;
         } else {
            pred.successorInMultimap = succ;
         }

         if (succ == null) {
            this.lastEntry = pred;
         } else {
            succ.predecessorInMultimap = pred;
         }
      }

      void delete(LinkedHashMultimap.ValueEntry<K, V> entry) {
         this.succeeds(entry.predecessorInMultimap, entry.successorInMultimap);
      }

      void append(LinkedHashMultimap.ValueEntry<K, V> newEntry) {
         this.succeeds(this.lastEntry, newEntry);
         this.lastEntry = newEntry;
      }
   }

   @VisibleForTesting
   static final class ValueEntry<K, V> extends SimpleImmutableEntry<K, V> {
      final int smearedValueHash;
      LinkedHashMultimap.@Nullable ValueEntry<K, V> nextInValueBucket;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> predecessorInValueSet;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> successorInValueSet;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> predecessorInMultimap;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> successorInMultimap;

      ValueEntry(@ParametricNullness K key, @ParametricNullness V value, int smearedValueHash, LinkedHashMultimap.@Nullable ValueEntry<K, V> nextInValueBucket) {
         super(key, value);
         this.smearedValueHash = smearedValueHash;
         this.nextInValueBucket = nextInValueBucket;
      }

      boolean matchesValue(@Nullable Object v, int smearedVHash) {
         return this.smearedValueHash == smearedVHash && Objects.equals(this.getValue(), v);
      }
   }

   @VisibleForTesting
   final class ValueSet extends Sets.ImprovedAbstractSet<V> {
      @ParametricNullness
      private final Object key;
      @VisibleForTesting
      LinkedHashMultimap.@Nullable ValueEntry<K, V>[] hashTable;
      private int size = 0;
      private int modCount = 0;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> firstEntry;
      private LinkedHashMultimap.@Nullable ValueEntry<K, V> lastEntry;

      ValueSet(@ParametricNullness K key, int expectedValues) {
         this.key = key;
         int tableSize = Hashing.closedTableSize(expectedValues, 1.0);
         LinkedHashMultimap.ValueEntry<K, V>[] hashTable = new LinkedHashMultimap.ValueEntry[tableSize];
         this.hashTable = hashTable;
      }

      private void succeedsInValueSet(LinkedHashMultimap.@Nullable ValueEntry<K, V> pred, LinkedHashMultimap.@Nullable ValueEntry<K, V> succ) {
         if (pred == null) {
            this.firstEntry = succ;
         } else {
            pred.successorInValueSet = succ;
         }

         if (succ == null) {
            this.lastEntry = pred;
         } else {
            succ.predecessorInValueSet = pred;
         }
      }

      private void deleteFromValueSet(LinkedHashMultimap.ValueEntry<K, V> entry) {
         this.succeedsInValueSet(entry.predecessorInValueSet, entry.successorInValueSet);
      }

      private void appendToValueSet(LinkedHashMultimap.ValueEntry<K, V> newEntry) {
         this.succeedsInValueSet(this.lastEntry, newEntry);
         this.lastEntry = newEntry;
      }

      private int mask() {
         return this.hashTable.length - 1;
      }

      @Override
      public Iterator<V> iterator() {
         return new Iterator<V>() {
            LinkedHashMultimap.@Nullable ValueEntry<K, V> nextEntry = ValueSet.this.firstEntry;
            LinkedHashMultimap.@Nullable ValueEntry<K, V> toRemove;
            int expectedModCount = ValueSet.this.modCount;

            private void checkForComodification() {
               if (ValueSet.this.modCount != this.expectedModCount) {
                  throw new ConcurrentModificationException();
               }
            }

            @Override
            public boolean hasNext() {
               this.checkForComodification();
               return this.nextEntry != null;
            }

            @ParametricNullness
            @Override
            public V next() {
               this.checkForComodification();
               LinkedHashMultimap.ValueEntry<K, V> entry = this.nextEntry;
               if (entry == null) {
                  throw new NoSuchElementException();
               }

               V result = entry.getValue();
               this.toRemove = entry;
               this.nextEntry = entry.successorInValueSet;
               return result;
            }

            @Override
            public void remove() {
               this.checkForComodification();
               Preconditions.checkState(this.toRemove != null, "no calls to next() since the last call to remove()");
               ValueSet.this.remove(this.toRemove.getValue());
               this.expectedModCount = ValueSet.this.modCount;
               this.toRemove = null;
            }
         };
      }

      @Override
      public void forEach(Consumer<? super V> action) {
         Preconditions.checkNotNull(action);

         for (LinkedHashMultimap.ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = entry.successorInValueSet) {
            action.accept(entry.getValue());
         }
      }

      @Override
      public int size() {
         return this.size;
      }

      @Override
      public boolean contains(@Nullable Object o) {
         int smearedHash = Hashing.smearedHash(o);

         for (LinkedHashMultimap.ValueEntry<K, V> entry = this.hashTable[smearedHash & this.mask()]; entry != null; entry = entry.nextInValueBucket) {
            if (entry.matchesValue(o, smearedHash)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public boolean add(@ParametricNullness V value) {
         int smearedHash = Hashing.smearedHash(value);
         int bucket = smearedHash & this.mask();
         LinkedHashMultimap.ValueEntry<K, V> rowHead = this.hashTable[bucket];

         for (LinkedHashMultimap.ValueEntry<K, V> entry = rowHead; entry != null; entry = entry.nextInValueBucket) {
            if (entry.matchesValue(value, smearedHash)) {
               return false;
            }
         }

         LinkedHashMultimap.ValueEntry<K, V> newEntry = new LinkedHashMultimap.ValueEntry<>((K)this.key, value, smearedHash, rowHead);
         this.appendToValueSet(newEntry);
         LinkedHashMultimap.this.multimapIterationChain.append(newEntry);
         this.hashTable[bucket] = newEntry;
         this.size++;
         this.modCount++;
         this.rehashIfNecessary();
         return true;
      }

      private void rehashIfNecessary() {
         if (Hashing.needsResizing(this.size, this.hashTable.length, 1.0)) {
            LinkedHashMultimap.ValueEntry<K, V>[] hashTable = new LinkedHashMultimap.ValueEntry[this.hashTable.length * 2];
            this.hashTable = hashTable;
            int mask = hashTable.length - 1;

            for (LinkedHashMultimap.ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = entry.successorInValueSet) {
               int bucket = entry.smearedValueHash & mask;
               entry.nextInValueBucket = hashTable[bucket];
               hashTable[bucket] = entry;
            }
         }
      }

      @CanIgnoreReturnValue
      @Override
      public boolean remove(@Nullable Object o) {
         int smearedHash = Hashing.smearedHash(o);
         int bucket = smearedHash & this.mask();
         LinkedHashMultimap.ValueEntry<K, V> prev = null;

         for (LinkedHashMultimap.ValueEntry<K, V> entry = this.hashTable[bucket]; entry != null; entry = entry.nextInValueBucket) {
            if (entry.matchesValue(o, smearedHash)) {
               if (prev == null) {
                  this.hashTable[bucket] = entry.nextInValueBucket;
               } else {
                  prev.nextInValueBucket = entry.nextInValueBucket;
               }

               this.deleteFromValueSet(entry);
               LinkedHashMultimap.this.multimapIterationChain.delete(entry);
               this.size--;
               this.modCount++;
               return true;
            }

            prev = entry;
         }

         return false;
      }

      @Override
      public void clear() {
         Arrays.fill(this.hashTable, null);
         this.size = 0;

         for (LinkedHashMultimap.ValueEntry<K, V> entry = this.firstEntry; entry != null; entry = entry.successorInValueSet) {
            LinkedHashMultimap.this.multimapIterationChain.delete(entry);
         }

         this.firstEntry = null;
         this.lastEntry = null;
         this.modCount++;
      }
   }
}
