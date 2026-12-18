package net.minecraft.advancements.criterion;

import java.util.function.Supplier;

// $VF: synthetic class
final class SlideDownBlockTrigger$TriggerInstance$$Lambda implements Supplier {
   private final SlideDownBlockTrigger.TriggerInstance arg$1;

   private SlideDownBlockTrigger$TriggerInstance$$Lambda(SlideDownBlockTrigger.TriggerInstance var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return SlideDownBlockTrigger.TriggerInstance.lambda$validate$5(this.arg$1);
   }
}
