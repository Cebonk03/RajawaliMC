package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ReferenceLinkedOpenHashSet$$Lambda implements BinaryOperator {
   private ReferenceLinkedOpenHashSet$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ReferenceLinkedOpenHashSet)var1).combine((ReferenceLinkedOpenHashSet)var2);
   }
}
