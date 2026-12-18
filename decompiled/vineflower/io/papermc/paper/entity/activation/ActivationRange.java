package io.papermc.paper.entity.activation;

import com.universeprojects.config.UniverseConfig;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spigotmc.SpigotWorldConfig;

public final class ActivationRange {
   static Activity[] VILLAGER_PANIC_IMMUNITIES = new Activity[]{Activity.HIDE, Activity.PRE_RAID, Activity.RAID, Activity.PANIC};
   static AABB maxBB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   public static final int TWENTY_TICKS_MUL_TEN = 200;
   private static Set<EntityType<?>> ENTITIES_THAT_FLY = Set.of(EntityType.GHAST, EntityType.HAPPY_GHAST, EntityType.PHANTOM);

   private ActivationRange() {
   }

   private static int checkInactiveWakeup(Entity entity) {
      Level world = entity.level();
      SpigotWorldConfig config = world.spigotConfig;
      long inactiveFor = MinecraftServer.currentTick - entity.activatedTick;
      if (entity.activationType == ActivationType.VILLAGER) {
         if (inactiveFor > config.wakeUpInactiveVillagersEvery && world.wakeupInactiveRemainingVillagers > 0) {
            world.wakeupInactiveRemainingVillagers--;
            return config.wakeUpInactiveVillagersFor;
         }
      } else if (entity.activationType == ActivationType.ANIMAL) {
         if (inactiveFor > config.wakeUpInactiveAnimalsEvery && world.wakeupInactiveRemainingAnimals > 0) {
            world.wakeupInactiveRemainingAnimals--;
            return config.wakeUpInactiveAnimalsFor;
         }
      } else if (entity.activationType == ActivationType.FLYING_MONSTER) {
         if (inactiveFor > config.wakeUpInactiveFlyingEvery && world.wakeupInactiveRemainingFlying > 0) {
            world.wakeupInactiveRemainingFlying--;
            return config.wakeUpInactiveFlyingFor;
         }
      } else if ((entity.activationType == ActivationType.MONSTER || entity.activationType == ActivationType.RAIDER)
         && inactiveFor > config.wakeUpInactiveMonstersEvery
         && world.wakeupInactiveRemainingMonsters > 0) {
         world.wakeupInactiveRemainingMonsters--;
         return config.wakeUpInactiveMonstersFor;
      }

      return -1;
   }

   public static boolean initializeEntityActivationState(Entity entity, SpigotWorldConfig config) {
      return UniverseConfig.disableActivationRange
         || entity.activationType == ActivationType.MISC && config.miscActivationRange <= 0
         || entity.activationType == ActivationType.RAIDER && config.raiderActivationRange <= 0
         || entity.activationType == ActivationType.ANIMAL && config.animalActivationRange <= 0
         || entity.activationType == ActivationType.MONSTER && config.monsterActivationRange <= 0
         || entity.activationType == ActivationType.VILLAGER && config.villagerActivationRange <= 0
         || entity.activationType == ActivationType.WATER && config.waterActivationRange <= 0
         || entity.activationType == ActivationType.FLYING_MONSTER && config.flyingMonsterActivationRange <= 0
         || entity instanceof EyeOfEnder
         || entity instanceof Player
         || entity instanceof ThrowableProjectile
         || entity instanceof EnderDragon
         || entity instanceof EnderDragonPart
         || entity instanceof WitherBoss
         || entity instanceof AbstractHurtingProjectile
         || entity instanceof LightningBolt
         || entity instanceof PrimedTnt
         || entity instanceof FallingBlockEntity
         || entity instanceof AbstractMinecart
         || entity instanceof AbstractBoat
         || entity instanceof EndCrystal
         || entity instanceof FireworkRocketEntity
         || entity instanceof ThrownTrident;
   }

