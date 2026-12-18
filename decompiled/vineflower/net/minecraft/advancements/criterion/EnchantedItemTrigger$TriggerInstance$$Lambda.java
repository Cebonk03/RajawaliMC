package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class EnchantedItemTrigger$TriggerInstance$$Lambda implements Function3 {
   private EnchantedItemTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new EnchantedItemTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<ItemPredicate>)var2, (MinMaxBounds.Ints)var3);
   }
}
