package net.minecraft.world.entity;

import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;

// $VF: synthetic class
final class EntityType$$Lambda implements EntityType.EntityFactory {
   private EntityType$$Lambda() {
   }

   @Override
   public Entity create(EntityType var1, Level var2) {
      return new FishingHook(var1, var2);
   }
}
