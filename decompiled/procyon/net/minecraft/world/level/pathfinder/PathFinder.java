// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import com.google.common.collect.Sets;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import com.universeprojects.util.thread.pathfinder.util.AsyncPath;
import java.util.Map;
import java.util.List;
import java.util.AbstractMap;
import com.google.common.collect.Lists;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorCache;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.BlockPos;
import java.util.Set;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import java.util.function.BooleanSupplier;

public class PathFinder
{
    private static final float FUDGING = 1.5f;
    private final Node[] neighbors;
    private int maxVisitedNodes;
    public final NodeEvaluator nodeEvaluator;
    private final BinaryHeap openSet;
    private BooleanSupplier captureDebug;
    private final NodeEvaluatorGenerator nodeEvaluatorGenerator;
    
    public PathFinder(final NodeEvaluator pathNodeMaker, final int range) {
        this(pathNodeMaker, range, null);
    }
    
    public PathFinder(final NodeEvaluator nodeEvaluator, final int maxVisitedNodes, final NodeEvaluatorGenerator nodeEvaluatorGenerator) {
        this.neighbors = new Node[32];
        this.openSet = new BinaryHeap();
        this.captureDebug = (() -> false);
        this.nodeEvaluatorGenerator = nodeEvaluatorGenerator;
        this.nodeEvaluator = nodeEvaluator;
        this.maxVisitedNodes = maxVisitedNodes;
    }
    
    public void setCaptureDebug(final BooleanSupplier captureDebug) {
        this.captureDebug = captureDebug;
    }
    
    public void setMaxVisitedNodes(final int maxVisitedNodes) {
        this.maxVisitedNodes = maxVisitedNodes;
    }
    
