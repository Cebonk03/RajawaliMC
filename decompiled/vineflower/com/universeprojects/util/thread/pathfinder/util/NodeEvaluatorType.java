package com.universeprojects.util.thread.pathfinder.util;

import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public enum NodeEvaluatorType {
   WALK,
   SWIM,
   AMPHIBIOUS,
   FLY;

   public static final NodeEvaluatorType[] ALL = values();

   public static NodeEvaluatorType fromNodeEvaluator(NodeEvaluator nodeEvaluator) {
      if (nodeEvaluator instanceof SwimNodeEvaluator) {
         return SWIM;
      } else if (nodeEvaluator instanceof FlyNodeEvaluator) {
         return FLY;
      } else {
         return nodeEvaluator instanceof AmphibiousNodeEvaluator ? AMPHIBIOUS : WALK;
      }
   }
}
