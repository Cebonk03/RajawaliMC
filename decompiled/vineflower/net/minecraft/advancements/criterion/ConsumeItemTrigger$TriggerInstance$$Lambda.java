package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class ConsumeItemTrigger$TriggerInstance$$Lambda implements BiFunction {
   private ConsumeItemTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ConsumeItemTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2);
   }
}
