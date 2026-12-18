/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.util;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;

public class NodeEvaluatorCache {
    private static final Map<NodeEvaluatorFeatures, MultiThreadedQueue<NodeEvaluator>> threadLocalNodeEvaluators = new ConcurrentHashMap<NodeEvaluatorFeatures, MultiThreadedQueue<NodeEvaluator>>();
    private static final Map<NodeEvaluator, NodeEvaluatorGenerator> nodeEvaluatorToGenerator = new ConcurrentHashMap<NodeEvaluator, NodeEvaluatorGenerator>();
    private static transient /* synthetic */ String RtKhdUWymo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotNull
    private static Queue<NodeEvaluator> getQueueForFeatures(@NotNull NodeEvaluatorFeatures features) {
        Queue queue = threadLocalNodeEvaluators.get(features);
        if (queue == null) {
            queue = threadLocalNodeEvaluators.computeIfAbsent(features, k -> new MultiThreadedQueue());
        }
        return queue;
    }

    @NotNull
    public static NodeEvaluator takeNodeEvaluator(@NotNull NodeEvaluatorGenerator generator, @NotNull NodeEvaluator localNodeEvaluator) {
        NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(localNodeEvaluator);
        NodeEvaluator nodeEvaluator = NodeEvaluatorCache.getQueueForFeatures(nodeEvaluatorFeatures).poll();
        if (nodeEvaluator == null) {
            nodeEvaluator = generator.generate(nodeEvaluatorFeatures);
        }
        nodeEvaluatorToGenerator.put(nodeEvaluator, generator);
        return nodeEvaluator;
    }

    public static void returnNodeEvaluator(@NotNull NodeEvaluator nodeEvaluator) {
        NodeEvaluatorGenerator generator = nodeEvaluatorToGenerator.remove(nodeEvaluator);
        Validate.notNull(generator, "NodeEvaluator already returned", new Object[0]);
        NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(nodeEvaluator);
        NodeEvaluatorCache.getQueueForFeatures(nodeEvaluatorFeatures).offer(nodeEvaluator);
    }

    public static void removeNodeEvaluator(@NotNull NodeEvaluator nodeEvaluator) {
        nodeEvaluatorToGenerator.remove(nodeEvaluator);
    }
}

