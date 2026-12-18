// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Function;
import net.minecraft.world.item.component.KineticWeapon;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class SpearAttack extends Behavior<PathfinderMob>
{
    public static final int MIN_REPOSITION_DISTANCE = 6;
    public static final int MAX_REPOSITION_DISTANCE = 7;
    double speedModifierWhenCharging;
    double speedModifierWhenRepositioning;
    float approachDistanceSq;
    float targetInRangeRadiusSq;
    
    public SpearAttack(final double speedModifierWhenCharging, final double speedModifierWhenRepositioning, final float approachDistance, final float targetInRangeRadius) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_PRESENT));
        this.speedModifierWhenCharging = speedModifierWhenCharging;
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.approachDistanceSq = approachDistance * approachDistance;
        this.targetInRangeRadiusSq = targetInRangeRadius * targetInRangeRadius;
    }
    
    private LivingEntity getTarget(final PathfinderMob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }
    
    private boolean ableToAttack(final PathfinderMob mob) {
        return this.getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }
    
    private int getKineticWeaponUseDuration(final PathfinderMob mob) {
        return Optional.ofNullable((Object)mob.getMainHandItem().get((DataComponentType<? extends T>)DataComponents.KINETIC_WEAPON)).map((Function<? super Object, ? extends Integer>)KineticWeapon::computeDamageUseDuration).orElse(0);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob owner) {
        return owner.getBrain().getMemory(MemoryModuleType.SPEAR_STATUS).orElse(SpearStatus.APPROACH) == SpearStatus.CHARGING && this.ableToAttack(owner) && !owner.isUsingItem();
    }
    
    @Override
    protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.setAggressive(true);
        entity.getBrain().setMemory(MemoryModuleType.SPEAR_ENGAGE_TIME, this.getKineticWeaponUseDuration(entity));
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
        entity.startUsingItem(InteractionHand.MAIN_HAND);
        super.start(level, entity, gameTime);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        return entity.getBrain().getMemory(MemoryModuleType.SPEAR_ENGAGE_TIME).orElse(0) > 0 && this.ableToAttack(entity);
    }
    
    @Override
    protected void tick(final ServerLevel level, final PathfinderMob owner, final long gameTime) {
        final LivingEntity target = this.getTarget(owner);
        final double d = owner.distanceToSqr(target.getX(), target.getY(), target.getZ());
        final Entity rootVehicle = owner.getRootVehicle();
        float f = 1.0f;
        if (rootVehicle instanceof final Mob mob) {
            f = mob.chargeSpeedModifier();
        }
        final int i = owner.isPassenger() ? 2 : 0;
        owner.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        owner.getBrain().setMemory(MemoryModuleType.SPEAR_ENGAGE_TIME, owner.getBrain().getMemory(MemoryModuleType.SPEAR_ENGAGE_TIME).orElse(0) - 1);
        final Vec3 vec3 = owner.getBrain().getMemory(MemoryModuleType.SPEAR_CHARGE_POSITION).orElse(null);
        if (vec3 != null) {
            owner.getNavigation().moveTo(vec3.x, vec3.y, vec3.z, f * this.speedModifierWhenRepositioning);
            if (owner.getNavigation().isDone()) {
                owner.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
            }
        }
        else {
            owner.getNavigation().moveTo(target, f * this.speedModifierWhenCharging);
            if (d < this.targetInRangeRadiusSq || owner.getNavigation().isDone()) {
                final double squareRoot = Math.sqrt(d);
                final Vec3 posAway = LandRandomPos.getPosAway(owner, 6 + i - squareRoot, 7 + i - squareRoot, 7, target.position());
                owner.getBrain().setMemory(MemoryModuleType.SPEAR_CHARGE_POSITION, posAway);
            }
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.getNavigation().stop();
        entity.stopUsingItem();
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_CHARGE_POSITION);
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_ENGAGE_TIME);
        entity.getBrain().setMemory(MemoryModuleType.SPEAR_STATUS, SpearStatus.RETREAT);
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    public enum SpearStatus
    {
        APPROACH, 
        CHARGING, 
        RETREAT;
    }
}
