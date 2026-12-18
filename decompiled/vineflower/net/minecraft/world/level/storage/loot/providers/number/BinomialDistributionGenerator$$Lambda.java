package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;

// $VF: synthetic class
final class BinomialDistributionGenerator$$Lambda implements BiFunction {
   private BinomialDistributionGenerator$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BinomialDistributionGenerator((NumberProvider)var1, (NumberProvider)var2);
   }
}
