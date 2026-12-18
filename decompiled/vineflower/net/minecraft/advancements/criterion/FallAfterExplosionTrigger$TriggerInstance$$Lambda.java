package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;

// $VF: synthetic class
final class FallAfterExplosionTrigger$TriggerInstance$$Lambda implements Function4 {
   private FallAfterExplosionTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new FallAfterExplosionTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<LocationPredicate>)var2, (Optional<DistancePredicate>)var3, (Optional<ContextAwarePredicate>)var4
      );
   }
}
