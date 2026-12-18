package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

// $VF: synthetic class
final class ChangeDimensionTrigger$TriggerInstance$$Lambda implements Function3 {
   private ChangeDimensionTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ChangeDimensionTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<ResourceKey<Level>>)var2, (Optional<ResourceKey<Level>>)var3
      );
   }
}
