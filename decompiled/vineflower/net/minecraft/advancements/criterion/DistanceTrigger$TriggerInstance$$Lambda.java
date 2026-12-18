package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class DistanceTrigger$TriggerInstance$$Lambda implements Function3 {
   private DistanceTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new DistanceTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<LocationPredicate>)var2, (Optional<DistancePredicate>)var3);
   }
}
