package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Function;
import java.io.Serializable;

public class Object2BooleanFunctions$EmptyFunction<K> extends AbstractObject2BooleanFunction<K> implements Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected Object2BooleanFunctions$EmptyFunction() {
   }

   @Override
   public boolean getBoolean(Object k) {
      return false;
   }

   @Override
   public boolean getOrDefault(Object k, boolean defaultValue) {
      return defaultValue;
   }

   @Override
   public boolean containsKey(Object k) {
      return false;
   }

   @Override
   public boolean defaultReturnValue() {
      return false;
   }

   @Override
   public void defaultReturnValue(boolean defRetValue) {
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
      return Object2BooleanFunctions.EMPTY_FUNCTION;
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
      return Object2BooleanFunctions.EMPTY_FUNCTION;
   }
}
