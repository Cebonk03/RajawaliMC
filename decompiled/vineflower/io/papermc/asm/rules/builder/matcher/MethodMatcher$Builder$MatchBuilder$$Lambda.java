package io.papermc.asm.rules.builder.matcher;

import java.lang.constant.MethodTypeDesc;
import java.util.function.Predicate;

// $VF: synthetic class
final class MethodMatcher$Builder$MatchBuilder$$Lambda implements Predicate {
   private final MethodTypeDesc arg$1;

   private MethodMatcher$Builder$MatchBuilder$$Lambda(MethodTypeDesc var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return MethodMatcher.Builder.MatchBuilder.lambda$desc$1(this.arg$1, (String)var1);
   }
}
