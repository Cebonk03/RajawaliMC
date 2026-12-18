package net.minecraft.world.level.block.entity.trialspawner;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public interface PlayerDetector {
   PlayerDetector NO_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
      List<UUID> playerUUIDs = new ArrayList<>();
      List<? extends Player> players = selector.getPlayers(
         world,
         player -> !player.isCreative()
            && !player.isSpectator()
            && player.blockPosition().closerThan(center, radius)
            && (!spawner || inLineOfSight(world, center.getCenter(), player.getEyePosition()))
      );
      int itr = 0;

      for (int len = players.size(); itr < len; itr++) {
         playerUUIDs.add(players.get(itr).getUUID());
      }

      return playerUUIDs;
   };
   PlayerDetector INCLUDING_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
      List<UUID> playerUUIDs = new ArrayList<>();
      List<? extends Player> players = selector.getPlayers(
         world,
         player -> player.blockPosition().closerThan(center, radius)
            && !player.isSpectator()
            && (!spawner || inLineOfSight(world, center.getCenter(), player.getEyePosition()))
      );
      int itr = 0;

      for (int len = players.size(); itr < len; itr++) {
         playerUUIDs.add(players.get(itr).getUUID());
      }

      return playerUUIDs;
   };
   PlayerDetector SHEEP = (level, entitySelector, pos, maxDistance, requireLineOfSight) -> {
      AABB aabb = new AABB(pos).inflate(maxDistance);
      List<UUID> sheepUUIDs = new ArrayList<>();
      List<? extends Entity> sheepEntities = entitySelector.getEntities(level, EntityType.SHEEP, aabb, LivingEntity::isAlive);
      int itr = 0;

      for (int len = sheepEntities.size(); itr < len; itr++) {
         Entity entity = sheepEntities.get(itr);
         if (!requireLineOfSight || inLineOfSight(level, pos.getCenter(), entity.getEyePosition())) {
            sheepUUIDs.add(entity.getUUID());
         }
      }

      return sheepUUIDs;
   };

   List<UUID> detect(ServerLevel var1, PlayerDetector.EntitySelector var2, BlockPos var3, double var4, boolean var6);

   private static boolean inLineOfSight(Level level, Vec3 pos, Vec3 targetPos) {
      BlockHitResult blockHitResult = level.clip(new ClipContext(targetPos, pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
      return blockHitResult.getType() == HitResult.Type.MISS || blockHitResult.getBlockPos().equals(BlockPos.containing(pos));
   }

   interface EntitySelector {
      PlayerDetector.EntitySelector SELECT_FROM_LEVEL = new PlayerDetector.EntitySelector() {
         @Override
         public List<ServerPlayer> getPlayers(ServerLevel level, Predicate<? super Player> predicate) {
            return level.getPlayers(predicate);
         }

         @Override
         public <T extends Entity> List<T> getEntities(ServerLevel level, EntityTypeTest<Entity, T> typeTest, AABB boundingBox, Predicate<? super T> predicate) {
            return level.getEntities(typeTest, boundingBox, predicate);
         }
      };

      List<? extends Player> getPlayers(ServerLevel var1, Predicate<? super Player> var2);

      <T extends Entity> List<T> getEntities(ServerLevel var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4);

      static PlayerDetector.EntitySelector onlySelectPlayer(Player player) {
         return onlySelectPlayers(List.of(player));
      }

      static PlayerDetector.EntitySelector onlySelectPlayers(final List<Player> players) {
         return new PlayerDetector.EntitySelector() {
            @Override
            public List<Player> getPlayers(ServerLevel level, Predicate<? super Player> predicate) {
               List<Player> selectedPlayers = new ArrayList<>();
               int itr = 0;

               for (int len = players.size(); itr < len; itr++) {
                  Player player = players.get(itr);
                  if (predicate.test(player)) {
                     selectedPlayers.add(player);
                  }
               }

               return selectedPlayers;
            }

            @Override
            public <T extends Entity> List<T> getEntities(
               ServerLevel level, EntityTypeTest<Entity, T> typeTest, AABB boundingBox, Predicate<? super T> predicate
            ) {
               List<T> selectedEntities = new ArrayList<>();
               int itr = 0;

               for (int len = players.size(); itr < len; itr++) {
                  Player player = players.get(itr);
                  T entity = (T)typeTest.tryCast(player);
                  if (entity != null && predicate.test(entity)) {
                     selectedEntities.add(entity);
                  }
               }

               return selectedEntities;
            }
         };
      }
   }
}
