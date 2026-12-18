package net.neoforged.art.internal;

import java.util.function.Function;

// $VF: synthetic class
final class SortedClassProvider$$Lambda implements Function {
   private final SortedClassProvider arg$1;

   private SortedClassProvider$$Lambda(SortedClassProvider var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.computeClassInfo((String)var1);
   }
}
