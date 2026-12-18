package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class UsedTotemTrigger$TriggerInstance$$Lambda implements BiFunction {
   private UsedTotemTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new UsedTotemTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2);
   }
}
