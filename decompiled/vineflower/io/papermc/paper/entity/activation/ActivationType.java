package io.papermc.paper.entity.activation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.phys.AABB;

public enum ActivationType {
   WATER,
   FLYING_MONSTER,
   VILLAGER,
   MONSTER,
   ANIMAL,
   RAIDER,
   MISC;

   AABB boundingBox = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);

   public static ActivationType activationTypeFor(Entity entity) {
      if (entity instanceof WaterAnimal || entity instanceof AgeableWaterCreature || entity instanceof AbstractNautilus) {
         return WATER;
      } else if (entity instanceof Villager) {
         return VILLAGER;
      } else if (entity instanceof Ghast || entity instanceof Phantom) {
         return FLYING_MONSTER;
      } else if (entity instanceof Raider) {
         return RAIDER;
      } else if (entity instanceof Enemy) {
         return MONSTER;
      } else {
         return !(entity instanceof PathfinderMob) && !(entity instanceof AmbientCreature) ? MISC : ANIMAL;
      }
   }
}
