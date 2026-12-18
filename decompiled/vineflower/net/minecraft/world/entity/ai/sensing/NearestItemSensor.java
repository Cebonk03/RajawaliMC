package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.universeprojects.util.collection.lists.SimpleItemEntityList;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;

public class NearestItemSensor extends Sensor<Mob> {
   private static final long XZ_RANGE = 32L;
   private static final long Y_RANGE = 16L;
   public static final int MAX_DISTANCE_TO_WANTED_ITEM = 32;
   private long[] bitsBuffer = new long[0];

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
   }

   protected void doTick(ServerLevel level, Mob entity) {
      SimpleItemEntityList entitiesOfClass = level.getItemEntitiesOfClass(
         entity.getBoundingBox().inflate(32.0, 16.0, 32.0),
         itemEntityx -> itemEntityx.closerThan(entity, 32.0) && entity.wantsToPickUp(level, itemEntityx.getItem())
      );
      this.bitsBuffer = entitiesOfClass.sortByDistance(entity, this.bitsBuffer);
      ItemEntity nearest = null;
      int itr = 0;

      for (int len = entitiesOfClass.size; itr < len; itr++) {
         ItemEntity itemEntity = entitiesOfClass.storage[itr];
         if (entity.hasLineOfSight(itemEntity)) {
            nearest = itemEntity;
            break;
         }
      }

      entity.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, Optional.ofNullable(nearest));
   }
}
