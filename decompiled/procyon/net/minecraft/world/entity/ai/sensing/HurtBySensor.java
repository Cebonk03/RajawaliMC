// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class HurtBySensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.HURT_BY, (MemoryModuleType<DamageSource>)MemoryModuleType.HURT_BY_ENTITY);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        final Brain<?> brain = entity.getBrain();
        final DamageSource lastDamageSource = entity.getLastDamageSource();
        if (lastDamageSource != null) {
            brain.setMemory(MemoryModuleType.HURT_BY, entity.getLastDamageSource());
            final Entity entity2 = lastDamageSource.getEntity();
            if (entity2 instanceof final LivingEntity livingEntity) {
                brain.setMemory(MemoryModuleType.HURT_BY_ENTITY, livingEntity);
            }
        }
        else {
            brain.eraseMemory(MemoryModuleType.HURT_BY);
        }
        brain.getMemory(MemoryModuleType.HURT_BY_ENTITY).ifPresent(attacker -> {
            if (!attacker.isAlive() || attacker.level() != level) {
                brain.eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
            }
        });
    }
}
