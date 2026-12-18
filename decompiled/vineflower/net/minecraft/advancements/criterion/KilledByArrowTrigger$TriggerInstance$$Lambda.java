package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;

// $VF: synthetic class
final class KilledByArrowTrigger$TriggerInstance$$Lambda implements Function4 {
   private KilledByArrowTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new KilledByArrowTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (List<ContextAwarePredicate>)var2, (MinMaxBounds.Ints)var3, (Optional<ItemPredicate>)var4
      );
   }
}
