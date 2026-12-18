// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity.activation;

import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import java.util.List;
import java.util.Iterator;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import com.universeprojects.config.UniverseConfig;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import java.util.Set;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.schedule.Activity;

public final class ActivationRange
{
    static Activity[] VILLAGER_PANIC_IMMUNITIES;
    static AABB maxBB;
    public static final int TWENTY_TICKS_MUL_TEN = 200;
    private static Set<EntityType<?>> ENTITIES_THAT_FLY;
    
    private ActivationRange() {
    }
    
    private static int checkInactiveWakeup(final Entity entity) {
        final Level world = entity.level();
        final SpigotWorldConfig config = world.spigotConfig;
        final long inactiveFor = MinecraftServer.currentTick - entity.activatedTick;
        if (entity.activationType == ActivationType.VILLAGER) {
            if (inactiveFor > config.wakeUpInactiveVillagersEvery && world.wakeupInactiveRemainingVillagers > 0) {
                final Level level = world;
                --level.wakeupInactiveRemainingVillagers;
                return config.wakeUpInactiveVillagersFor;
            }
        }
        else if (entity.activationType == ActivationType.ANIMAL) {
            if (inactiveFor > config.wakeUpInactiveAnimalsEvery && world.wakeupInactiveRemainingAnimals > 0) {
                final Level level2 = world;
                --level2.wakeupInactiveRemainingAnimals;
                return config.wakeUpInactiveAnimalsFor;
            }
        }
        else if (entity.activationType == ActivationType.FLYING_MONSTER) {
            if (inactiveFor > config.wakeUpInactiveFlyingEvery && world.wakeupInactiveRemainingFlying > 0) {
                final Level level3 = world;
                --level3.wakeupInactiveRemainingFlying;
                return config.wakeUpInactiveFlyingFor;
            }
        }
        else if ((entity.activationType == ActivationType.MONSTER || entity.activationType == ActivationType.RAIDER) && inactiveFor > config.wakeUpInactiveMonstersEvery && world.wakeupInactiveRemainingMonsters > 0) {
            final Level level4 = world;
            --level4.wakeupInactiveRemainingMonsters;
            return config.wakeUpInactiveMonstersFor;
        }
        return -1;
    }
    
    public static boolean initializeEntityActivationState(final Entity entity, final SpigotWorldConfig config) {
        return UniverseConfig.disableActivationRange || (entity.activationType == ActivationType.MISC && config.miscActivationRange <= 0) || (entity.activationType == ActivationType.RAIDER && config.raiderActivationRange <= 0) || (entity.activationType == ActivationType.ANIMAL && config.animalActivationRange <= 0) || (entity.activationType == ActivationType.MONSTER && config.monsterActivationRange <= 0) || (entity.activationType == ActivationType.VILLAGER && config.villagerActivationRange <= 0) || (entity.activationType == ActivationType.WATER && config.waterActivationRange <= 0) || (entity.activationType == ActivationType.FLYING_MONSTER && config.flyingMonsterActivationRange <= 0) || entity instanceof EyeOfEnder || entity instanceof Player || entity instanceof ThrowableProjectile || entity instanceof EnderDragon || entity instanceof EnderDragonPart || entity instanceof WitherBoss || entity instanceof AbstractHurtingProjectile || entity instanceof LightningBolt || entity instanceof PrimedTnt || entity instanceof FallingBlockEntity || entity instanceof AbstractMinecart || entity instanceof AbstractBoat || entity instanceof EndCrystal || entity instanceof FireworkRocketEntity || entity instanceof ThrownTrident;
    }
    
