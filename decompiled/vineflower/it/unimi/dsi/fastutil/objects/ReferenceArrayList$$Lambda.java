package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ReferenceArrayList$$Lambda implements BinaryOperator {
   private ReferenceArrayList$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ReferenceArrayList)var1).combine((ReferenceArrayList)var2);
   }
}
