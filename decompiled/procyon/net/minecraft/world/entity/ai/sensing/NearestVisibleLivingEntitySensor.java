// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import java.util.Optional;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public abstract class NearestVisibleLivingEntitySensor extends Sensor<LivingEntity>
{
    protected abstract boolean isMatchingEntity(final ServerLevel p0, final LivingEntity p1, final LivingEntity p2);
    
    protected abstract MemoryModuleType<LivingEntity> getMemory();
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(this.getMemory());
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        entity.getBrain().setMemory(this.getMemory(), this.getNearestEntity(level, entity));
    }
    
    private Optional<LivingEntity> getNearestEntity(final ServerLevel level, final LivingEntity entity) {
        return this.getVisibleEntities(entity).flatMap(nearestVisibleLivingEntities -> nearestVisibleLivingEntities.findClosest(target -> this.isMatchingEntity(level, entity, target)));
    }
    
    protected Optional<NearestVisibleLivingEntities> getVisibleEntities(final LivingEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }
}
