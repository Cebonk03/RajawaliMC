package net.minecraft.core;

import java.util.function.Function;

// $VF: synthetic class
final class Registry$$Lambda implements Function {
   private Registry$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((RegistrationInfo)var1).lifecycle();
   }
}
