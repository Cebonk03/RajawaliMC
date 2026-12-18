/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.util;

import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.jetbrains.annotations.NotNull;

public interface NodeEvaluatorGenerator {
    @NotNull
    public NodeEvaluator generate(NodeEvaluatorFeatures var1);
}

