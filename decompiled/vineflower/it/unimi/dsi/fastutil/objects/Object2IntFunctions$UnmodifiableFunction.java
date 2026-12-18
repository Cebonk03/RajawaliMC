package it.unimi.dsi.fastutil.objects;

import java.io.Serializable;

public class Object2IntFunctions$UnmodifiableFunction<K> extends AbstractObject2IntFunction<K> implements Serializable {
   private static final long serialVersionUID = -7046029254386353129L;
   protected final Object2IntFunction<? extends K> function;

   protected Object2IntFunctions$UnmodifiableFunction(Object2IntFunction<? extends K> f) {
      if (f == null) {
         throw new NullPointerException();
      }

      this.function = f;
   }

   @Override
   public int size() {
      return this.function.size();
   }

   @Override
   public int defaultReturnValue() {
      return this.function.defaultReturnValue();
   }

   @Override
   public void defaultReturnValue(int defRetValue) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean containsKey(Object k) {
      return this.function.containsKey(k);
   }

   @Override
   public int put(K k, int v) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int getInt(Object k) {
      return this.function.getInt(k);
   }

   @Override
   public int getOrDefault(Object k, int defaultValue) {
      return this.function.getOrDefault(k, defaultValue);
   }

   @Override
   public int removeInt(Object k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void clear() {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public Integer put(K k, Integer v) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   @Override
   public Integer get(Object k) {
      return this.function.get(k);
   }

   @Deprecated
   @Override
   public Integer getOrDefault(Object k, Integer defaultValue) {
      return this.function.getOrDefault(k, defaultValue);
   }

   @Deprecated
   @Override
   public Integer remove(Object k) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int hashCode() {
      return this.function.hashCode();
   }

   @Override
   public boolean equals(Object o) {
      return o == this || this.function.equals(o);
   }

   @Override
   public String toString() {
      return this.function.toString();
   }
}
