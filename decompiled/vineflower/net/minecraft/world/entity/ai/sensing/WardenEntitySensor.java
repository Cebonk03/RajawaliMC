package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

public class WardenEntitySensor extends NearestLivingEntitySensor<Warden> {
   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.copyOf(Iterables.concat(super.requires(), List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
   }

   protected void doTick(ServerLevel level, Warden entity) {
      super.doTick(level, entity);
      List<LivingEntity> entities = entity.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).orElse(List.of());
      LivingEntity fallbackTarget = null;

      for (LivingEntity livingEntity : entities) {
         if (entity.canTargetEntity(livingEntity)) {
            if (livingEntity.getType() == EntityType.PLAYER) {
               entity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, livingEntity);
               return;
            }

            if (fallbackTarget == null) {
               fallbackTarget = livingEntity;
            }
         }
      }

      if (fallbackTarget != null) {
         entity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, fallbackTarget);
      } else {
         entity.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
      }
   }

   private static Optional<LivingEntity> getClosest(Warden warden, Predicate<LivingEntity> predicate) {
      return warden.getBrain()
         .getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)
         .stream()
         .flatMap(Collection::stream)
         .filter(warden::canTargetEntity)
         .filter(predicate)
         .findFirst();
   }
}
