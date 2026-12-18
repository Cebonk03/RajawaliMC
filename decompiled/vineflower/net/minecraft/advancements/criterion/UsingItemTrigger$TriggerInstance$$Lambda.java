package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class UsingItemTrigger$TriggerInstance$$Lambda implements BiFunction {
   private UsingItemTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new UsingItemTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2);
   }
}
