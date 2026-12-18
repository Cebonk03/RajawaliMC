package com.universeprojects.util.collection.sets;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public final class SingleElementSet<E> implements Set<E> {
   private E element;
   private int size;

   public SingleElementSet() {
      this(null);
   }

   public SingleElementSet(E element) {
      if (element == null) {
         this.element = null;
         this.size = 0;
      } else {
         this.element = element;
         this.size = 1;
      }
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public boolean isEmpty() {
      return this.size == 0;
   }

   @Override
   public boolean contains(Object o) {
      return this.size == 1 && (this.element == o || this.element.equals(o));
   }

   @Override
   public Iterator<E> iterator() {
      return this.size == 0 ? Collections.emptyIterator() : new Iterator<E>() {
         private boolean hasNext = true;

         @Override
         public boolean hasNext() {
            return this.hasNext;
         }

         @Override
         public E next() {
            if (!this.hasNext) {
               throw new NoSuchElementException();
            }

            this.hasNext = false;
            return SingleElementSet.this.element;
         }

         @Override
         public void remove() {
            if (!this.hasNext && SingleElementSet.this.size != 0) {
               SingleElementSet.this.clear();
            } else {
               throw new IllegalStateException();
            }
         }
      };
   }

   @Override
   public Object[] toArray() {
      return this.size == 1 ? new Object[]{this.element} : new Object[0];
   }

   @Override
   public <T> T[] toArray(T[] a) {
      if (this.size == 0) {
         return (T[])Arrays.copyOf(a, 0);
      }

      if (a.length == 0) {
         a = (T[])Arrays.copyOf(a, 1);
      }

      a[0] = (T)this.element;
      if (a.length > 1) {
         a[1] = null;
      }

      return a;
   }

   @Override
   public boolean add(E e) {
      if (this.size == 1) {
         if (Objects.equals(this.element, e)) {
            return false;
         } else {
            throw new IllegalStateException("SingleElementSet can only hold one element");
         }
      } else {
         this.element = e;
         this.size = 1;
         return true;
      }
   }

   @Override
   public boolean remove(Object o) {
      if (this.size == 1 && Objects.equals(this.element, o)) {
         this.element = null;
         this.size = 0;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      for (Object obj : c) {
         if (!this.contains(obj)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean addAll(Collection<? extends E> c) {
      if (c.isEmpty()) {
         return false;
      } else if (c.size() > 1) {
         throw new IllegalStateException("Too many elements");
      } else {
         return this.add((E)c.iterator().next());
      }
   }

   @Override
   public boolean retainAll(Collection<?> c) {
      if (this.size == 1 && !c.contains(this.element)) {
         this.clear();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean removeAll(Collection<?> c) {
      if (this.size == 1 && c.contains(this.element)) {
         this.clear();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clear() {
      this.element = null;
      this.size = 0;
   }

   @Override
   public String toString() {
      return this.size == 1 ? "[" + this.element + "]" : "[]";
   }
}
