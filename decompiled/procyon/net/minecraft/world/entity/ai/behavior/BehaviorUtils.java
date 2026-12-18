// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.PathfinderMob;
import java.util.UUID;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.entity.Mob;
import com.universeprojects.util.pos.PositionUtil;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import java.util.Optional;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.LivingEntity;

public class BehaviorUtils
{
    private BehaviorUtils() {
    }
    
    public static void lockGazeAndWalkToEachOther(final LivingEntity firstEntity, final LivingEntity secondEntity, final float speed, final int distance) {
        lookAtEachOther(firstEntity, secondEntity);
        setWalkAndLookTargetMemoriesToEachOther(firstEntity, secondEntity, speed, distance);
    }
    
    public static boolean entityIsVisible(final Brain<?> brain, final LivingEntity target) {
        final Optional<NearestVisibleLivingEntities> memory = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        return memory.isPresent() && memory.get().contains(target);
    }
    
    public static boolean targetIsValid(final Brain<?> brain, final MemoryModuleType<? extends LivingEntity> memoryType, final EntityType<?> entityType) {
        return targetIsValid(brain, memoryType, entity -> entity.getType() == entityType);
    }
    
    private static boolean targetIsValid(final Brain<?> brain, final MemoryModuleType<? extends LivingEntity> memoryType, final Predicate<LivingEntity> livingPredicate) {
        return brain.getMemory(memoryType).filter(livingPredicate).filter(LivingEntity::isAlive).filter(entity -> entityIsVisible(brain, entity)).isPresent();
    }
    
    private static void lookAtEachOther(final LivingEntity firstEntity, final LivingEntity secondEntity) {
        lookAtEntity(firstEntity, secondEntity);
        lookAtEntity(secondEntity, firstEntity);
    }
    
    public static void lookAtEntity(final LivingEntity entity, final LivingEntity target) {
        entity.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
    }
    
    private static void setWalkAndLookTargetMemoriesToEachOther(final LivingEntity firstEntity, final LivingEntity secondEntity, final float speed, final int distance) {
        setWalkAndLookTargetMemories(firstEntity, secondEntity, speed, distance);
        setWalkAndLookTargetMemories(secondEntity, firstEntity, speed, distance);
    }
    
    public static void setWalkAndLookTargetMemories(final LivingEntity livingEntity, final Entity target, final float speed, final int distance) {
        setWalkAndLookTargetMemories(livingEntity, new EntityTracker(target, true), speed, distance);
    }
    
    public static void setWalkAndLookTargetMemories(final LivingEntity livingEntity, final BlockPos pos, final float speed, final int distance) {
        setWalkAndLookTargetMemories(livingEntity, new BlockPosTracker(pos), speed, distance);
    }
    
