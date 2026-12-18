package com.universeprojects.util.thread.pathfinder.util;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;

public class NodeEvaluatorCache {
   private static final Map<NodeEvaluatorFeatures, MultiThreadedQueue<NodeEvaluator>> threadLocalNodeEvaluators = new ConcurrentHashMap<>();
   private static final Map<NodeEvaluator, NodeEvaluatorGenerator> nodeEvaluatorToGenerator = new ConcurrentHashMap<>();

   @NotNull
   private static Queue<NodeEvaluator> getQueueForFeatures(@NotNull NodeEvaluatorFeatures features) {
      Queue<NodeEvaluator> queue = threadLocalNodeEvaluators.get(features);
      if (queue == null) {
         queue = threadLocalNodeEvaluators.computeIfAbsent(features, k -> new MultiThreadedQueue<>());
      }

      return queue;
   }

   @NotNull
   public static NodeEvaluator takeNodeEvaluator(@NotNull NodeEvaluatorGenerator generator, @NotNull NodeEvaluator localNodeEvaluator) {
      NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(localNodeEvaluator);
      NodeEvaluator nodeEvaluator = getQueueForFeatures(nodeEvaluatorFeatures).poll();
      if (nodeEvaluator == null) {
         nodeEvaluator = generator.generate(nodeEvaluatorFeatures);
      }

      nodeEvaluatorToGenerator.put(nodeEvaluator, generator);
      return nodeEvaluator;
   }

   public static void returnNodeEvaluator(@NotNull NodeEvaluator nodeEvaluator) {
      NodeEvaluatorGenerator generator = nodeEvaluatorToGenerator.remove(nodeEvaluator);
      Validate.notNull(generator, "NodeEvaluator already returned");
      NodeEvaluatorFeatures nodeEvaluatorFeatures = NodeEvaluatorFeatures.fromNodeEvaluator(nodeEvaluator);
      getQueueForFeatures(nodeEvaluatorFeatures).offer(nodeEvaluator);
   }

   public static void removeNodeEvaluator(@NotNull NodeEvaluator nodeEvaluator) {
      nodeEvaluatorToGenerator.remove(nodeEvaluator);
   }
}
