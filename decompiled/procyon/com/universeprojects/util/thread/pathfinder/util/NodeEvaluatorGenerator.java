// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.pathfinder.NodeEvaluator;

public interface NodeEvaluatorGenerator
{
    @NotNull
    NodeEvaluator generate(final NodeEvaluatorFeatures p0);
}
