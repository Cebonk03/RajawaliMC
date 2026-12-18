package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.Function;

// $VF: synthetic class
final class ConstantValue$$Lambda implements Function {
   private ConstantValue$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConstantValue)var1).value();
   }
}
