package net.minecraft.world.entity.animal.turtle;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

// $VF: synthetic class
final class Turtle$$Lambda implements TargetingConditions.Selector {
   private Turtle$$Lambda() {
   }

   @Override
   public boolean test(LivingEntity var1, ServerLevel var2) {
      return Turtle.lambda$static$0(var1, var2);
   }
}
