package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class CuredZombieVillagerTrigger$TriggerInstance$$Lambda implements Function3 {
   private CuredZombieVillagerTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CuredZombieVillagerTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<ContextAwarePredicate>)var2, (Optional<ContextAwarePredicate>)var3
      );
   }
}
