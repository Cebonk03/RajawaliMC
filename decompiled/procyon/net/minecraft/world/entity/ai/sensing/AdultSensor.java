// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class AdultSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_ADULT, (MemoryModuleType<LivingEntity>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).ifPresent(nearestVisibleLivingEntities -> this.setNearestVisibleAdult(entity, nearestVisibleLivingEntities));
    }
    
    protected void setNearestVisibleAdult(final LivingEntity entity, final NearestVisibleLivingEntities nearestVisibleLivingEntities) {
        final Optional<LivingEntity> optional = nearestVisibleLivingEntities.findClosest(livingEntity -> livingEntity.getType() == entity.getType() && !livingEntity.isBaby());
        entity.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT, optional);
    }
}
