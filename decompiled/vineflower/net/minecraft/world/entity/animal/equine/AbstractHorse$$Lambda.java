package net.minecraft.world.entity.animal.equine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

// $VF: synthetic class
final class AbstractHorse$$Lambda implements TargetingConditions.Selector {
   private AbstractHorse$$Lambda() {
   }

   @Override
   public boolean test(LivingEntity var1, ServerLevel var2) {
      return AbstractHorse.lambda$static$6(var1, var2);
   }
}
