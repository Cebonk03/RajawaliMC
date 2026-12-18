/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.Sensor;

public class VillagerBabiesSensor
extends Sensor<LivingEntity> {
    private static transient /* synthetic */ String GgPEzzXPXW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.VISIBLE_VILLAGER_BABIES);
    }

    @Override
    protected void doTick(ServerLevel level, LivingEntity entity) {
        entity.getBrain().setMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES, this.getNearestVillagerBabies(entity));
    }

    private List<LivingEntity> getNearestVillagerBabies(LivingEntity livingEntity) {
        NearestVisibleLivingEntities visibleEntities = this.getVisibleEntities(livingEntity);
        SimpleEntityList<LivingEntity> babies = new SimpleEntityList<LivingEntity>();
        List<LivingEntity> nearbyEntities = visibleEntities.nearbyEntities;
        int len = nearbyEntities.size();
        for (int itr = 0; itr < len; ++itr) {
            LivingEntity target = nearbyEntities.get(itr);
            if (target.getType() != EntityType.VILLAGER || !target.isBaby || !visibleEntities.lineOfSightTest.test(target)) continue;
            babies.add(target);
        }
        return babies;
    }

    private boolean isVillagerBaby(LivingEntity livingEntity) {
        return livingEntity.getType() == EntityType.VILLAGER && livingEntity.isBaby();
    }

    private NearestVisibleLivingEntities getVisibleEntities(LivingEntity livingEntity) {
        return livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
    }
}

