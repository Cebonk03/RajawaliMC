// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.LivingEntity;

public class AdultSensorAnyType extends AdultSensor
{
    @Override
    protected void setNearestVisibleAdult(final LivingEntity entity, final NearestVisibleLivingEntities nearestVisibleLivingEntities) {
        final Optional<LivingEntity> optional = nearestVisibleLivingEntities.findClosest(livingEntity -> livingEntity.getType().is(EntityTypeTags.FOLLOWABLE_FRIENDLY_MOBS) && !livingEntity.isBaby());
        entity.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT, optional);
    }
}
