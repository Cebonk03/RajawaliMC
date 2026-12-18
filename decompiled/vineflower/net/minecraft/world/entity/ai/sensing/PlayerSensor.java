package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;

public class PlayerSensor extends Sensor<LivingEntity> {
   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(
         MemoryModuleType.NEAREST_PLAYERS,
         MemoryModuleType.NEAREST_VISIBLE_PLAYER,
         MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
         MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS
      );
   }

   @Override
   protected void doTick(ServerLevel level, LivingEntity entity) {
      List<Player> list = new ArrayList<>();

      for (Player player : level.players()) {
         if (EntitySelector.NO_SPECTATORS.test(player) && entity.closerThan(player, this.getFollowDistance(entity))) {
            list.add(player);
         }
      }

      list.sort(Comparator.comparingDouble(entity::distanceToSqr));
      Brain<?> brain = entity.getBrain();
      brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, list);
      List<Player> list1 = new ArrayList<>();
      List<Player> list2 = new ArrayList<>();

      for (Player player : list) {
         if (isEntityTargetable(level, entity, player)) {
            list1.add(player);
            if (isEntityAttackable(level, entity, player)) {
               list2.add(player);
            }
         }
      }

      brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, list1.isEmpty() ? null : list1.get(0));
      brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, list2);
      brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, list2.isEmpty() ? null : list2.get(0));
   }

   protected double getFollowDistance(LivingEntity entity) {
      return entity.getAttributeValue(Attributes.FOLLOW_RANGE);
   }
}
