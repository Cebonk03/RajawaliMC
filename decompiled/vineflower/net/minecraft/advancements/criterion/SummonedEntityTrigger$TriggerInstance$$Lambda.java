package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class SummonedEntityTrigger$TriggerInstance$$Lambda implements BiFunction {
   private SummonedEntityTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SummonedEntityTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ContextAwarePredicate>)var2);
   }
}
