package net.kyori.adventure.util;

import java.util.function.Function;

// $VF: synthetic class
final class InheritanceAwareMapImpl$$Lambda implements Function {
   private final InheritanceAwareMapImpl arg$1;

   private InheritanceAwareMapImpl$$Lambda(InheritanceAwareMapImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$get$0((Class)var1);
   }
}
