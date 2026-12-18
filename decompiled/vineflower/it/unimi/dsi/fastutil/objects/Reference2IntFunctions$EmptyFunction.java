package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Function;
import java.io.Serializable;

public class Reference2IntFunctions$EmptyFunction<K> extends AbstractReference2IntFunction<K> implements Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected Reference2IntFunctions$EmptyFunction() {
   }

   @Override
   public int getInt(Object k) {
      return 0;
   }

   @Override
   public int getOrDefault(Object k, int defaultValue) {
      return defaultValue;
   }

   @Override
   public boolean containsKey(Object k) {
      return false;
   }

   @Override
   public int defaultReturnValue() {
      return 0;
   }

   @Override
   public void defaultReturnValue(int defRetValue) {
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
      return Reference2IntFunctions.EMPTY_FUNCTION;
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
      return Reference2IntFunctions.EMPTY_FUNCTION;
   }
}
