/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.universeprojects.util.collection.lists.SimpleItemEntityList;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.item.ItemEntity;

public class NearestItemSensor
extends Sensor<Mob> {
    private static final long XZ_RANGE = 32L;
    private static final long Y_RANGE = 16L;
    public static final int MAX_DISTANCE_TO_WANTED_ITEM = 32;
    private long[] bitsBuffer = new long[0];
    private static transient /* synthetic */ String iXcvptYszv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }

    @Override
    protected void doTick(ServerLevel level, Mob entity) {
        SimpleItemEntityList entitiesOfClass = level.getItemEntitiesOfClass(entity.getBoundingBox().inflate(32.0, 16.0, 32.0), itemEntity -> itemEntity.closerThan(entity, 32.0) && entity.wantsToPickUp(level, itemEntity.getItem()));
        this.bitsBuffer = entitiesOfClass.sortByDistance(entity, this.bitsBuffer);
        ItemEntity nearest = null;
        int len = entitiesOfClass.size;
        for (int itr = 0; itr < len; ++itr) {
            ItemEntity itemEntity2 = entitiesOfClass.storage[itr];
            if (!entity.hasLineOfSight(itemEntity2)) continue;
            nearest = itemEntity2;
            break;
        }
        entity.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
    }
}

