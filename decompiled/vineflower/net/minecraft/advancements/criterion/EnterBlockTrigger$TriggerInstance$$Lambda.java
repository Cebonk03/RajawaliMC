package net.minecraft.advancements.criterion;

import java.util.function.Supplier;

// $VF: synthetic class
final class EnterBlockTrigger$TriggerInstance$$Lambda implements Supplier {
   private final EnterBlockTrigger.TriggerInstance arg$1;

   private EnterBlockTrigger$TriggerInstance$$Lambda(EnterBlockTrigger.TriggerInstance var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return EnterBlockTrigger.TriggerInstance.lambda$validate$5(this.arg$1);
   }
}
