// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.UUID;
import java.util.Optional;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public class FrogAttackablesSensor extends NearestVisibleLivingEntitySensor
{
    public static final float TARGET_DETECTION_DISTANCE = 10.0f;
    
    @Override
    protected boolean isMatchingEntity(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return Frog.canEat(target) && !entity.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN) && target.closerThan(entity, 10.0) && Sensor.isEntityAttackable(level, entity, target) && !this.isUnreachableAttackTarget(entity, target);
    }
    
    private boolean isUnreachableAttackTarget(final LivingEntity attacker, final LivingEntity target) {
        final Optional<List<UUID>> list = attacker.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TONGUE_TARGETS);
        return list.isPresent() && list.get().contains(target.getUUID());
    }
    
    @Override
    protected MemoryModuleType<LivingEntity> getMemory() {
        return MemoryModuleType.NEAREST_ATTACKABLE;
    }
}
