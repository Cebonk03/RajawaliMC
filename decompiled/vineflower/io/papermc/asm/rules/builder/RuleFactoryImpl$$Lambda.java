package io.papermc.asm.rules.builder;

import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import java.util.function.Supplier;

// $VF: synthetic class
final class RuleFactoryImpl$$Lambda implements Supplier {
   private RuleFactoryImpl$$Lambda() {
   }

   @Override
   public Object get() {
      return MethodMatcher.builder();
   }
}