    public Path findPath(final PathNavigationRegion region, final Mob mob, final Set<BlockPos> targets, final float maxRange, final int reachRange, final float maxVisitedNodesMultiplier) {
        if (!UniverseConfig.enableAsynchronousPathfinding) {
            this.openSet.clear();
        }
        final NodeEvaluator nodeEvaluator = (this.nodeEvaluatorGenerator == null) ? this.nodeEvaluator : NodeEvaluatorCache.takeNodeEvaluator(this.nodeEvaluatorGenerator, this.nodeEvaluator);
        nodeEvaluator.prepare(region, mob);
        final Node start = nodeEvaluator.getStart();
        if (start == null) {
            NodeEvaluatorCache.removeNodeEvaluator(nodeEvaluator);
            return null;
        }
        final List<Map.Entry<Target, BlockPos>> map = (List<Map.Entry<Target, BlockPos>>)Lists.newArrayList();
        for (final BlockPos pos : targets) {
            map.add(new AbstractMap.SimpleEntry<Target, BlockPos>(nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
        }
        if (this.nodeEvaluatorGenerator == null) {
            NodeEvaluatorCache.removeNodeEvaluator(nodeEvaluator);
            return this.findPath(start, map, maxRange, reachRange, maxVisitedNodesMultiplier);
        }
        return new AsyncPath((List<Node>)Lists.newArrayList(), targets, () -> {
            try {
                return this.processPath(nodeEvaluator, start, map, maxRange, reachRange, maxVisitedNodesMultiplier);
            }
            catch (final Exception e) {
                e.printStackTrace();
                return null;
            }
            finally {
                nodeEvaluator.done();
                NodeEvaluatorCache.returnNodeEvaluator(nodeEvaluator);
            }
        });
    }
    
    private Path findPath(final Node node, final List<Map.Entry<Target, BlockPos>> positions, final float maxRange, final int reachRange, final float maxVisitedNodesMultiplier) {
        try {
            return this.processPath(this.nodeEvaluator, node, positions, maxRange, reachRange, maxVisitedNodesMultiplier);
        }
        catch (final Exception e) {
            e.printStackTrace();
            return null;
        }
        finally {
            this.nodeEvaluator.done();
        }
    }
    
    private synchronized Path processPath(final NodeEvaluator nodeEvaluator, final Node node, final List<Map.Entry<Target, BlockPos>> positions, final float maxRange, final int reachRange, final float maxVisitedNodesMultiplier) {
        node.g = 0.0f;
        node.h = this.getBestH(node, positions);
        node.f = node.h;
        this.openSet.clear();
        this.openSet.insert(node);
        final boolean asBoolean = this.captureDebug.getAsBoolean();
        final Set<Node> set1 = asBoolean ? new HashSet<Node>() : Set.of();
        int i = 0;
        final List<Map.Entry<Target, BlockPos>> entryList = (List<Map.Entry<Target, BlockPos>>)Lists.newArrayListWithExpectedSize(positions.size());
        final int i2 = (int)(this.maxVisitedNodes * maxVisitedNodesMultiplier);
        while (!this.openSet.isEmpty()) {
            if (++i >= i2) {
                break;
            }
            final Node node2 = this.openSet.pop();
            node2.closed = true;
            for (int positionIndex = 0, size = positions.size(); positionIndex < size; ++positionIndex) {
                final Map.Entry<Target, BlockPos> entry = positions.get(positionIndex);
                final Target target = entry.getKey();
                if (node2.distanceManhattan(target) <= reachRange) {
                    target.setReached();
                    entryList.add(entry);
                }
            }
            if (!entryList.isEmpty()) {
                break;
            }
            if (asBoolean) {
                set1.add(node2);
            }
            if (node2.distanceTo(node) >= maxRange) {
                continue;
            }
            for (int neighbors = nodeEvaluator.getNeighbors(this.neighbors, node2), i3 = 0; i3 < neighbors; ++i3) {
                final Node node3 = this.neighbors[i3];
                final float f = this.distance(node2, node3);
                node3.walkedDistance = node2.walkedDistance + f;
                final float f2 = node2.g + f + node3.costMalus;
                if (node3.walkedDistance < maxRange && (!node3.inOpenSet() || f2 < node3.g)) {
                    node3.cameFrom = node2;
                    node3.g = f2;
                    node3.h = this.getBestH(node3, positions) * 1.5f;
                    if (node3.inOpenSet()) {
                        this.openSet.changeCost(node3, node3.g + node3.h);
                    }
                    else {
                        node3.f = node3.g + node3.h;
                        this.openSet.insert(node3);
                    }
                }
            }
        }
        Path best = null;
        final boolean entryListIsEmpty = entryList.isEmpty();
        final Comparator<Path> comparator = entryListIsEmpty ? Comparator.comparingInt(Path::getNodeCount) : Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount);
        for (final Map.Entry<Target, BlockPos> entry2 : entryListIsEmpty ? positions : entryList) {
            final Path path = this.reconstructPath(entry2.getKey().getBestNode(), entry2.getValue(), !entryListIsEmpty);
            if (best == null || comparator.compare(path, best) < 0) {
                best = path;
            }
        }
        if (asBoolean && best != null) {
            final Set<Target> set2 = (Set<Target>)Sets.newHashSet();
            for (final Map.Entry<Target, BlockPos> entry3 : positions) {
                set2.add(entry3.getKey());
            }
            best.setDebug(this.openSet.getHeap(), set1.toArray(Node[]::new), set2);
        }
        return best;
    }
    
    protected float distance(final Node first, final Node second) {
        return first.distanceTo(second);
    }
    
    private float getBestH(final Node node, final List<Map.Entry<Target, BlockPos>> targets) {
        float f = Float.MAX_VALUE;
        for (int i = 0, targetsSize = targets.size(); i < targetsSize; ++i) {
            final Target target = (Target)targets.get(i).getKey();
            final float f2 = node.distanceTo(target);
            target.updateBest(f2, node);
            f = Math.min(f2, f);
        }
        return f;
    }
    
    private Path reconstructPath(final Node node, final BlockPos targetPos, final boolean reachesTarget) {
        final List<Node> list = (List<Node>)Lists.newArrayList();
        Node node2 = node;
        list.add(0, node);
        while (node2.cameFrom != null) {
            node2 = node2.cameFrom;
            list.add(0, node2);
        }
        return new Path(list, targetPos, reachesTarget);
    }
}
