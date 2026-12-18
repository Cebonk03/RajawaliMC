package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class TargetBlockTrigger$TriggerInstance$$Lambda implements Function3 {
   private TargetBlockTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new TargetBlockTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (MinMaxBounds.Ints)var2, (Optional<ContextAwarePredicate>)var3);
   }
}