    public static void setWalkAndLookTargetMemories(final LivingEntity entity, final PositionTracker positionTracker, final float speedModifier, final int closeEnoughDist) {
        final WalkTarget walkTarget = new WalkTarget(positionTracker, speedModifier, closeEnoughDist);
        entity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, positionTracker);
        entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, walkTarget);
    }
    
    public static void throwItem(final LivingEntity livingEntity, final ItemStack stack, final Vec3 offset) {
        final Vec3 vec3 = new Vec3(0.30000001192092896, 0.30000001192092896, 0.30000001192092896);
        throwItem(livingEntity, stack, offset, vec3, 0.3f);
    }
    
    public static void throwItem(final LivingEntity entity, final ItemStack stack, final Vec3 offset, final Vec3 speedMultiplier, final float yOffset) {
        if (stack.isEmpty()) {
            return;
        }
        final double d = entity.getEyeY() - yOffset;
        final ItemEntity itemEntity = new ItemEntity(entity.level(), entity.getX(), d, entity.getZ(), stack);
        itemEntity.setThrower(entity);
        Vec3 vec3 = offset.subtract(entity.position());
        vec3 = vec3.normalize().multiply(speedMultiplier.x, speedMultiplier.y, speedMultiplier.z);
        itemEntity.setDeltaMovement(vec3);
        itemEntity.setDefaultPickUpDelay();
        final EntityDropItemEvent event = new EntityDropItemEvent(entity.getBukkitEntity(), (Item)itemEntity.getBukkitEntity());
        itemEntity.level().getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        entity.level().addFreshEntity(itemEntity);
    }
    
    public static SectionPos findSectionClosestToVillage(final ServerLevel level, final SectionPos sectionPos, final int radius) {
        final int sections = level.sectionsToVillage(sectionPos);
        SectionPos closestSection = sectionPos;
        int closestDistance = sections;
        for (final SectionPos sectionPosition : PositionUtil.cube(sectionPos, radius)) {
            final int distance = level.sectionsToVillage(sectionPosition);
            if (distance < closestDistance) {
                closestDistance = distance;
                closestSection = sectionPosition;
            }
        }
        return closestSection;
    }
    
    public static boolean isWithinAttackRange(final Mob mob, final LivingEntity target, final int cooldown) {
        final net.minecraft.world.item.Item item = mob.getMainHandItem().getItem();
        if (item instanceof final ProjectileWeaponItem projectileWeaponItem) {
            if (mob.canUseNonMeleeWeapon(mob.getMainHandItem())) {
                final int i = projectileWeaponItem.getDefaultProjectileRange() - cooldown;
                return mob.closerThan(target, i);
            }
        }
        return mob.isWithinMeleeAttackRange(target);
    }
    
    public static boolean isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(final LivingEntity livingEntity, final LivingEntity target, final double distance) {
        final Optional<LivingEntity> memory = livingEntity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        if (memory.isEmpty()) {
            return false;
        }
        final double d = livingEntity.distanceToSqr(memory.get().position());
        final double d2 = livingEntity.distanceToSqr(target.position());
        return d2 > d + distance * distance;
    }
    
    public static boolean canSee(final LivingEntity livingEntity, final LivingEntity target) {
        final Brain<?> brain = livingEntity.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES) && brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get().contains(target);
    }
    
    public static LivingEntity getNearestTarget(final LivingEntity centerEntity, final Optional<LivingEntity> optionalEntity, final LivingEntity livingEntity) {
        return optionalEntity.isEmpty() ? livingEntity : getTargetNearestMe(centerEntity, optionalEntity.get(), livingEntity);
    }
    
    public static LivingEntity getTargetNearestMe(final LivingEntity centerEntity, final LivingEntity livingEntity1, final LivingEntity livingEntity2) {
        final Vec3 vec3 = livingEntity1.position();
        final Vec3 vec4 = livingEntity2.position();
        return (centerEntity.distanceToSqr(vec3) < centerEntity.distanceToSqr(vec4)) ? livingEntity1 : livingEntity2;
    }
    
    public static Optional<LivingEntity> getLivingEntityFromUUIDMemory(final LivingEntity livingEntity, final MemoryModuleType<UUID> targetMemory) {
        final Optional<UUID> memory = livingEntity.getBrain().getMemory(targetMemory);
        return memory.map(identifier -> livingEntity.level().getEntity(identifier)).map(entity -> {
            Object o;
            if (entity instanceof LivingEntity) {
                final LivingEntity livingEntity2 = (LivingEntity)(o = entity);
            }
            else {
                o = null;
            }
            return o;
        });
    }
    
    public static Vec3 getRandomSwimmablePos(final PathfinderMob pathfinder, final int radius, final int verticalDistance) {
        Vec3 pos = DefaultRandomPos.getPos(pathfinder, radius, verticalDistance);
        for (int i = 0; pos != null && !pathfinder.level().getBlockState(BlockPos.containing(pos)).isPathfindable(PathComputationType.WATER) && i++ < 10; pos = DefaultRandomPos.getPos(pathfinder, radius, verticalDistance)) {}
        return pos;
    }
    
    public static boolean isBreeding(final LivingEntity entity) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }
}