    public static void activateEntities(final Level world) {
        if (UniverseConfig.disableActivationRange || (UniverseConfig.ticksBetweenActivationRangeDelay > 1 && MinecraftServer.currentTick % UniverseConfig.ticksBetweenActivationRangeDelay != 0)) {
            return;
        }
        final int miscActivationRange = world.spigotConfig.miscActivationRange;
        final int raiderActivationRange = world.spigotConfig.raiderActivationRange;
        final int animalActivationRange = world.spigotConfig.animalActivationRange;
        final int monsterActivationRange = world.spigotConfig.monsterActivationRange;
        final int waterActivationRange = world.spigotConfig.waterActivationRange;
        final int flyingActivationRange = world.spigotConfig.flyingMonsterActivationRange;
        final int villagerActivationRange = world.spigotConfig.villagerActivationRange;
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
        for (final Player player : world.players()) {
            player.activatedTick = MinecraftServer.currentTick;
            if (world.spigotConfig.ignoreSpectatorActivation && player.isSpectator()) {
                continue;
            }
            final int worldHeight = world.getHeight();
            ActivationRange.maxBB = player.getBoundingBox().inflate(maxRange, worldHeight, maxRange);
            ActivationType.MISC.boundingBox = player.getBoundingBox().inflate(miscActivationRange, worldHeight, miscActivationRange);
            ActivationType.RAIDER.boundingBox = player.getBoundingBox().inflate(raiderActivationRange, worldHeight, raiderActivationRange);
            ActivationType.ANIMAL.boundingBox = player.getBoundingBox().inflate(animalActivationRange, worldHeight, animalActivationRange);
            ActivationType.MONSTER.boundingBox = player.getBoundingBox().inflate(monsterActivationRange, worldHeight, monsterActivationRange);
            ActivationType.WATER.boundingBox = player.getBoundingBox().inflate(waterActivationRange, worldHeight, waterActivationRange);
            ActivationType.FLYING_MONSTER.boundingBox = player.getBoundingBox().inflate(flyingActivationRange, worldHeight, flyingActivationRange);
            ActivationType.VILLAGER.boundingBox = player.getBoundingBox().inflate(villagerActivationRange, worldHeight, villagerActivationRange);
            final List<Entity> entities = world.getEntities(null, ActivationRange.maxBB, e -> true);
            final boolean tickMarkers = world.tickMarkers;
            for (final Entity entity : entities) {
                if (!tickMarkers && entity instanceof Marker) {
                    continue;
                }
                activateEntity(entity);
                final double diffX = player.positionX - entity.positionX;
                final double diffY = player.positionY - entity.positionY;
                final double diffZ = player.positionZ - entity.positionZ;
                final int squaredDistance = (int)(diffX * diffX + diffY * diffY + diffZ * diffZ);
                final Entity entity2 = entity;
                entity2.distanceToNearestPlayer += 0.01f;
                entity.distanceToNearestPlayer = Math.min(entity.distanceToNearestPlayer, (float)squaredDistance);
                if (UniverseConfig.enableDAB && entity.getType().dabEnabled) {
                    if (!entity.activatedPriorityReset) {
                        entity.activatedPriorityReset = true;
                        entity.activatedPriority = UniverseConfig.maximumDABActivationPriority;
                    }
                    entity.activatedPriority = ((squaredDistance > UniverseConfig.startDABDistanceSquared) ? Math.max(1, Math.min(squaredDistance >> UniverseConfig.activationDistanceDABModifier, entity.activatedPriority)) : 1);
                }
                else {
                    entity.activatedPriority = 1;
                }
            }
        }
    }
    
