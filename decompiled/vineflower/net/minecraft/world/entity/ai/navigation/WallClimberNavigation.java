package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.jspecify.annotations.Nullable;

public class WallClimberNavigation extends GroundPathNavigation {
   private @Nullable BlockPos pathToPosition;

   public WallClimberNavigation(Mob mob, Level level) {
      super(mob, level);
   }

   @Override
   public Path createPath(BlockPos pos, @Nullable Entity entity, int reachRange) {
      this.pathToPosition = pos;
      return super.createPath(pos, entity, reachRange);
   }

   @Override
   public Path createPath(Entity entity, int reachRange) {
      this.pathToPosition = entity.blockPosition();
      return super.createPath(entity, reachRange);
   }

   @Override
   public boolean moveTo(Entity entity, double speedModifier) {
      Path path = this.createPath(entity, 0);
      if (path != null) {
         return this.moveTo(path, speedModifier);
      }

      this.pathToPosition = entity.blockPosition();
      super.speedModifier = speedModifier;
      return true;
   }

   @Override
   public void tick() {
      if (!this.isDone()) {
         super.tick();
      } else if (this.pathToPosition != null) {
         if (this.pathToPosition.closerToCenterThan(super.mob.position(), super.mob.getBbWidth())
            || super.mob.getY() > this.pathToPosition.getY()
               && BlockPos.containing(this.pathToPosition.getX(), super.mob.getY(), this.pathToPosition.getZ())
                  .closerToCenterThan(super.mob.position(), super.mob.getBbWidth())) {
            this.pathToPosition = null;
         } else {
            super.mob
               .getMoveControl()
               .setWantedPosition(this.pathToPosition.getX(), this.pathToPosition.getY(), this.pathToPosition.getZ(), super.speedModifier);
         }
      }
   }
}
