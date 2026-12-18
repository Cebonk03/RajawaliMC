package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.Function;
import java.io.Serializable;

public class Long2LongFunctions$EmptyFunction extends AbstractLong2LongFunction implements Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected Long2LongFunctions$EmptyFunction() {
   }

   @Override
   public long get(long k) {
      return 0L;
   }

   @Override
   public long getOrDefault(long k, long defaultValue) {
      return defaultValue;
   }

   @Override
   public boolean containsKey(long k) {
      return false;
   }

   @Override
   public long defaultReturnValue() {
      return 0L;
   }

   @Override
   public void defaultReturnValue(long defRetValue) {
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
      return Long2LongFunctions.EMPTY_FUNCTION;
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
      return Long2LongFunctions.EMPTY_FUNCTION;
   }
}
