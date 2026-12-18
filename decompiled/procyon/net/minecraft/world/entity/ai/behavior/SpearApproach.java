// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class SpearApproach extends Behavior<PathfinderMob>
{
    double speedModifierWhenRepositioning;
    float approachDistanceSq;
    
    public SpearApproach(final double speedModifierWhenRepositioning, final float approachDistance) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_ABSENT));
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
        this.approachDistanceSq = approachDistance * approachDistance;
    }
    
    private boolean ableToAttack(final PathfinderMob mob) {
        return this.getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob owner) {
        return this.ableToAttack(owner) && !owner.isUsingItem();
    }
    
    @Override
    protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.setAggressive(true);
        entity.getBrain().setMemory(MemoryModuleType.SPEAR_STATUS, SpearAttack.SpearStatus.APPROACH);
        super.start(level, entity, gameTime);
    }
    
    private LivingEntity getTarget(final PathfinderMob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        return this.ableToAttack(entity) && this.farEnough(entity);
    }
    
    private boolean farEnough(final PathfinderMob mob) {
        final LivingEntity target = this.getTarget(mob);
        final double d = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        return d > this.approachDistanceSq;
    }
    
    @Override
    protected void tick(final ServerLevel level, final PathfinderMob owner, final long gameTime) {
        final LivingEntity target = this.getTarget(owner);
        final Entity rootVehicle = owner.getRootVehicle();
        float f = 1.0f;
        if (rootVehicle instanceof final Mob mob) {
            f = mob.chargeSpeedModifier();
        }
        owner.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        owner.getNavigation().moveTo(target, f * this.speedModifierWhenRepositioning);
    }
    
    @Override
    protected void stop(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.getNavigation().stop();
        entity.getBrain().setMemory(MemoryModuleType.SPEAR_STATUS, SpearAttack.SpearStatus.CHARGING);
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
}
