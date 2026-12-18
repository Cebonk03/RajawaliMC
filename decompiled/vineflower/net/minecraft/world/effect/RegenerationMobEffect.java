package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.event.entity.EntityRegainHealthEvent;

class RegenerationMobEffect extends MobEffect {
   protected RegenerationMobEffect(MobEffectCategory category, int color) {
      super(category, color);
   }

   @Override
   public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
      if (entity.getHealth() < entity.getMaxHealth()) {
         entity.heal(1.0F, EntityRegainHealthEvent.RegainReason.MAGIC_REGEN);
      }

      return true;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      int i = 50 >> amplifier;
      return i <= 0 || duration % i == 0;
   }

   public boolean shouldApplyEffectTickThisTick(LivingEntity entity, int duration, int amplifier) {
      int i = amplifier == 0 ? entity.regenProperties.regen1TickRate() : 50 >> amplifier;
      return i <= 0 || duration % i == 0;
   }
}
