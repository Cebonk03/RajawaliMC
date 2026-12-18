package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.Function;
import java.io.Serializable;

public class Long2ObjectFunctions$EmptyFunction<V> extends AbstractLong2ObjectFunction<V> implements Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected Long2ObjectFunctions$EmptyFunction() {
   }

   @Override
   public V get(long k) {
      return null;
   }

   @Override
   public V getOrDefault(long k, V defaultValue) {
      return defaultValue;
   }

   @Override
   public boolean containsKey(long k) {
      return false;
   }

   @Override
   public V defaultReturnValue() {
      return null;
   }

   @Override
   public void defaultReturnValue(V defRetValue) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int size() {
      return 0;
   }

   @Override
   public void clear() {
   }

   @Override
   public Object clone() {
      return Long2ObjectFunctions.EMPTY_FUNCTION;
   }

   @Override
   public int hashCode() {
      return 0;
   }

   @Override
   public boolean equals(Object o) {
      return !(o instanceof Function) ? false : ((Function)o).size() == 0;
   }

   @Override
   public String toString() {
      return "{}";
   }

   private Object readResolve() {
      return Long2ObjectFunctions.EMPTY_FUNCTION;
   }
}
