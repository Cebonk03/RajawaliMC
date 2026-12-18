// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.util.Unit;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class IsInWaterSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.IS_IN_WATER);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        if (entity.isInWater()) {
            entity.getBrain().setMemory(MemoryModuleType.IS_IN_WATER, Unit.INSTANCE);
        }
        else {
            entity.getBrain().eraseMemory(MemoryModuleType.IS_IN_WATER);
        }
    }
}
