/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.util;

import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorType;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public record NodeEvaluatorFeatures(NodeEvaluatorType type, boolean canPassDoors, boolean canFloat, boolean canWalkOverFences, boolean canOpenDoors, boolean allowBreaching) {
    private static transient /* synthetic */ String ZuEvjiSrau = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    /*
     * Unable to fully structure code
     */
    public static NodeEvaluatorFeatures fromNodeEvaluator(NodeEvaluator nodeEvaluator) {
        type = NodeEvaluatorType.fromNodeEvaluator(nodeEvaluator);
        canPassDoors = nodeEvaluator.canPassDoors();
        canFloat = nodeEvaluator.canFloat();
        canWalkOverFences = nodeEvaluator.canWalkOverFences();
        canOpenDoors = nodeEvaluator.canOpenDoors();
        if (!(nodeEvaluator instanceof SwimNodeEvaluator)) ** GOTO lbl-1000
        swimNodeEvaluator = (SwimNodeEvaluator)nodeEvaluator;
        if (swimNodeEvaluator.allowBreaching) {
            v0 = true;
        } else lbl-1000:
        // 2 sources

        {
            v0 = false;
        }
        allowBreaching = v0;
        return new NodeEvaluatorFeatures(type, canPassDoors, canFloat, canWalkOverFences, canOpenDoors, allowBreaching);
    }
}

