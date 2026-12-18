package joptsimple;

public interface ValueConverter<V> {
   V convert(String var1);

   default String revert(Object value) {
      return String.valueOf(value);
   }

   Class<? extends V> valueType();

   String valuePattern();
}
