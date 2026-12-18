package com.universeprojects.util.collection.lists;

import com.universeprojects.util.collection.arrays.ArraysSupport;
import com.universeprojects.util.collection.sorting.PoiRecordSorter;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import java.util.function.Consumer;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import org.jetbrains.annotations.NotNull;

public final class PoiRecordList extends AbstractCollection<PoiRecord> implements RandomAccess {
   private static final int DEFAULT_CAPACITY = 16;
   private PoiRecord[] elementData;
   private int size;

   public PoiRecordList(int initialCapacity) {
      this.elementData = new PoiRecord[initialCapacity];
   }

   public PoiRecordList() {
      this(16);
   }

   @NotNull
   @Override
   public Iterator<PoiRecord> iterator() {
      return new PoiRecordList.Itr();
   }

   public boolean add(PoiRecord record) {
      if (this.size == this.elementData.length) {
         this.grow();
      }

      this.elementData[this.size++] = record;
      return true;
   }

   @Override
   public boolean addAll(Collection<? extends PoiRecord> c) {
      Object[] a = c.toArray();
      int numNew = a.length;
      if (numNew == 0) {
         return false;
      }

      Object[] elementData = this.elementData;
      int var10001 = this.elementData.length;
      int s = this.size;
      if (numNew > var10001 - this.size) {
         elementData = this.grow(s + numNew);
      }

      System.arraycopy(a, 0, elementData, s, numNew);
      this.size = s + numNew;
      return true;
   }

   public PoiRecord remove(int index) {
      PoiRecord[] es = this.elementData;
      PoiRecord oldValue = es[index];
      int newSize;
      if ((newSize = this.size - 1) > index) {
         System.arraycopy(es, index + 1, es, index, newSize - index);
      }

      es[this.size = newSize] = null;
      return oldValue;
   }

   @Override
   public int size() {
      return this.size;
   }

   public PoiRecord get(int index) {
      return this.elementData[index];
   }

   @Override
   public void clear() {
      Object[] es = this.elementData;
      int to = this.size;

      for (int i = this.size = 0; i < to; i++) {
         es[i] = null;
      }
   }

   public PoiRecord @NotNull [] toArray() {
      return Arrays.copyOf(this.elementData, this.size);
   }

   @Override
   public <T> T @NotNull [] toArray(T[] a) {
      if (a.length < this.size) {
         return (T[])Arrays.copyOf(this.elementData, this.size, (Class<? extends T[]>)a.getClass());
      }

      System.arraycopy(this.elementData, 0, a, 0, this.size);
      if (a.length > this.size) {
         a[this.size] = null;
      }

      return a;
   }

   public void sort() {
      PoiRecordSorter.sort(this.elementData, 0, this.size, null, 0, 0);
   }

   private PoiRecord[] grow() {
      return this.grow(this.size + 1);
   }

   private PoiRecord[] grow(int minCapacity) {
      int oldCapacity = this.elementData.length;
      int newCapacity = ArraysSupport.newLength(oldCapacity, minCapacity - oldCapacity, oldCapacity >> 1);
      return this.elementData = Arrays.copyOf(this.elementData, newCapacity);
   }

   public void ensureCapacity(int minCapacity) {
      if (minCapacity > this.elementData.length && minCapacity > 16) {
         this.grow(minCapacity);
      }
   }

   private class Itr implements Iterator<PoiRecord> {
      int cursor;
      int lastRet = -1;

      Itr() {
      }

      @Override
      public boolean hasNext() {
         return this.cursor != PoiRecordList.this.size;
      }

      public PoiRecord next() {
         int i = this.cursor;
         if (i >= PoiRecordList.this.size) {
            throw new NoSuchElementException();
         }

         PoiRecord[] elementData = PoiRecordList.this.elementData;
         if (i >= elementData.length) {
            throw new ConcurrentModificationException();
         }

         this.cursor = i + 1;
         return elementData[this.lastRet = i];
      }

      @Override
      public void remove() {
         if (this.lastRet < 0) {
            throw new IllegalStateException();
         }

         try {
            PoiRecordList.this.remove(this.lastRet);
            this.cursor = this.lastRet;
            this.lastRet = -1;
         } catch (IndexOutOfBoundsException ex) {
            throw new ConcurrentModificationException();
         }
      }

      @Override
      public void forEachRemaining(Consumer<? super PoiRecord> action) {
         int size = PoiRecordList.this.size;
         int i = this.cursor;
         if (i < size) {
            PoiRecord[] es = PoiRecordList.this.elementData;
            if (i >= es.length) {
               throw new ConcurrentModificationException();
            }

            while (i < size) {
               action.accept(es[i]);
               i++;
            }

            this.cursor = i;
            this.lastRet = i - 1;
         }
      }
   }
}
