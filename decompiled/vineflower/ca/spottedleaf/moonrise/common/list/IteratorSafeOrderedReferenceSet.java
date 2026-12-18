package ca.spottedleaf.moonrise.common.list;

import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.NoSuchElementException;

public final class IteratorSafeOrderedReferenceSet<E> {
   public static final int ITERATOR_FLAG_SEE_ADDITIONS = 1;
   private final Reference2IntLinkedOpenHashMap<E> indexMap;
   private int firstInvalidIndex = -1;
   private E[] listElements;
   private int listSize;
   private final double maxFragFactor;
   private int iteratorCount;

   public IteratorSafeOrderedReferenceSet() {
      this(Object.class);
   }

   public IteratorSafeOrderedReferenceSet(Class<? super E> arrComponent) {
      this(16, 0.75F, 16, 0.2, arrComponent);
   }

   public IteratorSafeOrderedReferenceSet(int setCapacity, float setLoadFactor, int arrayCapacity, double maxFragFactor) {
      this(setCapacity, setLoadFactor, arrayCapacity, maxFragFactor, Object.class);
   }

   public IteratorSafeOrderedReferenceSet(int setCapacity, float setLoadFactor, int arrayCapacity, double maxFragFactor, Class<? super E> arrComponent) {
      this.indexMap = new Reference2IntLinkedOpenHashMap<>(setCapacity, setLoadFactor);
      this.indexMap.defaultReturnValue(-1);
      this.maxFragFactor = maxFragFactor;
      this.listElements = (E[])((Object[])Array.newInstance(arrComponent, arrayCapacity));
   }

   public E[] getListRaw() {
      return this.listElements;
   }

   public int getListSize() {
      return this.listSize;
   }

   private double getFragFactor() {
      return 1.0 - (double)this.indexMap.size() / this.listSize;
   }

   public int createRawIterator() {
      this.iteratorCount++;
      if (this.indexMap.isEmpty()) {
         return Integer.MAX_VALUE;
      } else {
         return this.firstInvalidIndex == 0 ? this.indexMap.getInt(this.indexMap.firstKey()) : 0;
      }
   }

   public int advanceRawIterator(int index) {
      E[] elements = this.listElements;
      int ret = index + 1;

      for (int len = this.listSize; ret < len; ret++) {
         if (elements[ret] != null) {
            return ret;
         }
      }

      return Integer.MAX_VALUE;
   }

   public void finishRawIterator() {
      if (--this.iteratorCount == 0 && this.getFragFactor() >= this.maxFragFactor) {
         this.defrag();
      }
   }

   public boolean remove(E element) {
      int index = this.indexMap.removeInt(element);
      if (index < 0) {
         return false;
      }

      if (this.firstInvalidIndex < 0 || index < this.firstInvalidIndex) {
         this.firstInvalidIndex = index;
      }

      if (this.listElements[index] != element) {
         throw new IllegalStateException();
      }

      this.listElements[index] = null;
      if (this.iteratorCount == 0 && this.getFragFactor() >= this.maxFragFactor) {
         this.defrag();
      }

      return true;
   }

   public boolean contains(E element) {
      return this.indexMap.containsKey(element);
   }

   public boolean add(E element) {
      int listSize = this.listSize;
      int previous = this.indexMap.putIfAbsent(element, listSize);
      if (previous != -1) {
         return false;
      }

      if (listSize >= this.listElements.length) {
         this.listElements = Arrays.copyOf(this.listElements, listSize * 2);
      }

      this.listElements[listSize] = element;
      this.listSize = listSize + 1;
      return true;
   }

   private void defrag() {
      if (this.firstInvalidIndex >= 0) {
         if (this.indexMap.isEmpty()) {
            Arrays.fill(this.listElements, 0, this.listSize, null);
            this.listSize = 0;
            this.firstInvalidIndex = -1;
         } else {
            E[] backingArray = this.listElements;
            int lastValidIndex;
            java.util.Iterator<Reference2IntMap.Entry<E>> iterator;
            if (this.firstInvalidIndex == 0) {
               iterator = this.indexMap.reference2IntEntrySet().fastIterator();
               lastValidIndex = 0;
            } else {
               lastValidIndex = this.firstInvalidIndex;
               final E key = backingArray[lastValidIndex - 1];
               iterator = this.indexMap.reference2IntEntrySet().fastIterator(new Reference2IntMap.Entry<E>() {
                  @Override
                  public int getIntValue() {
                     throw new UnsupportedOperationException();
                  }

                  @Override
                  public int setValue(int i) {
                     throw new UnsupportedOperationException();
                  }

                  @Override
                  public E getKey() {
                     return key;
                  }
               });
            }

            while (iterator.hasNext()) {
               Reference2IntMap.Entry<E> entry = iterator.next();
               int newIndex = lastValidIndex++;
               backingArray[newIndex] = entry.getKey();
               entry.setValue(newIndex);
            }

            Arrays.fill(backingArray, lastValidIndex, this.listSize, null);
            this.listSize = lastValidIndex;
            this.firstInvalidIndex = -1;
         }
      }
   }

   public int size() {
      return this.indexMap.size();
   }

   public IteratorSafeOrderedReferenceSet.Iterator<E> iterator() {
      return this.iterator(0);
   }

   public IteratorSafeOrderedReferenceSet.Iterator<E> iterator(int flags) {
      this.iteratorCount++;
      return new IteratorSafeOrderedReferenceSet.BaseIterator<>(this, true, (flags & 1) != 0 ? Integer.MAX_VALUE : this.listSize);
   }

   public java.util.Iterator<E> unsafeIterator() {
      return this.unsafeIterator(0);
   }

   public java.util.Iterator<E> unsafeIterator(int flags) {
      return new IteratorSafeOrderedReferenceSet.BaseIterator<>(this, false, (flags & 1) != 0 ? Integer.MAX_VALUE : this.listSize);
   }

   private static final class BaseIterator<E> implements IteratorSafeOrderedReferenceSet.Iterator<E> {
      private final IteratorSafeOrderedReferenceSet<E> set;
      private final boolean canFinish;
      private final int maxIndex;
      private int nextIndex;
      private E pendingValue;
      private boolean finished;
      private E lastReturned;

      private BaseIterator(IteratorSafeOrderedReferenceSet<E> set, boolean canFinish, int maxIndex) {
         this.set = set;
         this.canFinish = canFinish;
         this.maxIndex = maxIndex;
      }

      @Override
      public boolean hasNext() {
         if (this.finished) {
            return false;
         }

         if (this.pendingValue != null) {
            return true;
         }

         E[] elements = this.set.listElements;
         int index = this.nextIndex;

         for (int len = Math.min(this.maxIndex, this.set.listSize); index < len; index++) {
            E element = elements[index];
            if (element != null) {
               this.pendingValue = element;
               this.nextIndex = index + 1;
               return true;
            }
         }

         this.nextIndex = index;
         return false;
      }

      @Override
      public E next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         }

         E ret = this.pendingValue;
         this.pendingValue = null;
         this.lastReturned = ret;
         return ret;
      }

      @Override
      public void remove() {
         E lastReturned = this.lastReturned;
         if (lastReturned == null) {
            throw new IllegalStateException();
         }

         this.lastReturned = null;
         this.set.remove(lastReturned);
      }

      @Override
      public void finishedIterating() {
         if (!this.finished && this.canFinish) {
            this.lastReturned = null;
            this.finished = true;
            this.set.finishRawIterator();
         } else {
            throw new IllegalStateException();
         }
      }
   }

   public interface Iterator<E> extends java.util.Iterator<E> {
      void finishedIterating();
   }
}
