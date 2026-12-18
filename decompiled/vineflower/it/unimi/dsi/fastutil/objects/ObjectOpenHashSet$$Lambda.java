package it.unimi.dsi.fastutil.objects;

import java.util.function.BinaryOperator;

// $VF: synthetic class
final class ObjectOpenHashSet$$Lambda implements BinaryOperator {
   private ObjectOpenHashSet$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ((ObjectOpenHashSet)var1).combine((ObjectOpenHashSet)var2);
   }
}
