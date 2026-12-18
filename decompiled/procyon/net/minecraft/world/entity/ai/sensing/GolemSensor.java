// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import java.util.List;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class GolemSensor extends Sensor<LivingEntity>
{
    private static final int GOLEM_SCAN_RATE = 200;
    private static final int MEMORY_TIME_TO_LIVE = 599;
    
    public GolemSensor() {
        this(200);
    }
    
    public GolemSensor(final int scanRate) {
        super(scanRate);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        checkForNearbyGolem(entity);
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_LIVING_ENTITIES);
    }
    
    public static void checkForNearbyGolem(final LivingEntity livingEntity) {
        final Optional<List<LivingEntity>> memory = livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
        if (memory.isPresent()) {
            final List<LivingEntity> entities = memory.get();
            for (int itr = 0, len = entities.size(); itr < len; ++itr) {
                if (entities.get(itr).getType().equals(EntityType.IRON_GOLEM)) {
                    golemDetected(livingEntity);
                    break;
                }
            }
        }
    }
    
    public static void golemDetected(final LivingEntity livingEntity) {
        livingEntity.getBrain().setMemoryWithExpiry(MemoryModuleType.GOLEM_DETECTED_RECENTLY, true, 599L);
    }
}