    private static void activateEntity(final Entity entity) {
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
    
    public static int checkEntityImmunities(final Entity entity) {
        final SpigotWorldConfig config = entity.level().spigotConfig;
        final int inactiveWakeUpImmunity = checkInactiveWakeup(entity);
        if (inactiveWakeUpImmunity > -1) {
            return inactiveWakeUpImmunity;
        }
        if (entity.getRemainingFireTicks() > 0) {
            return 2;
        }
        if (entity.activatedImmunityTick >= MinecraftServer.currentTick) {
            return 1;
        }
        final long inactiveFor = MinecraftServer.currentTick - entity.activatedTick;
        if (entity.activationType != ActivationType.WATER && entity.isInWater() && entity.isPushedByFluid()) {
            return 100;
        }
        if (!entity.onGround() || entity.getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6) {
            return 100;
        }
        if (entity instanceof final AbstractArrow arrow) {
            if (!arrow.isInGround()) {
                return 1;
            }
        }
        else if (!entity.onGround() && !isEntityThatFlies(entity)) {
            return 10;
        }
        if (entity instanceof final LivingEntity living) {
            if (living.onClimbableCached() || living.jumping || living.hurtTime > 0 || !living.activeEffects.isEmpty() || living.isFreezing()) {
                return 1;
            }
            if (entity instanceof final Mob mob) {
                if (mob.getTarget() != null) {
                    return 20;
                }
            }
            if (entity instanceof final Bee bee) {
                final BlockPos movingTarget = bee.getMovingTarget();
                if (bee.isAngry() || (bee.getHivePos() != null && bee.getHivePos().equals(movingTarget)) || (bee.getSavedFlowerPos() != null && bee.getSavedFlowerPos().equals(movingTarget))) {
                    return 20;
                }
            }
            if (entity instanceof final Villager villager) {
                final Brain<Villager> behaviorController = villager.getBrain();
                if (config.villagersActiveForPanic) {
                    for (final Activity activity : ActivationRange.VILLAGER_PANIC_IMMUNITIES) {
                        if (behaviorController.isActive(activity)) {
                            return 100;
                        }
                    }
                }
                if (config.villagersWorkImmunityAfter > 0 && inactiveFor >= config.villagersWorkImmunityAfter && behaviorController.isActive(Activity.WORK)) {
                    return config.villagersWorkImmunityFor;
                }
            }
            if (entity instanceof final Llama llama) {
                if (llama.inCaravan()) {
                    return 1;
                }
            }
            if (entity instanceof final Animal animal) {
                if (animal.isBaby() || animal.isInLove()) {
                    return 5;
                }
                if (entity instanceof final Sheep sheep) {
                    if (sheep.isSheared()) {
                        return 1;
                    }
                }
            }
            if (entity instanceof final Creeper creeper) {
                if (creeper.isIgnited()) {
                    return 20;
                }
            }
            if (entity instanceof final Mob mob) {
                if (mob.targetSelector.hasTasks()) {
                    return 0;
                }
            }
            if (entity instanceof final Pillager pillager) {}
        }
        if (entity instanceof ExperienceOrb) {
            return 20;
        }
        return -1;
    }
    
    public static boolean checkIfActive(final Entity entity) {
        if (UniverseConfig.disableActivationRange || entity instanceof FireworkRocketEntity || (entity instanceof ItemEntity && (entity.tickCount + entity.getId()) % 4 == 0)) {
            return true;
        }
        if (entity.defaultActivationState || entity.tickCount < 200 || !entity.isAlive() || (entity.portalProcess != null && !entity.portalProcess.hasExpired()) || entity.portalCooldown > 0) {
            return true;
        }
        if (entity instanceof final Mob mob) {
            if (mob.getLeashHolder() instanceof Player) {
                return true;
            }
        }
        boolean isActive = entity.activatedTick + ((UniverseConfig.ticksBetweenActivationRangeDelay <= 1) ? 0 : UniverseConfig.ticksBetweenActivationRangeDelay) >= MinecraftServer.currentTick;
        entity.isTemporarilyActive = false;
        if (!isActive && (MinecraftServer.currentTick - entity.activatedTick - 1L) % 20L == 0L) {
            final int immunity = checkEntityImmunities(entity);
            if (immunity >= 0) {
                entity.activatedTick = MinecraftServer.currentTick + immunity;
            }
            else {
                entity.isTemporarilyActive = true;
            }
            isActive = true;
        }
        return isActive;
    }
    
    private static boolean isEntityThatFlies(final Entity entity) {
        return ActivationRange.ENTITIES_THAT_FLY.contains(entity.getType());
    }
    
    static {
        ActivationRange.VILLAGER_PANIC_IMMUNITIES = new Activity[] { Activity.HIDE, Activity.PRE_RAID, Activity.RAID, Activity.PANIC };
        ActivationRange.maxBB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        ActivationRange.ENTITIES_THAT_FLY = (Set<EntityType<?>>)Set.of(EntityType.GHAST, (EntityType<Ghast>)EntityType.HAPPY_GHAST, (EntityType<Ghast>)EntityType.PHANTOM);
    }
}
