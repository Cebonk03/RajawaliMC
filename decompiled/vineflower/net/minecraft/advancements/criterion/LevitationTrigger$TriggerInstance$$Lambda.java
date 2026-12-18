package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class LevitationTrigger$TriggerInstance$$Lambda implements Function3 {
   private LevitationTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new LevitationTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<DistancePredicate>)var2, (MinMaxBounds.Ints)var3);
   }
}
