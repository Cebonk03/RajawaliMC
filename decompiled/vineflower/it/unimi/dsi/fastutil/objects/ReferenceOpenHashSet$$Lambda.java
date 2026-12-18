package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ReferenceOpenHashSet$$Lambda implements BinaryOperator {
   private ReferenceOpenHashSet$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ReferenceOpenHashSet)var1).combine((ReferenceOpenHashSet)var2);
   }
}
