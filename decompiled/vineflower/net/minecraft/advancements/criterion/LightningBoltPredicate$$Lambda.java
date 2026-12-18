package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class LightningBoltPredicate$$Lambda implements BiFunction {
   private LightningBoltPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LightningBoltPredicate((MinMaxBounds.Ints)var1, (Optional<EntityPredicate>)var2);
   }
}