   public static void activateEntities(Level world) {
      if (!UniverseConfig.disableActivationRange
         && (UniverseConfig.ticksBetweenActivationRangeDelay <= 1 || MinecraftServer.currentTick % UniverseConfig.ticksBetweenActivationRangeDelay == 0)) {
         int miscActivationRange = world.spigotConfig.miscActivationRange;
         int raiderActivationRange = world.spigotConfig.raiderActivationRange;
         int animalActivationRange = world.spigotConfig.animalActivationRange;
         int monsterActivationRange = world.spigotConfig.monsterActivationRange;
         int waterActivationRange = world.spigotConfig.waterActivationRange;
         int flyingActivationRange = world.spigotConfig.flyingMonsterActivationRange;
         int villagerActivationRange = world.spigotConfig.villagerActivationRange;
         world.wakeupInactiveRemainingAnimals = Math.min(world.wakeupInactiveRemainingAnimals + 1, world.spigotConfig.wakeUpInactiveAnimals);
         world.wakeupInactiveRemainingVillagers = Math.min(world.wakeupInactiveRemainingVillagers + 1, world.spigotConfig.wakeUpInactiveVillagers);
         world.wakeupInactiveRemainingMonsters = Math.min(world.wakeupInactiveRemainingMonsters + 1, world.spigotConfig.wakeUpInactiveMonsters);
         world.wakeupInactiveRemainingFlying = Math.min(world.wakeupInactiveRemainingFlying + 1, world.spigotConfig.wakeUpInactiveFlying);
         int maxRange = Math.max(monsterActivationRange, animalActivationRange);
         maxRange = Math.max(maxRange, raiderActivationRange);
         maxRange = Math.max(maxRange, miscActivationRange);
         maxRange = Math.max(maxRange, flyingActivationRange);
         maxRange = Math.max(maxRange, waterActivationRange);
         maxRange = Math.max(maxRange, villagerActivationRange);
         maxRange = Math.min((world.spigotConfig.simulationDistance << 4) - 8, maxRange);

         for (Player player : world.players()) {
            player.activatedTick = MinecraftServer.currentTick;
            if (!world.spigotConfig.ignoreSpectatorActivation || !player.isSpectator()) {
               int worldHeight = world.getHeight();
               maxBB = player.getBoundingBox().inflate(maxRange, worldHeight, maxRange);
               ActivationType.MISC.boundingBox = player.getBoundingBox().inflate(miscActivationRange, worldHeight, miscActivationRange);
               ActivationType.RAIDER.boundingBox = player.getBoundingBox().inflate(raiderActivationRange, worldHeight, raiderActivationRange);
               ActivationType.ANIMAL.boundingBox = player.getBoundingBox().inflate(animalActivationRange, worldHeight, animalActivationRange);
               ActivationType.MONSTER.boundingBox = player.getBoundingBox().inflate(monsterActivationRange, worldHeight, monsterActivationRange);
               ActivationType.WATER.boundingBox = player.getBoundingBox().inflate(waterActivationRange, worldHeight, waterActivationRange);
               ActivationType.FLYING_MONSTER.boundingBox = player.getBoundingBox().inflate(flyingActivationRange, worldHeight, flyingActivationRange);
               ActivationType.VILLAGER.boundingBox = player.getBoundingBox().inflate(villagerActivationRange, worldHeight, villagerActivationRange);
               List<Entity> entities = world.getEntities((Entity)null, maxBB, e -> true);
               boolean tickMarkers = world.tickMarkers;

               for (Entity entity : entities) {
                  if (tickMarkers || !(entity instanceof Marker)) {
                     activateEntity(entity);
                     double diffX = player.positionX - entity.positionX;
                     double diffY = player.positionY - entity.positionY;
                     double diffZ = player.positionZ - entity.positionZ;
                     int squaredDistance = (int)(diffX * diffX + diffY * diffY + diffZ * diffZ);
                     entity.distanceToNearestPlayer += 0.01F;
                     entity.distanceToNearestPlayer = Math.min(entity.distanceToNearestPlayer, squaredDistance);
                     if (UniverseConfig.enableDAB && entity.getType().dabEnabled) {
                        if (!entity.activatedPriorityReset) {
                           entity.activatedPriorityReset = true;
                           entity.activatedPriority = UniverseConfig.maximumDABActivationPriority;
                        }

                        entity.activatedPriority = squaredDistance > UniverseConfig.startDABDistanceSquared
                           ? Math.max(1, Math.min(squaredDistance >> UniverseConfig.activationDistanceDABModifier, entity.activatedPriority))
                           : 1;
                     } else {
                        entity.activatedPriority = 1;
                     }
                  }
               }
            }
         }
      }
   }

   private static void activateEntity(Entity entity) {
      if (MinecraftServer.currentTick > entity.activatedTick) {
         if (entity.defaultActivationState) {
            entity.activatedTick = MinecraftServer.currentTick;
            return;
         }

         if (entity.activationType.boundingBox.intersects(entity.getBoundingBox())) {
            entity.activatedTick = MinecraftServer.currentTick;
         }
      }
   }

