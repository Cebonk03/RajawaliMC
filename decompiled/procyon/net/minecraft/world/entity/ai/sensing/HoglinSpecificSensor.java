// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.tags.BlockTags;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

public class HoglinSpecificSensor extends Sensor<Hoglin>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_REPELLENT, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, (MemoryModuleType<NearestVisibleLivingEntities>[])new MemoryModuleType[0]);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Hoglin entity) {
        final Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_REPELLENT, this.findNearestRepellent(level, entity));
        Optional<Piglin> optional = Optional.empty();
        int i = 0;
        final List<Hoglin> list = (List<Hoglin>)Lists.newArrayList();
        final NearestVisibleLivingEntities nearestVisibleLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
        for (final LivingEntity livingEntity : nearestVisibleLivingEntities.findAll(entity1 -> !entity1.isBaby() && (entity1 instanceof Piglin || entity1 instanceof Hoglin))) {
            if (livingEntity instanceof final Piglin piglin) {
                ++i;
                if (optional.isEmpty()) {
                    optional = Optional.of(piglin);
                }
            }
            if (livingEntity instanceof final Hoglin hoglin) {
                list.add(hoglin);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLIN, optional);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLINS, list);
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, i);
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, list.size());
    }
    
    private Optional<BlockPos> findNearestRepellent(final ServerLevel level, final Hoglin hoglin) {
        return BlockPos.findClosestMatch(hoglin.blockPosition(), 8, 4, pos -> level.getBlockState(pos).is(BlockTags.HOGLIN_REPELLENTS));
    }
}
