// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;

public enum NodeEvaluatorType
{
    WALK, 
    SWIM, 
    AMPHIBIOUS, 
    FLY;
    
    public static final NodeEvaluatorType[] ALL;
    
    public static NodeEvaluatorType fromNodeEvaluator(final NodeEvaluator nodeEvaluator) {
        if (nodeEvaluator instanceof SwimNodeEvaluator) {
            return NodeEvaluatorType.SWIM;
        }
        if (nodeEvaluator instanceof FlyNodeEvaluator) {
            return NodeEvaluatorType.FLY;
        }
        if (nodeEvaluator instanceof AmphibiousNodeEvaluator) {
            return NodeEvaluatorType.AMPHIBIOUS;
        }
        return NodeEvaluatorType.WALK;
    }
    
    static {
        ALL = values();
    }
}
