// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.EntityType;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class VillagerBabiesSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.VISIBLE_VILLAGER_BABIES);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        entity.getBrain().setMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES, this.getNearestVillagerBabies(entity));
    }
    
    private List<LivingEntity> getNearestVillagerBabies(final LivingEntity livingEntity) {
        final NearestVisibleLivingEntities visibleEntities = this.getVisibleEntities(livingEntity);
        final SimpleEntityList<LivingEntity> babies = new SimpleEntityList<LivingEntity>();
        final List<LivingEntity> nearbyEntities = visibleEntities.nearbyEntities;
        for (int itr = 0, len = nearbyEntities.size(); itr < len; ++itr) {
            final LivingEntity target = nearbyEntities.get(itr);
            if (target.getType() == EntityType.VILLAGER && target.isBaby && visibleEntities.lineOfSightTest.test(target)) {
                babies.add(target);
            }
        }
        return babies;
    }
    
    private boolean isVillagerBaby(final LivingEntity livingEntity) {
        return livingEntity.getType() == EntityType.VILLAGER && livingEntity.isBaby();
    }
    
    private NearestVisibleLivingEntities getVisibleEntities(final LivingEntity livingEntity) {
        return livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
    }
}
