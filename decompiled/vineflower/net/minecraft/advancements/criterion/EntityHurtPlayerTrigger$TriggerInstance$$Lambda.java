package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class EntityHurtPlayerTrigger$TriggerInstance$$Lambda implements BiFunction {
   private EntityHurtPlayerTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new EntityHurtPlayerTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (Optional<DamagePredicate>)var2);
   }
}
