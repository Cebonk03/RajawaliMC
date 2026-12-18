package net.minecraft.advancements.criterion;

import java.util.function.Consumer;

// $VF: synthetic class
final class ItemUsedOnLocationTrigger$TriggerInstance$$Lambda implements Consumer {
   private final CriterionValidator arg$1;

   private ItemUsedOnLocationTrigger$TriggerInstance$$Lambda(CriterionValidator var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      ItemUsedOnLocationTrigger.TriggerInstance.lambda$validate$2(this.arg$1, (ContextAwarePredicate)var1);
   }
}
