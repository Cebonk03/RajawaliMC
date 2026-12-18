package ca.spottedleaf.dataconverter.converters.datatypes;

public abstract class DataType<T, R> {
   public final R convertOrOriginal(T data, long fromVersion, long toVersion) {
      R replaced = this.convert(data, fromVersion, toVersion);
      return (R)(replaced != null ? replaced : data);
   }

   public abstract R convert(T var1, long var2, long var4);
}
