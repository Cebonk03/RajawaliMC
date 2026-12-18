package io.papermc.paper.configuration.legacy;

import java.lang.reflect.AnnotatedElement;
import java.util.function.Function;

// $VF: synthetic class
final class RequiresSpigotInitialization$Factory$$Lambda implements Function {
   private final RequiresSpigotInitialization.Factory arg$1;
   private final AnnotatedElement arg$2;

   private RequiresSpigotInitialization$Factory$$Lambda(RequiresSpigotInitialization.Factory var1, AnnotatedElement var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$make$0(this.arg$2, (String)var1);
   }
}
