package net.minecraft.util.valueproviders;

import java.util.function.Function;

// $VF: synthetic class
final class ConstantInt$$Lambda implements Function {
   private ConstantInt$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConstantInt)var1).getValue();
   }
}
