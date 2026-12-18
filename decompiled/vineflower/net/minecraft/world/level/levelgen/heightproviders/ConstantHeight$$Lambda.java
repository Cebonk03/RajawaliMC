package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.Function;

// $VF: synthetic class
final class ConstantHeight$$Lambda implements Function {
   private ConstantHeight$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConstantHeight)var1).getValue();
   }
}
