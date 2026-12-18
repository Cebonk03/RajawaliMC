package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class PlayerInteractTrigger$TriggerInstance$$Lambda implements Function3 {
   private PlayerInteractTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new PlayerInteractTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2, (Optional<ContextAwarePredicate>)var3
      );
   }
}
