package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class TradeTrigger$TriggerInstance$$Lambda implements Function3 {
   private TradeTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new TradeTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ContextAwarePredicate>)var2, (Optional<ItemPredicate>)var3);
   }
}
