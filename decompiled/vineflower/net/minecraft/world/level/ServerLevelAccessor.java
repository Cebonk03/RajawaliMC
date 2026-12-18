package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;

public interface ServerLevelAccessor extends LevelAccessor {
   ServerLevel getLevel();

   DifficultyInstance getCurrentDifficultyAt(BlockPos var1);

   default void addFreshEntityWithPassengers(Entity entity) {
      this.addFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
   }

   default void addFreshEntityWithPassengers(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
      entity.getSelfAndPassengers().forEach(e -> this.addFreshEntity(e, reason));
   }

   @Override
   default ServerLevel getMinecraftWorld() {
      return this.getLevel();
   }
}
