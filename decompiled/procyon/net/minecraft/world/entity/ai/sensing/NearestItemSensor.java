// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.LivingEntity;
import com.universeprojects.util.collection.lists.SimpleItemEntityList;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.Mob;

public class NearestItemSensor extends Sensor<Mob>
{
    private static final long XZ_RANGE = 32L;
    private static final long Y_RANGE = 16L;
    public static final int MAX_DISTANCE_TO_WANTED_ITEM = 32;
    private long[] bitsBuffer;
    
    public NearestItemSensor() {
        this.bitsBuffer = new long[0];
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Mob entity) {
        ItemEntity itemEntity = null;
        final SimpleItemEntityList entitiesOfClass = level.getItemEntitiesOfClass(entity.getBoundingBox().inflate(32.0, 16.0, 32.0), itemEntity -> itemEntity.closerThan(entity, 32.0) && entity.wantsToPickUp(level, itemEntity.getItem()));
        this.bitsBuffer = entitiesOfClass.sortByDistance(entity, this.bitsBuffer);
        ItemEntity nearest = null;
        for (int itr = 0, len = entitiesOfClass.size; itr < len; ++itr) {
            itemEntity = entitiesOfClass.storage[itr];
            if (entity.hasLineOfSight(itemEntity)) {
                nearest = itemEntity;
                break;
            }
        }
        entity.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, (Optional<? extends ItemEntity>)Optional.ofNullable(nearest));
    }
}
