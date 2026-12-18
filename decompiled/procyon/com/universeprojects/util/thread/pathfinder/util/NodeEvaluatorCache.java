// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import java.util.concurrent.ConcurrentHashMap;
import org.apache.commons.lang3.Validate;
import java.util.Queue;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import java.util.Map;

public class NodeEvaluatorCache
{
    private static final Map<NodeEvaluatorFeatures, MultiThreadedQueue<NodeEvaluator>> threadLocalNodeEvaluators;
    private static final Map<NodeEvaluator, NodeEvaluatorGenerator> nodeEvaluatorToGenerator;
    
    @NotNull
    private static Queue<NodeEvaluator> getQueueForFeatures(@NotNull final NodeEvaluatorFeatures features) {
        Queue<NodeEvaluator> queue = NodeEvaluatorCache.threadLocalNodeEvaluators.get(features);
        if (queue == null) {
            queue = NodeEvaluatorCache.threadLocalNodeEvaluators.computeIfAbsent(features, k -> new MultiThreadedQueue());
        }
        return queue;
    }
    
    @NotNull
    public static NodeEvaluator takeNodeEvaluator(@NotNull final NodeEvaluatorGenerator generator, @NotNull final NodeEvaluator localNodeEvaluator) {
        final NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(localNodeEvaluator);
        NodeEvaluator nodeEvaluator = getQueueForFeatures(nodeEvaluatorFeatures).poll();
        if (nodeEvaluator == null) {
            nodeEvaluator = generator.generate(nodeEvaluatorFeatures);
        }
        NodeEvaluatorCache.nodeEvaluatorToGenerator.put(nodeEvaluator, generator);
        return nodeEvaluator;
    }
    
    public static void returnNodeEvaluator(@NotNull final NodeEvaluator nodeEvaluator) {
        final NodeEvaluatorGenerator generator = NodeEvaluatorCache.nodeEvaluatorToGenerator.remove(nodeEvaluator);
        Validate.notNull(generator, "NodeEvaluator already returned", new Object[0]);
        final NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(nodeEvaluator);
        getQueueForFeatures(nodeEvaluatorFeatures).offer(nodeEvaluator);
    }
    
    public static void removeNodeEvaluator(@NotNull final NodeEvaluator nodeEvaluator) {
        NodeEvaluatorCache.nodeEvaluatorToGenerator.remove(nodeEvaluator);
    }
    
    static {
        threadLocalNodeEvaluators = new ConcurrentHashMap<NodeEvaluatorFeatures, MultiThreadedQueue<NodeEvaluator>>();
        nodeEvaluatorToGenerator = new ConcurrentHashMap<NodeEvaluator, NodeEvaluatorGenerator>();
    }
}
