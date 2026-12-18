package net.minecraft.world.entity.ai.navigation;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class AmphibiousPathNavigation extends PathNavigation {
   private static final NodeEvaluatorGenerator nodeEvaluatorGenerator = nodeEvaluatorFeatures -> {
      AmphibiousNodeEvaluator nodeEvaluator = new AmphibiousNodeEvaluator(false);
      nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
      nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
      nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
      nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
      return nodeEvaluator;
   };

   public AmphibiousPathNavigation(Mob mob, Level level) {
      super(mob, level);
   }

   @Override
   protected PathFinder createPathFinder(int maxVisitedNodes) {
      super.nodeEvaluator = new AmphibiousNodeEvaluator(false);
      return UniverseConfig.enableAsynchronousPathfinding
         ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, nodeEvaluatorGenerator)
         : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
   }

   @Override
   protected boolean canUpdatePath() {
      return true;
   }

   @Override
   protected Vec3 getTempMobPos() {
      return new Vec3(super.mob.getX(), super.mob.getY(0.5), super.mob.getZ());
   }

   @Override
   protected double getGroundY(Vec3 pos) {
      return pos.y;
   }

   @Override
   protected boolean canMoveDirectly(Vec3 currentPos, Vec3 nextPos) {
      return super.mob.isInLiquid() && isClearForMovementBetween(super.mob, currentPos, nextPos, false);
   }

   @Override
   public boolean isStableDestination(BlockPos pos) {
      return !super.level.getBlockState(pos.below()).isAir();
   }

   @Override
   public void setCanFloat(boolean canFloat) {
   }

   @Override
   public boolean canNavigateGround() {
      return true;
   }
}
