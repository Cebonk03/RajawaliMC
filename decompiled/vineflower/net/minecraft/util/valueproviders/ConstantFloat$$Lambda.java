package net.minecraft.util.valueproviders;

import java.util.function.Function;

// $VF: synthetic class
final class ConstantFloat$$Lambda implements Function {
   private ConstantFloat$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConstantFloat)var1).getValue();
   }
}
