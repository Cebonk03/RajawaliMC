package io.papermc.reflectionrewriter;

import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import java.util.function.Consumer;

// $VF: synthetic class
final class BaseReflectionRules$$Lambda implements Consumer {
   private BaseReflectionRules$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      BaseReflectionRules.lambda$createMethodTypeRule$8((MethodMatcher.Builder)var1);
   }
}
