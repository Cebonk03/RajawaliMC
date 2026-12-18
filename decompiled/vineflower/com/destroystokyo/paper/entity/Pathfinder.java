package com.destroystokyo.paper.entity;

import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Pathfinder {
   Mob getEntity();

   void stopPathfinding();

   boolean hasPath();

   Pathfinder.@Nullable PathResult getCurrentPath();

   Pathfinder.@Nullable PathResult findPath(Location var1);

   Pathfinder.@Nullable PathResult findPath(LivingEntity var1);

   default boolean moveTo(Location loc) {
      return this.moveTo(loc, 1.0);
   }

   default boolean moveTo(Location loc, double speed) {
      Pathfinder.PathResult path = this.findPath(loc);
      return path != null && this.moveTo(path, speed);
   }

   default boolean moveTo(LivingEntity target) {
      return this.moveTo(target, 1.0);
   }

   default boolean moveTo(LivingEntity target, double speed) {
      Pathfinder.PathResult path = this.findPath(target);
      return path != null && this.moveTo(path, speed);
   }

   default boolean moveTo(Pathfinder.PathResult path) {
      return this.moveTo(path, 1.0);
   }

   boolean moveTo(Pathfinder.PathResult var1, double var2);

   boolean canOpenDoors();

   void setCanOpenDoors(boolean var1);

   boolean canPassDoors();

   void setCanPassDoors(boolean var1);

   boolean canFloat();

   void setCanFloat(boolean var1);

   interface PathResult {
      List<Location> getPoints();

      int getNextPointIndex();

      @Nullable Location getNextPoint();

      @Nullable Location getFinalPoint();

      boolean canReachFinalPoint();
   }
}
