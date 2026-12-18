package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataWalker<T> {
   DataWalker<?> NO_OP = (data, fromVersion, toVersion) -> null;

   static <T> DataWalker<T> noOp() {
      return (DataWalker<T>)NO_OP;
   }

   T walk(T var1, long var2, long var4);
}
