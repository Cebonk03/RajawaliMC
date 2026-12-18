// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class SpearRetreat extends Behavior<PathfinderMob>
{
    public static final int MIN_COOLDOWN_DISTANCE = 9;
    public static final int MAX_COOLDOWN_DISTANCE = 11;
    public static final int MAX_FLEEING_TIME = 100;
    double speedModifierWhenRepositioning;
    
    public SpearRetreat(final double speedModifierWhenRepositioning) {
        super(Map.of(MemoryModuleType.SPEAR_STATUS, MemoryStatus.VALUE_PRESENT), 100);
        this.speedModifierWhenRepositioning = speedModifierWhenRepositioning;
    }
    
    private LivingEntity getTarget(final PathfinderMob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }
    
    private boolean ableToAttack(final PathfinderMob mob) {
        return this.getTarget(mob) != null && mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob owner) {
        if (!this.ableToAttack(owner) || owner.isUsingItem()) {
            return false;
        }
        if (owner.getBrain().getMemory(MemoryModuleType.SPEAR_STATUS).orElse(SpearAttack.SpearStatus.APPROACH) != SpearAttack.SpearStatus.RETREAT) {
            return false;
        }
        final LivingEntity target = this.getTarget(owner);
        final double d = owner.distanceToSqr(target.getX(), target.getY(), target.getZ());
        final int i = owner.isPassenger() ? 2 : 0;
        final double squareRoot = Math.sqrt(d);
        final Vec3 posAway = LandRandomPos.getPosAway(owner, Math.max(0.0, 9 + i - squareRoot), Math.max(1.0, 11 + i - squareRoot), 7, target.position());
        if (posAway == null) {
            return false;
        }
        owner.getBrain().setMemory(MemoryModuleType.SPEAR_FLEEING_POSITION, posAway);
        return true;
    }
    
    @Override
    protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.setAggressive(true);
        entity.getBrain().setMemory(MemoryModuleType.SPEAR_FLEEING_TIME, 0);
        super.start(level, entity, gameTime);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        return entity.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_TIME).orElse(100) < 100 && entity.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_POSITION).isPresent() && !entity.getNavigation().isDone() && this.ableToAttack(entity);
    }
    
    @Override
    protected void tick(final ServerLevel level, final PathfinderMob owner, final long gameTime) {
        final LivingEntity target = this.getTarget(owner);
        final Entity rootVehicle = owner.getRootVehicle();
        float chargeSpeedModifier;
        if (rootVehicle instanceof final Mob mob) {
            chargeSpeedModifier = mob.chargeSpeedModifier();
        }
        else {
            chargeSpeedModifier = 1.0f;
        }
        final float f = chargeSpeedModifier;
        owner.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        owner.getBrain().setMemory(MemoryModuleType.SPEAR_FLEEING_TIME, owner.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_TIME).orElse(0) + 1);
        owner.getBrain().getMemory(MemoryModuleType.SPEAR_FLEEING_POSITION).ifPresent(vec3 -> owner.getNavigation().moveTo(vec3.x, vec3.y, vec3.z, f * this.speedModifierWhenRepositioning));
    }
    
    @Override
    protected void stop(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        entity.getNavigation().stop();
        entity.setAggressive(false);
        entity.stopUsingItem();
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_FLEEING_TIME);
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_FLEEING_POSITION);
        entity.getBrain().eraseMemory(MemoryModuleType.SPEAR_STATUS);
    }
}
