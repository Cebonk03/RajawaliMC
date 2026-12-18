package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.Function;
import java.io.Serializable;

public class Int2ObjectFunctions$EmptyFunction<V> extends AbstractInt2ObjectFunction<V> implements Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected Int2ObjectFunctions$EmptyFunction() {
   }

   @Override
   public V get(int k) {
      return null;
   }

   @Override
   public V getOrDefault(int k, V defaultValue) {
      return defaultValue;
   }

   @Override
   public boolean containsKey(int k) {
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
      return Int2ObjectFunctions.EMPTY_FUNCTION;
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
      return Int2ObjectFunctions.EMPTY_FUNCTION;
   }
}
