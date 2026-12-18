package ca.spottedleaf.dataconverter.types;

public interface TypeUtil<T> {
   ListType createEmptyList();

   MapType createEmptyMap();

   default Object convertFromBaseToGeneric(T input, TypeUtil<?> to) {
      return this.convertTo(this.baseToGeneric(input), to);
   }

   default <D> D convertBaseToBase(T input, TypeUtil<D> to) {
      return to.genericToBase(this.convertFromBaseToGeneric(input, to));
   }

   default <D> D convertGenericToBase(Object valueGeneric, TypeUtil<D> to) {
      return to.genericToBase(this.convertTo(valueGeneric, to));
   }

   Object convertTo(Object var1, TypeUtil<?> var2);

   Object baseToGeneric(T var1);

   T genericToBase(Object var1);
}
