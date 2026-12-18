package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;

// $VF: synthetic class
final class FishingRodHookedTrigger$TriggerInstance$$Lambda implements Function4 {
   private FishingRodHookedTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new FishingRodHookedTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2, (Optional<ContextAwarePredicate>)var3, (Optional<ItemPredicate>)var4
      );
   }
}
