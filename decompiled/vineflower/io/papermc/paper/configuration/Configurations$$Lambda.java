package io.papermc.paper.configuration;

import java.lang.reflect.Type;
import java.util.function.Predicate;

// $VF: synthetic class
final class Configurations$$Lambda implements Predicate {
   private final Configurations arg$1;

   private Configurations$$Lambda(Configurations var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.isConfigType((Type)var1);
   }
}
