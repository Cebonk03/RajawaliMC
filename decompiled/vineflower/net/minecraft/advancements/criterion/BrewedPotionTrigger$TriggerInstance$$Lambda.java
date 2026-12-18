package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.Potion;

// $VF: synthetic class
final class BrewedPotionTrigger$TriggerInstance$$Lambda implements BiFunction {
   private BrewedPotionTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BrewedPotionTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<Holder<Potion>>)var2);
   }
}
