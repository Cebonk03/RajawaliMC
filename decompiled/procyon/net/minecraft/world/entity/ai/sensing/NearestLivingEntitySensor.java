// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.ai.Brain;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import java.util.List;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class NearestLivingEntitySensor<T extends LivingEntity> extends Sensor<T>
{
    private long[] bitsBuffer;
    
    public NearestLivingEntitySensor() {
        this.bitsBuffer = new long[0];
    }
    
    @Override
    protected void doTick(final ServerLevel level, final T entity) {
        final double attributeValue = entity.getAttributeValue(Attributes.FOLLOW_RANGE);
        final AABB aabb = entity.getBoundingBox().inflate(attributeValue, attributeValue, attributeValue);
        final SimpleEntityList<LivingEntity> entitiesOfClass = level.getEntitiesOfClass(LivingEntity.class, aabb, matchableEntity -> matchableEntity != entity && matchableEntity.isAlive());
        this.bitsBuffer = entitiesOfClass.sortByDistance(entity, this.bitsBuffer);
        final Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES, entitiesOfClass);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, new NearestVisibleLivingEntities(level, entity, entitiesOfClass));
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<List<LivingEntity>>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }
}
