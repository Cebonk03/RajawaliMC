// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.List;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.monster.breeze.Breeze;

public class BreezeAttackEntitySensor extends NearestLivingEntitySensor<Breeze>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.copyOf(Iterables.concat((Iterable<?>)super.requires(), (Iterable<?>)List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Breeze entity) {
        super.doTick(level, entity);
        entity.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream().flatMap((Function<? super List<LivingEntity>, ? extends Stream<?>>)Collection::stream).filter((Predicate<? super Object>)EntitySelector.NO_CREATIVE_OR_SPECTATOR).filter(livingEntity -> Sensor.isEntityAttackable(level, entity, livingEntity)).findFirst().ifPresentOrElse(livingEntity -> entity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, livingEntity), () -> entity.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE));
    }
}
