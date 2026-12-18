package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ObjectLinkedOpenHashSet$$Lambda implements BinaryOperator {
   private ObjectLinkedOpenHashSet$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ObjectLinkedOpenHashSet)var1).combine((ObjectLinkedOpenHashSet)var2);
   }
}
