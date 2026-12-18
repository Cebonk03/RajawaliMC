package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;

// $VF: synthetic class
final class UniformGenerator$$Lambda implements BiFunction {
   private UniformGenerator$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new UniformGenerator((NumberProvider)var1, (NumberProvider)var2);
   }
}
