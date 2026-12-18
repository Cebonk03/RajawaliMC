// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.universeprojects.config.UniverseConfig;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import java.util.Collection;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

public final class ProjectileUtil
{
    public static final float DEFAULT_ENTITY_HIT_RESULT_MARGIN = 0.3f;
    
    public static HitResult getHitResultOnMoveVector(final Entity projectile, final Predicate<Entity> filter) {
        final Vec3 deltaMovement = projectile.getDeltaMovement();
        final Level level = projectile.level();
        final Vec3 vec3 = projectile.position();
        return getHitResult(vec3, projectile, filter, deltaMovement, level, computeMargin(projectile), ClipContext.Block.COLLIDER);
    }
    
    public static Either<BlockHitResult, Collection<EntityHitResult>> getHitEntitiesAlong(final Entity attacker, final AttackRange attackRange, final Predicate<Entity> filter, final ClipContext.Block clipContext) {
        final Vec3 headLookAngle = attacker.getHeadLookAngle();
        final Vec3 eyePosition = attacker.getEyePosition();
        final Vec3 vec3 = eyePosition.add(headLookAngle.scale(attackRange.effectiveMinRange(attacker)));
        final double d = attacker.getKnownMovement().dot(headLookAngle);
        final Vec3 vec4 = eyePosition.add(headLookAngle.scale(attackRange.effectiveMaxRange(attacker) + Math.max(0.0, d)));
        return getHitEntitiesAlong(attacker, eyePosition, vec3, filter, vec4, attackRange.hitboxMargin(), clipContext);
    }
    
    public static HitResult getHitResultOnMoveVector(final Entity projectile, final Predicate<Entity> filter, final ClipContext.Block clipContext) {
        final Vec3 deltaMovement = projectile.getDeltaMovement();
        final Level level = projectile.level();
        final Vec3 vec3 = projectile.position();
        return getHitResult(vec3, projectile, filter, deltaMovement, level, computeMargin(projectile), clipContext);
    }
    
    public static HitResult getHitResultOnViewVector(final Entity source, final Predicate<Entity> filter, final double scale) {
        final Vec3 vec3 = source.getViewVector(0.0f).scale(scale);
        final Level level = source.level();
        final Vec3 eyePosition = source.getEyePosition();
        return getHitResult(eyePosition, source, filter, vec3, level, 0.0f, ClipContext.Block.COLLIDER);
    }
    
    private static HitResult getHitResult(final Vec3 pos, final Entity source, final Predicate<Entity> filter, final Vec3 deltaMovement, final Level level, final float margin, final ClipContext.Block clipContext) {
        Vec3 vec3 = pos.add(deltaMovement);
        HitResult hitResult = level.clipIncludingBorder(new ClipContext(pos, vec3, clipContext, ClipContext.Fluid.NONE, source));
        if (hitResult.getType() != HitResult.Type.MISS) {
            vec3 = hitResult.getLocation();
        }
        final HitResult entityHitResult = getEntityHitResult(level, source, pos, vec3, source.getBoundingBox().expandTowards(deltaMovement).inflate(1.0), filter, margin);
        if (entityHitResult != null) {
            hitResult = entityHitResult;
        }
        return hitResult;
    }
    
