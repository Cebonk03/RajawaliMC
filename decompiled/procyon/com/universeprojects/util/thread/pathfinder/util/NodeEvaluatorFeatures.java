// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;

record NodeEvaluatorFeatures(NodeEvaluatorType type, boolean canPassDoors, boolean canFloat, boolean canWalkOverFences, boolean canOpenDoors, boolean allowBreaching) {
    public static NodeEvaluatorFeatures fromNodeEvaluator(final NodeEvaluator nodeEvaluator) {
        final NodeEvaluatorType type = NodeEvaluatorType.fromNodeEvaluator(nodeEvaluator);
        final boolean canPassDoors = nodeEvaluator.canPassDoors();
        final boolean canFloat = nodeEvaluator.canFloat();
        final boolean canWalkOverFences = nodeEvaluator.canWalkOverFences();
        final boolean canOpenDoors = nodeEvaluator.canOpenDoors();
        boolean b = false;
        Label_0053: {
            if (nodeEvaluator instanceof final SwimNodeEvaluator swimNodeEvaluator) {
                if (swimNodeEvaluator.allowBreaching) {
                    b = true;
                    break Label_0053;
                }
            }
            b = false;
        }
        final boolean allowBreaching = b;
        return new NodeEvaluatorFeatures(type, canPassDoors, canFloat, canWalkOverFences, canOpenDoors, allowBreaching);
    }
}
