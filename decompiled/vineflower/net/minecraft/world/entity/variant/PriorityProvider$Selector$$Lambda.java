package net.minecraft.world.entity.variant;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class PriorityProvider$Selector$$Lambda implements BiFunction {
   private PriorityProvider$Selector$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PriorityProvider.Selector((Optional)var1, (Integer)var2);
   }
}
