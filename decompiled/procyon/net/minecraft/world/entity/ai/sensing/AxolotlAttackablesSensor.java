// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.Entity;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public class AxolotlAttackablesSensor extends NearestVisibleLivingEntitySensor
{
    public static final float TARGET_DETECTION_DISTANCE = 8.0f;
    
    @Override
    protected boolean isMatchingEntity(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return this.isClose(entity, target) && target.isInWater() && (this.isHostileTarget(target) || this.isHuntTarget(entity, target)) && Sensor.isEntityAttackable(level, entity, target);
    }
    
    private boolean isHuntTarget(final LivingEntity attacker, final LivingEntity target) {
        return !attacker.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN) && target.getType().is(EntityTypeTags.AXOLOTL_HUNT_TARGETS);
    }
    
    private boolean isHostileTarget(final LivingEntity target) {
        return target.getType().is(EntityTypeTags.AXOLOTL_ALWAYS_HOSTILES);
    }
    
    private boolean isClose(final LivingEntity attacker, final LivingEntity target) {
        return target.distanceToSqr(attacker) <= 64.0;
    }
    
    @Override
    protected MemoryModuleType<LivingEntity> getMemory() {
        return MemoryModuleType.NEAREST_ATTACKABLE;
    }
}
