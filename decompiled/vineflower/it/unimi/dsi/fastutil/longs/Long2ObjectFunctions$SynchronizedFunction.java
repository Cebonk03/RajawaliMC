package it.unimi.dsi.fastutil.longs;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Long2ObjectFunctions$SynchronizedFunction<V> implements Long2ObjectFunction<V>, Serializable {
   private static final long serialVersionUID = -7046029254386353129L;
   protected final Long2ObjectFunction<V> function;
   protected final Object sync;

   protected Long2ObjectFunctions$SynchronizedFunction(Long2ObjectFunction<V> f, Object sync) {
      if (f == null) {
         throw new NullPointerException();
      }

      this.function = f;
      this.sync = sync;
   }

   protected Long2ObjectFunctions$SynchronizedFunction(Long2ObjectFunction<V> f) {
      if (f == null) {
         throw new NullPointerException();
      }

      this.function = f;
      this.sync = this;
   }

   @Override
   public V apply(long operand) {
      synchronized (this.sync) {
         return this.function.apply(operand);
      }
   }

   @Deprecated
   public V apply(Long key) {
      synchronized (this.sync) {
         return this.function.apply(key);
      }
   }

   @Override
   public int size() {
      synchronized (this.sync) {
         return this.function.size();
      }
   }

   @Override
   public V defaultReturnValue() {
      synchronized (this.sync) {
         return this.function.defaultReturnValue();
      }
   }

   @Override
   public void defaultReturnValue(V defRetValue) {
      synchronized (this.sync) {
         this.function.defaultReturnValue(defRetValue);
      }
   }

   @Override
   public boolean containsKey(long k) {
      synchronized (this.sync) {
         return this.function.containsKey(k);
      }
   }

   @Deprecated
   @Override
   public boolean containsKey(Object k) {
      synchronized (this.sync) {
         return this.function.containsKey(k);
      }
   }

   @Override
   public V put(long k, V v) {
      synchronized (this.sync) {
         return this.function.put(k, v);
      }
   }

   @Override
   public V get(long k) {
      synchronized (this.sync) {
         return this.function.get(k);
      }
   }

   @Override
   public V getOrDefault(long k, V defaultValue) {
      synchronized (this.sync) {
         return this.function.getOrDefault(k, defaultValue);
      }
   }

   @Override
   public V remove(long k) {
      synchronized (this.sync) {
         return this.function.remove(k);
      }
   }

   @Override
   public void clear() {
      synchronized (this.sync) {
         this.function.clear();
      }
   }

   @Deprecated
   @Override
   public V put(Long k, V v) {
      synchronized (this.sync) {
         return this.function.put(k, v);
      }
   }

   @Deprecated
   @Override
   public V get(Object k) {
      synchronized (this.sync) {
         return this.function.get(k);
      }
   }

   @Deprecated
   @Override
   public V getOrDefault(Object k, V defaultValue) {
      synchronized (this.sync) {
         return this.function.getOrDefault(k, defaultValue);
      }
   }

   @Deprecated
   @Override
   public V remove(Object k) {
      synchronized (this.sync) {
         return this.function.remove(k);
      }
   }

   @Override
   public int hashCode() {
      synchronized (this.sync) {
         return this.function.hashCode();
      }
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      synchronized (this.sync) {
         return this.function.equals(o);
      }
   }

   @Override
   public String toString() {
      synchronized (this.sync) {
         return this.function.toString();
      }
   }

   private void writeObject(ObjectOutputStream s) throws IOException {
      synchronized (this.sync) {
         s.defaultWriteObject();
      }
   }
}
