package net.minecraft.world.entity.ai.navigation;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class FlyingPathNavigation extends PathNavigation {
   private static final NodeEvaluatorGenerator nodeEvaluatorGenerator = nodeEvaluatorFeatures -> {
      FlyNodeEvaluator nodeEvaluator = new FlyNodeEvaluator();
      nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
      nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
      nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
      nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
      return nodeEvaluator;
   };

   public FlyingPathNavigation(Mob mob, Level level) {
      super(mob, level);
   }

   @Override
   protected PathFinder createPathFinder(int maxVisitedNodes) {
      super.nodeEvaluator = new FlyNodeEvaluator();
      return UniverseConfig.enableAsynchronousPathfinding
         ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, nodeEvaluatorGenerator)
         : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
   }

   @Override
   protected boolean canMoveDirectly(Vec3 currentPos, Vec3 nextPos) {
      return isClearForMovementBetween(super.mob, currentPos, nextPos, true);
   }

   @Override
   protected boolean canUpdatePath() {
      return this.canFloat() && super.mob.isInLiquid() || !super.mob.isPassenger();
   }

   @Override
   protected Vec3 getTempMobPos() {
      return super.mob.position();
   }

   @Override
   public Path createPath(Entity entity, int reachRange) {
      return this.createPath(entity.blockPosition(), entity, reachRange);
   }

   @Override
   public void tick() {
      super.tick++;
      if (super.hasDelayedRecomputation) {
         this.recomputePath();
      }

      if (super.path == null || super.path.isProcessed()) {
         if (!this.isDone()) {
            if (this.canUpdatePath()) {
               this.followThePath();
            } else if (super.path != null && !super.path.isDone()) {
               Vec3 nextEntityPos = super.path.getNextEntityPos(super.mob);
               if (super.mob.getBlockX() == Mth.floor(nextEntityPos.x)
                  && super.mob.getBlockY() == Mth.floor(nextEntityPos.y)
                  && super.mob.getBlockZ() == Mth.floor(nextEntityPos.z)) {
                  super.path.advance();
               }
            }

            if (!this.isDone()) {
               Vec3 nextEntityPos = super.path.getNextEntityPos(super.mob);
               super.mob.getMoveControl().setWantedPosition(nextEntityPos.x, nextEntityPos.y, nextEntityPos.z, super.speedModifier);
            }
         }
      }
   }

   @Override
   public boolean isStableDestination(BlockPos pos) {
      return super.level.getBlockState(pos).entityCanStandOn(super.level, pos, super.mob);
   }

   @Override
   public boolean canNavigateGround() {
      return false;
   }
}
