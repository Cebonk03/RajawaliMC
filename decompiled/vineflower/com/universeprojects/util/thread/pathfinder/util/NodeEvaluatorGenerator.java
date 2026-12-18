package com.universeprojects.util.thread.pathfinder.util;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.jetbrains.annotations.NotNull;

public interface NodeEvaluatorGenerator {
   @NotNull
   NodeEvaluator generate(NodeEvaluatorFeatures var1);
}
