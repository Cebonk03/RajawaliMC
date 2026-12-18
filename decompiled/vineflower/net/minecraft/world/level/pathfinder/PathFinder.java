package net.minecraft.world.level.pathfinder;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.pathfinder.util.AsyncPath;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorCache;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import org.jspecify.annotations.Nullable;

public class PathFinder {
   private static final float FUDGING = 1.5F;
   private final Node[] neighbors = new Node[32];
   private int maxVisitedNodes;
   public final NodeEvaluator nodeEvaluator;
   private final BinaryHeap openSet = new BinaryHeap();
   private BooleanSupplier captureDebug = () -> false;
   private final NodeEvaluatorGenerator nodeEvaluatorGenerator;

   public PathFinder(NodeEvaluator pathNodeMaker, int range) {
      this(pathNodeMaker, range, null);
   }

   public PathFinder(NodeEvaluator nodeEvaluator, int maxVisitedNodes, NodeEvaluatorGenerator nodeEvaluatorGenerator) {
      this.nodeEvaluatorGenerator = nodeEvaluatorGenerator;
      this.nodeEvaluator = nodeEvaluator;
      this.maxVisitedNodes = maxVisitedNodes;
   }

   public void setCaptureDebug(BooleanSupplier captureDebug) {
      this.captureDebug = captureDebug;
   }

   public void setMaxVisitedNodes(int maxVisitedNodes) {
      this.maxVisitedNodes = maxVisitedNodes;
   }

   public @Nullable Path findPath(PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int reachRange, float maxVisitedNodesMultiplier) {
      if (!UniverseConfig.enableAsynchronousPathfinding) {
         this.openSet.clear();
      }

      NodeEvaluator nodeEvaluator = this.nodeEvaluatorGenerator == null
         ? this.nodeEvaluator
         : NodeEvaluatorCache.takeNodeEvaluator(this.nodeEvaluatorGenerator, this.nodeEvaluator);
      nodeEvaluator.prepare(region, mob);
      Node start = nodeEvaluator.getStart();
      if (start == null) {
         NodeEvaluatorCache.removeNodeEvaluator(nodeEvaluator);
         return null;
      }

      List<Entry<Target, BlockPos>> map = Lists.newArrayList();

      for (BlockPos pos : targets) {
         map.add(new SimpleEntry<>(nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
      }

      if (this.nodeEvaluatorGenerator == null) {
         NodeEvaluatorCache.removeNodeEvaluator(nodeEvaluator);
         return this.findPath(start, map, maxRange, reachRange, maxVisitedNodesMultiplier);
      } else {
         return new AsyncPath(Lists.newArrayList(), targets, () -> {
            try {
               return this.processPath(nodeEvaluator, start, map, maxRange, reachRange, maxVisitedNodesMultiplier);
            } catch (Exception e) {
               e.printStackTrace();
               return null;
            } finally {
               nodeEvaluator.done();
               NodeEvaluatorCache.returnNodeEvaluator(nodeEvaluator);
            }
         });
      }
   }

   private @Nullable Path findPath(Node node, List<Entry<Target, BlockPos>> positions, float maxRange, int reachRange, float maxVisitedNodesMultiplier) {
      try {
         return this.processPath(this.nodeEvaluator, node, positions, maxRange, reachRange, maxVisitedNodesMultiplier);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      } finally {
         this.nodeEvaluator.done();
      }
   }

   private synchronized Path processPath(
      NodeEvaluator nodeEvaluator, Node node, List<Entry<Target, BlockPos>> positions, float maxRange, int reachRange, float maxVisitedNodesMultiplier
   ) {
      node.g = 0.0F;
      node.h = this.getBestH(node, positions);
      node.f = node.h;
      this.openSet.clear();
      this.openSet.insert(node);
      boolean asBoolean = this.captureDebug.getAsBoolean();
      Set<Node> set1 = asBoolean ? new HashSet<>() : Set.of();
      int i = 0;
      List<Entry<Target, BlockPos>> entryList = Lists.newArrayListWithExpectedSize(positions.size());
      int i1 = (int)(this.maxVisitedNodes * maxVisitedNodesMultiplier);

      while (!this.openSet.isEmpty()) {
         if (++i >= i1) {
            break;
         }

         Node node1 = this.openSet.pop();
         node1.closed = true;
         int positionIndex = 0;

         for (int size = positions.size(); positionIndex < size; positionIndex++) {
            Entry<Target, BlockPos> entry = positions.get(positionIndex);
            Target target = entry.getKey();
            if (node1.distanceManhattan(target) <= reachRange) {
               target.setReached();
               entryList.add(entry);
            }
         }

         if (!entryList.isEmpty()) {
            break;
         }

         if (asBoolean) {
            set1.add(node1);
         }

         if (!(node1.distanceTo(node) >= maxRange)) {
            positionIndex = nodeEvaluator.getNeighbors(this.neighbors, node1);

            for (int i2 = 0; i2 < positionIndex; i2++) {
               Node node2 = this.neighbors[i2];
               float f = this.distance(node1, node2);
               node2.walkedDistance = node1.walkedDistance + f;
               float f1 = node1.g + f + node2.costMalus;
               if (node2.walkedDistance < maxRange && (!node2.inOpenSet() || f1 < node2.g)) {
                  node2.cameFrom = node1;
                  node2.g = f1;
                  node2.h = this.getBestH(node2, positions) * 1.5F;
                  if (node2.inOpenSet()) {
                     this.openSet.changeCost(node2, node2.g + node2.h);
                  } else {
                     node2.f = node2.g + node2.h;
                     this.openSet.insert(node2);
                  }
               }
            }
         }
      }

      Path best = null;
      boolean entryListIsEmpty = entryList.isEmpty();
      Comparator<Path> comparator = entryListIsEmpty
         ? Comparator.comparingInt(Path::getNodeCount)
         : Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount);

      for (Entry<Target, BlockPos> entry : entryListIsEmpty ? positions : entryList) {
         Path path = this.reconstructPath(entry.getKey().getBestNode(), entry.getValue(), !entryListIsEmpty);
         if (best == null || comparator.compare(path, best) < 0) {
            best = path;
         }
      }

      if (asBoolean && best != null) {
         Set<Target> set = Sets.newHashSet();

         for (Entry<Target, BlockPos> entry : positions) {
            set.add(entry.getKey());
         }

         best.setDebug(this.openSet.getHeap(), set1.toArray(Node[]::new), set);
      }

      return best;
   }

   protected float distance(Node first, Node second) {
      return first.distanceTo(second);
   }

   private float getBestH(Node node, List<Entry<Target, BlockPos>> targets) {
      float f = Float.MAX_VALUE;
      int i = 0;

      for (int targetsSize = targets.size(); i < targetsSize; i++) {
         Target target = targets.get(i).getKey();
         float f1 = node.distanceTo(target);
         target.updateBest(f1, node);
         f = Math.min(f1, f);
      }

      return f;
   }

   private Path reconstructPath(Node node, BlockPos targetPos, boolean reachesTarget) {
      List<Node> list = Lists.newArrayList();
      Node node1 = node;
      list.add(0, node);

      while (node1.cameFrom != null) {
         node1 = node1.cameFrom;
         list.add(0, node1);
      }

      return new Path(list, targetPos, reachesTarget);
   }
}
