package net.minecraft.world.entity.boss.wither;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

// $VF: synthetic class
final class WitherBoss$$Lambda implements TargetingConditions.Selector {
   private WitherBoss$$Lambda() {
   }

   @Override
   public boolean test(LivingEntity var1, ServerLevel var2) {
      return WitherBoss.lambda$static$0(var1, var2);
   }
}
