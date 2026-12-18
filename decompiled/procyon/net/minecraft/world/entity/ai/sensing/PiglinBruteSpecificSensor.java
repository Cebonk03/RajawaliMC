// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.Iterator;
import net.minecraft.world.entity.ai.Brain;
import java.util.Optional;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import com.google.common.collect.Lists;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class PiglinBruteSpecificSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_VISIBLE_NEMESIS, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEARBY_ADULT_PIGLINS);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        final Brain<?> brain = entity.getBrain();
        final List<AbstractPiglin> list = (List<AbstractPiglin>)Lists.newArrayList();
        final NearestVisibleLivingEntities nearestVisibleLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
        final Optional<LivingEntity> closest = nearestVisibleLivingEntities.findClosest(closest -> closest instanceof WitherSkeleton || closest instanceof WitherBoss);
        final Class<Mob> obj = Mob.class;
        Objects.requireNonNull(obj);
        final Optional<Mob> optional = (Optional<Mob>)closest.map((Function<? super LivingEntity, ?>)obj::cast);
        for (final LivingEntity livingEntity : brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).orElse(ImmutableList.of())) {
            if (livingEntity instanceof AbstractPiglin && ((AbstractPiglin)livingEntity).isAdult()) {
                list.add((AbstractPiglin)livingEntity);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, optional);
        brain.setMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS, list);
    }
}
