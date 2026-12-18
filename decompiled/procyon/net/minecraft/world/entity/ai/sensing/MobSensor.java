// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Optional;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.LivingEntity;

public class MobSensor<T extends LivingEntity> extends Sensor<T>
{
    private final BiPredicate<T, LivingEntity> mobTest;
    private final Predicate<T> readyTest;
    private final MemoryModuleType<Boolean> toSet;
    private final int memoryTimeToLive;
    
    public MobSensor(final int scanRate, final BiPredicate<T, LivingEntity> mobTest, final Predicate<T> readyTest, final MemoryModuleType<Boolean> toSet, final int memoryTimeToLive) {
        super(scanRate);
        this.mobTest = mobTest;
        this.readyTest = readyTest;
        this.toSet = toSet;
        this.memoryTimeToLive = memoryTimeToLive;
    }
    
    @Override
    protected void doTick(final ServerLevel level, final T entity) {
        if (!this.readyTest.test(entity)) {
            this.clearMemory(entity);
        }
        else {
            this.checkForMobsNearby(entity);
        }
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)Set.of(MemoryModuleType.NEAREST_LIVING_ENTITIES);
    }
    
    public void checkForMobsNearby(final T sensingEntity) {
        final Optional<List<LivingEntity>> memory = sensingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
        if (memory.isPresent()) {
            final List<LivingEntity> nearestLivingEntities = memory.get();
            for (int itr = 0, len = nearestLivingEntities.size(); itr < len; ++itr) {
                if (this.mobTest.test(sensingEntity, nearestLivingEntities.get(itr))) {
                    sensingEntity.getBrain().setMemoryWithExpiry(this.toSet, true, this.memoryTimeToLive);
                    break;
                }
            }
        }
    }
    
    public void mobDetected(final T sensingEntity) {
        sensingEntity.getBrain().setMemoryWithExpiry(this.toSet, true, this.memoryTimeToLive);
    }
    
    public void clearMemory(final T sensingEntity) {
        sensingEntity.getBrain().eraseMemory(this.toSet);
    }
}
