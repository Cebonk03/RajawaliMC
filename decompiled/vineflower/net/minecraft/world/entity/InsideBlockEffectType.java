package net.minecraft.world.entity;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseFireBlock;

public enum InsideBlockEffectType {
   FREEZE(entity -> {
      entity.setIsInPowderSnow(true);
      if (entity.canFreeze() && !entity.freezeLocked) {
         entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze(), entity.getTicksFrozen() + 1));
      }
   }),
   CLEAR_FREEZE(Entity::clearFreeze),
   FIRE_IGNITE(BaseFireBlock::fireIgnite),
   LAVA_IGNITE((entity, pos) -> entity.lavaIgnite(pos)),
   EXTINGUISH(Entity::clearFire);

   public final int ordinal = this.ordinal();
   private final InsideBlockEffectType.Applier effect;

   InsideBlockEffectType(final Consumer<Entity> effect) {
      this((entity, block) -> effect.accept(entity));
   }

   InsideBlockEffectType(final InsideBlockEffectType.Applier effect) {
      this.effect = effect;
   }

   public InsideBlockEffectType.Applier effect() {
      return this.effect;
   }

   @FunctionalInterface
   public interface Applier {
      void affect(Entity var1, BlockPos var2);
   }
}
