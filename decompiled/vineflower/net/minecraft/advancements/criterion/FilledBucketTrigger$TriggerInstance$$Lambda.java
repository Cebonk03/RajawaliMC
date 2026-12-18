package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class FilledBucketTrigger$TriggerInstance$$Lambda implements BiFunction {
   private FilledBucketTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FilledBucketTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2);
   }
}
