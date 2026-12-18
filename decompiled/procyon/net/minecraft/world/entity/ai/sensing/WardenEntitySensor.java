// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Objects;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.List;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.monster.warden.Warden;

public class WardenEntitySensor extends NearestLivingEntitySensor<Warden>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.copyOf(Iterables.concat((Iterable<?>)super.requires(), (Iterable<?>)List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Warden entity) {
        super.doTick(level, entity);
        final List<LivingEntity> entities = entity.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).orElse(List.of());
        LivingEntity fallbackTarget = null;
        for (final LivingEntity livingEntity : entities) {
            if (entity.canTargetEntity(livingEntity)) {
                if (livingEntity.getType() == EntityType.PLAYER) {
                    entity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, livingEntity);
                    return;
                }
                if (fallbackTarget != null) {
                    continue;
                }
                fallbackTarget = livingEntity;
            }
        }
        if (fallbackTarget != null) {
            entity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, fallbackTarget);
        }
        else {
            entity.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        }
    }
    
    private static Optional<LivingEntity> getClosest(final Warden warden, final Predicate<LivingEntity> predicate) {
        final Stream<Object> flatMap = warden.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream().flatMap((Function<? super List<LivingEntity>, ? extends Stream<?>>)Collection::stream);
        Objects.requireNonNull(warden);
        return flatMap.filter((Predicate<? super Object>)warden::canTargetEntity).filter((Predicate<? super LivingEntity>)predicate).findFirst();
    }
}
