package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ObjectArrayList$$Lambda implements BinaryOperator {
   private ObjectArrayList$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ObjectArrayList)var1).combine((ObjectArrayList)var2);
   }
}
