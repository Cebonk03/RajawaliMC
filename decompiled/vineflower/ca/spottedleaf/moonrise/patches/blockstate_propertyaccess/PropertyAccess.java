package ca.spottedleaf.moonrise.patches.blockstate_propertyaccess;

public interface PropertyAccess<T> {
   int moonrise$getId();

   int moonrise$getIdFor(T var1);

   T moonrise$getById(int var1);

   void moonrise$setById(T[] var1);
}