    private static Either<BlockHitResult, Collection<EntityHitResult>> getHitEntitiesAlong(final Entity source, final Vec3 startVec, final Vec3 minReachVec, final Predicate<Entity> filter, Vec3 maxReachVec, final float margin, final ClipContext.Block clipContext) {
        final Level level = source.level();
        final BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(startVec, maxReachVec, clipContext, ClipContext.Fluid.NONE, source));
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            maxReachVec = blockHitResult.getLocation();
            if (startVec.distanceToSqr(maxReachVec) < startVec.distanceToSqr(minReachVec)) {
                return Either.left(blockHitResult);
            }
        }
        final AABB aabb = AABB.ofSize(minReachVec, margin, margin, margin).expandTowards(maxReachVec.subtract(minReachVec)).inflate(1.0);
        final Collection<EntityHitResult> manyEntityHitResult = getManyEntityHitResult(level, source, minReachVec, maxReachVec, aabb, filter, margin, clipContext, true);
        return manyEntityHitResult.isEmpty() ? Either.left(blockHitResult) : Either.right(manyEntityHitResult);
    }
    
    public static EntityHitResult getEntityHitResult(final Entity source, final Vec3 startVec, final Vec3 endVec, final AABB boundingBox, final Predicate<Entity> filter, final double distance) {
        final Level level = source.level();
        double d = distance;
        Entity entity = null;
        Vec3 vec3 = null;
        for (final Entity entity2 : level.getEntities(source, boundingBox, filter)) {
            final AABB aabb = entity2.getBoundingBox().inflate(entity2.getPickRadius());
            final Optional<Vec3> optional = aabb.clip(startVec, endVec);
            if (aabb.contains(startVec)) {
                if (d < 0.0) {
                    continue;
                }
                entity = entity2;
                vec3 = optional.orElse(startVec);
                d = 0.0;
            }
            else {
                if (!optional.isPresent()) {
                    continue;
                }
                final Vec3 vec4 = optional.get();
                final double d2 = startVec.distanceToSqr(vec4);
                if (d2 >= d && d != 0.0) {
                    continue;
                }
                if (entity2.getRootVehicle() == source.getRootVehicle()) {
                    if (d != 0.0) {
                        continue;
                    }
                    entity = entity2;
                    vec3 = vec4;
                }
                else {
                    entity = entity2;
                    vec3 = vec4;
                    d = d2;
                }
            }
        }
        return (entity == null) ? null : new EntityHitResult(entity, vec3);
    }
    
    public static EntityHitResult getEntityHitResult(final Level level, final Projectile source, final Vec3 startVec, final Vec3 endVec, final AABB boundingBox, final Predicate<Entity> filter) {
        return getEntityHitResult(level, source, startVec, endVec, boundingBox, filter, computeMargin(source));
    }
    
    public static float computeMargin(final Entity entity) {
        return UniverseConfig.disableProjectileMarginExpansion ? 0.3f : Math.max(0.0f, Math.min(0.3f, (entity.tickCount - 2) / 20.0f));
    }
    
    public static EntityHitResult getEntityHitResult(final Level level, final Entity source, final Vec3 startVec, final Vec3 endVec, final AABB boundingBox, final Predicate<Entity> filter, final float margin) {
        double d = Double.MAX_VALUE;
        Optional<Vec3> optional = Optional.empty();
        Entity entity = null;
        final List<Entity> ret = new ObjectArrayList<Entity>();
        level.moonrise$getEntityLookup().getProjectile(source, boundingBox, ret, filter);
        PlatformHooks.get().addToGetEntities(level, source, boundingBox, filter, ret);
        for (final Entity entity2 : ret) {
            double inflationX = margin;
            double inflationY = margin;
            double inflationZ = margin;
            if (entity2.customHitBox) {
                inflationX *= entity2.customHitBoxX;
                inflationY *= entity2.customHitBoxY;
                inflationZ *= entity2.customHitBoxZ;
            }
            else if (source.customProjectileBox) {
                inflationX *= source.customProjectileBoxX;
                inflationY *= source.customProjectileBoxY;
                inflationZ *= source.customProjectileBoxZ;
            }
            final AABB aabb = entity2.getBoundingBox().inflate(inflationX, inflationY, inflationZ);
            final Optional<Vec3> optional2 = aabb.clip(startVec, endVec);
            if (optional2.isPresent()) {
                final double d2 = startVec.distanceToSqr(optional2.get());
                if (d2 >= d) {
                    continue;
                }
                entity = entity2;
                d = d2;
                optional = optional2;
            }
        }
        return (entity == null) ? null : new EntityHitResult(entity, optional.get());
    }
    
    public static Collection<EntityHitResult> getManyEntityHitResult(final Level level, final Entity source, final Vec3 startVec, final Vec3 endVec, final AABB boundingBox, final Predicate<Entity> filter, final boolean includeFromEntity) {
        return getManyEntityHitResult(level, source, startVec, endVec, boundingBox, filter, computeMargin(source), ClipContext.Block.COLLIDER, includeFromEntity);
    }
    
    public static Collection<EntityHitResult> getManyEntityHitResult(final Level level, final Entity source, final Vec3 startVec, final Vec3 endVec, final AABB boundingBox, final Predicate<Entity> filter, final float margin, final ClipContext.Block clipType, final boolean includeFromEntity) {
        final List<EntityHitResult> list = new ArrayList<EntityHitResult>();
        for (final Entity entity : level.getEntities(source, boundingBox, filter)) {
            final AABB boundingBox2 = entity.getBoundingBox();
            if (includeFromEntity && boundingBox2.contains(startVec)) {
                list.add(new EntityHitResult(entity, startVec));
            }
            else {
                final Optional<Vec3> optional = boundingBox2.clip(startVec, endVec);
                if (optional.isPresent()) {
                    list.add(new EntityHitResult(entity, optional.get()));
                }
                else {
                    if (margin <= 0.0) {
                        continue;
                    }
                    final Optional<Vec3> optional2 = boundingBox2.inflate(margin).clip(startVec, endVec);
                    if (optional2.isEmpty()) {
                        continue;
                    }
                    final Vec3 vec3 = optional2.get();
                    Vec3 center = boundingBox2.getCenter();
                    final BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(vec3, center, clipType, ClipContext.Fluid.NONE, source));
                    if (blockHitResult.getType() != HitResult.Type.MISS) {
                        center = blockHitResult.getLocation();
                    }
                    final Optional<Vec3> optional3 = entity.getBoundingBox().clip(vec3, center);
                    if (!optional3.isPresent()) {
                        continue;
                    }
                    list.add(new EntityHitResult(entity, optional3.get()));
                }
            }
        }
        return list;
    }
    
    public static void rotateTowardsMovement(final Entity projectile, final float rotationSpeed) {
        final Vec3 deltaMovement = projectile.getDeltaMovement();
        if (deltaMovement.lengthSqr() != 0.0) {
            final double d = deltaMovement.horizontalDistance();
            projectile.setYRot((float)(Mth.atan2(deltaMovement.z, deltaMovement.x) * 180.0 / 3.1415927410125732) + 90.0f);
            projectile.setXRot((float)(Mth.atan2(d, deltaMovement.y) * 180.0 / 3.1415927410125732) - 90.0f);
            while (projectile.getXRot() - projectile.xRotO < -180.0f) {
                projectile.xRotO -= 360.0f;
            }
            while (projectile.getXRot() - projectile.xRotO >= 180.0f) {
                projectile.xRotO += 360.0f;
            }
            while (projectile.getYRot() - projectile.yRotO < -180.0f) {
                projectile.yRotO -= 360.0f;
            }
            while (projectile.getYRot() - projectile.yRotO >= 180.0f) {
                projectile.yRotO += 360.0f;
            }
            projectile.setXRot(Mth.lerp(rotationSpeed, projectile.xRotO, projectile.getXRot()));
            projectile.setYRot(Mth.lerp(rotationSpeed, projectile.yRotO, projectile.getYRot()));
        }
    }
    
    public static InteractionHand getWeaponHoldingHand(final LivingEntity shooter, final Item weapon) {
        return shooter.getMainHandItem().is(weapon) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }
    
    public static AbstractArrow getMobArrow(final LivingEntity shooter, final ItemStack arrow, final float velocity, final ItemStack weapon) {
        final ArrowItem arrowItem = (ArrowItem)((arrow.getItem() instanceof ArrowItem) ? arrow.getItem() : Items.ARROW);
        final AbstractArrow abstractArrow = arrowItem.createArrow(shooter.level(), arrow, shooter, weapon);
        abstractArrow.setBaseDamageFromMob(velocity);
        return abstractArrow;
    }
}
