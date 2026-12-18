package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataHook<T, R> {
   R preHook(T var1, long var2, long var4);

   R postHook(T var1, long var2, long var4);
}