   public static int checkEntityImmunities(Entity entity) {
      SpigotWorldConfig config = entity.level().spigotConfig;
      int inactiveWakeUpImmunity = checkInactiveWakeup(entity);
      if (inactiveWakeUpImmunity > -1) {
         return inactiveWakeUpImmunity;
      }

      if (entity.getRemainingFireTicks() > 0) {
         return 2;
      }

      if (entity.activatedImmunityTick >= MinecraftServer.currentTick) {
         return 1;
      }

      long inactiveFor = MinecraftServer.currentTick - entity.activatedTick;
      if (entity.activationType != ActivationType.WATER && entity.isInWater() && entity.isPushedByFluid()) {
         return 100;
      }

      if (entity.onGround() && !(entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-5F)) {
         if (entity instanceof AbstractArrow arrow) {
            if (!arrow.isInGround()) {
               return 1;
            }
         } else if (!entity.onGround() && !isEntityThatFlies(entity)) {
            return 10;
         }

         if (entity instanceof LivingEntity living) {
            if (living.onClimbableCached() || living.jumping || living.hurtTime > 0 || !living.activeEffects.isEmpty() || living.isFreezing()) {
               return 1;
            }

            if (entity instanceof Mob mob && mob.getTarget() != null) {
               return 20;
            }

            if (entity instanceof Bee bee) {
               BlockPos movingTarget = bee.getMovingTarget();
               if (bee.isAngry()
                  || bee.getHivePos() != null && bee.getHivePos().equals(movingTarget)
                  || bee.getSavedFlowerPos() != null && bee.getSavedFlowerPos().equals(movingTarget)) {
                  return 20;
               }
            }

            if (entity instanceof Villager villager) {
               Brain<Villager> behaviorController = villager.getBrain();
               if (config.villagersActiveForPanic) {
                  for (Activity activity : VILLAGER_PANIC_IMMUNITIES) {
                     if (behaviorController.isActive(activity)) {
                        return 100;
                     }
                  }
               }

               if (config.villagersWorkImmunityAfter > 0 && inactiveFor >= config.villagersWorkImmunityAfter && behaviorController.isActive(Activity.WORK)) {
                  return config.villagersWorkImmunityFor;
               }
            }

            if (entity instanceof Llama llama && llama.inCaravan()) {
               return 1;
            }

            if (entity instanceof Animal animal) {
               if (animal.isBaby() || animal.isInLove()) {
                  return 5;
               }

               if (entity instanceof Sheep sheep && sheep.isSheared()) {
                  return 1;
               }
            }

            if (entity instanceof Creeper creeper && creeper.isIgnited()) {
               return 20;
            }

            if (entity instanceof Mob mob && mob.targetSelector.hasTasks()) {
               return 0;
            }

            if (entity instanceof Pillager var19) {
               ;
            }
         }

         return entity instanceof ExperienceOrb ? 20 : -1;
      } else {
         return 100;
      }
   }

   public static boolean checkIfActive(Entity entity) {
      if (!UniverseConfig.disableActivationRange
         && !(entity instanceof FireworkRocketEntity)
         && (!(entity instanceof ItemEntity) || (entity.tickCount + entity.getId()) % 4 != 0)) {
         if (!entity.defaultActivationState
            && entity.tickCount >= 200
            && entity.isAlive()
            && (entity.portalProcess == null || entity.portalProcess.hasExpired())
            && entity.portalCooldown <= 0) {
            if (entity instanceof Mob mob && mob.getLeashHolder() instanceof Player) {
               return true;
            } else {
               boolean isActive = entity.activatedTick
                     + (UniverseConfig.ticksBetweenActivationRangeDelay <= 1 ? 0 : UniverseConfig.ticksBetweenActivationRangeDelay)
                  >= MinecraftServer.currentTick;
               entity.isTemporarilyActive = false;
               if (!isActive && (MinecraftServer.currentTick - entity.activatedTick - 1L) % 20L == 0L) {
                  int immunity = checkEntityImmunities(entity);
                  if (immunity >= 0) {
                     entity.activatedTick = MinecraftServer.currentTick + immunity;
                  } else {
                     entity.isTemporarilyActive = true;
                  }

                  isActive = true;
               }

               return isActive;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private static boolean isEntityThatFlies(Entity entity) {
      return ENTITIES_THAT_FLY.contains(entity.getType());
   }
}
