// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;

public class FlyNodeEvaluator extends WalkNodeEvaluator
{
    private final Long2ObjectMap<PathType> pathTypeByPosCache;
    private static final float SMALL_MOB_SIZE = 1.0f;
    private static final float SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX = 1.1f;
    private static final int MAX_START_NODE_CANDIDATES = 10;
    
    public FlyNodeEvaluator() {
        this.pathTypeByPosCache = new Long2ObjectOpenHashMap<PathType>();
    }
    
    @Override
    public void prepare(final PathNavigationRegion level, final Mob mob) {
        super.prepare(level, mob);
        this.pathTypeByPosCache.clear();
        mob.onPathfindingStart();
    }
    
    @Override
    public void done() {
        super.mob.onPathfindingDone();
        this.pathTypeByPosCache.clear();
        super.done();
    }
    
    @Override
    public Node getStart() {
        int blockY;
        if (this.canFloat() && super.mob.isInWater()) {
            blockY = super.mob.getBlockY();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(super.mob.getX(), blockY, super.mob.getZ());
            for (BlockState blockState = super.currentContext.getBlockState(mutableBlockPos); blockState.is(Blocks.WATER); blockState = super.currentContext.getBlockState(mutableBlockPos)) {
                mutableBlockPos.set(super.mob.getX(), ++blockY, super.mob.getZ());
            }
        }
        else {
            blockY = Mth.floor(super.mob.getY() + 0.5);
        }
        final BlockPos blockPos = BlockPos.containing(super.mob.getX(), blockY, super.mob.getZ());
        if (!this.canStartAt(blockPos)) {
            for (final BlockPos blockPos2 : this.iteratePathfindingStartNodeCandidatePositions(super.mob)) {
                if (this.canStartAt(blockPos2)) {
                    return super.getStartNode(blockPos2);
                }
            }
        }
        return super.getStartNode(blockPos);
    }
    
    @Override
    protected boolean canStartAt(final BlockPos pos) {
        final PathType cachedPathType = this.getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return super.mob.getPathfindingMalus(cachedPathType) >= 0.0f;
    }
    
    @Override
    public Target getTarget(final double x, final double y, final double z) {
        return this.getTargetNodeAt(x, y, z);
    }
    
    @Override
    public int getNeighbors(final Node[] outputArray, final Node node) {
        int i = 0;
        final Node node2 = this.findAcceptedNode(node.x, node.y, node.z + 1);
        if (this.isOpen(node2)) {
            outputArray[i++] = node2;
        }
        final Node node3 = this.findAcceptedNode(node.x - 1, node.y, node.z);
        if (this.isOpen(node3)) {
            outputArray[i++] = node3;
        }
        final Node node4 = this.findAcceptedNode(node.x + 1, node.y, node.z);
        if (this.isOpen(node4)) {
            outputArray[i++] = node4;
        }
        final Node node5 = this.findAcceptedNode(node.x, node.y, node.z - 1);
        if (this.isOpen(node5)) {
            outputArray[i++] = node5;
        }
        final Node node6 = this.findAcceptedNode(node.x, node.y + 1, node.z);
        if (this.isOpen(node6)) {
            outputArray[i++] = node6;
        }
        final Node node7 = this.findAcceptedNode(node.x, node.y - 1, node.z);
        if (this.isOpen(node7)) {
            outputArray[i++] = node7;
        }
        final Node node8 = this.findAcceptedNode(node.x, node.y + 1, node.z + 1);
        if (this.isOpen(node8) && this.hasMalus(node2) && this.hasMalus(node6)) {
            outputArray[i++] = node8;
        }
        final Node node9 = this.findAcceptedNode(node.x - 1, node.y + 1, node.z);
        if (this.isOpen(node9) && this.hasMalus(node3) && this.hasMalus(node6)) {
            outputArray[i++] = node9;
        }
        final Node node10 = this.findAcceptedNode(node.x + 1, node.y + 1, node.z);
        if (this.isOpen(node10) && this.hasMalus(node4) && this.hasMalus(node6)) {
            outputArray[i++] = node10;
        }
        final Node node11 = this.findAcceptedNode(node.x, node.y + 1, node.z - 1);
        if (this.isOpen(node11) && this.hasMalus(node5) && this.hasMalus(node6)) {
            outputArray[i++] = node11;
        }
        final Node node12 = this.findAcceptedNode(node.x, node.y - 1, node.z + 1);
        if (this.isOpen(node12) && this.hasMalus(node2) && this.hasMalus(node7)) {
            outputArray[i++] = node12;
        }
        final Node node13 = this.findAcceptedNode(node.x - 1, node.y - 1, node.z);
        if (this.isOpen(node13) && this.hasMalus(node3) && this.hasMalus(node7)) {
            outputArray[i++] = node13;
        }
        final Node node14 = this.findAcceptedNode(node.x + 1, node.y - 1, node.z);
        if (this.isOpen(node14) && this.hasMalus(node4) && this.hasMalus(node7)) {
            outputArray[i++] = node14;
        }
        final Node node15 = this.findAcceptedNode(node.x, node.y - 1, node.z - 1);
        if (this.isOpen(node15) && this.hasMalus(node5) && this.hasMalus(node7)) {
            outputArray[i++] = node15;
        }
        final Node node16 = this.findAcceptedNode(node.x + 1, node.y, node.z - 1);
        if (this.isOpen(node16) && this.hasMalus(node5) && this.hasMalus(node4)) {
            outputArray[i++] = node16;
        }
        final Node node17 = this.findAcceptedNode(node.x + 1, node.y, node.z + 1);
        if (this.isOpen(node17) && this.hasMalus(node2) && this.hasMalus(node4)) {
            outputArray[i++] = node17;
        }
        final Node node18 = this.findAcceptedNode(node.x - 1, node.y, node.z - 1);
        if (this.isOpen(node18) && this.hasMalus(node5) && this.hasMalus(node3)) {
            outputArray[i++] = node18;
        }
        final Node node19 = this.findAcceptedNode(node.x - 1, node.y, node.z + 1);
        if (this.isOpen(node19) && this.hasMalus(node2) && this.hasMalus(node3)) {
            outputArray[i++] = node19;
        }
        final Node node20 = this.findAcceptedNode(node.x + 1, node.y + 1, node.z - 1);
        if (this.isOpen(node20) && this.hasMalus(node16) && this.hasMalus(node5) && this.hasMalus(node4) && this.hasMalus(node6) && this.hasMalus(node11) && this.hasMalus(node10)) {
            outputArray[i++] = node20;
        }
        final Node node21 = this.findAcceptedNode(node.x + 1, node.y + 1, node.z + 1);
        if (this.isOpen(node21) && this.hasMalus(node17) && this.hasMalus(node2) && this.hasMalus(node4) && this.hasMalus(node6) && this.hasMalus(node8) && this.hasMalus(node10)) {
            outputArray[i++] = node21;
        }
        final Node node22 = this.findAcceptedNode(node.x - 1, node.y + 1, node.z - 1);
        if (this.isOpen(node22) && this.hasMalus(node18) && this.hasMalus(node5) && this.hasMalus(node3) && this.hasMalus(node6) && this.hasMalus(node11) && this.hasMalus(node9)) {
            outputArray[i++] = node22;
        }
        final Node node23 = this.findAcceptedNode(node.x - 1, node.y + 1, node.z + 1);
        if (this.isOpen(node23) && this.hasMalus(node19) && this.hasMalus(node2) && this.hasMalus(node3) && this.hasMalus(node6) && this.hasMalus(node8) && this.hasMalus(node9)) {
            outputArray[i++] = node23;
        }
        final Node node24 = this.findAcceptedNode(node.x + 1, node.y - 1, node.z - 1);
        if (this.isOpen(node24) && this.hasMalus(node16) && this.hasMalus(node5) && this.hasMalus(node4) && this.hasMalus(node7) && this.hasMalus(node15) && this.hasMalus(node14)) {
            outputArray[i++] = node24;
        }
        final Node node25 = this.findAcceptedNode(node.x + 1, node.y - 1, node.z + 1);
        if (this.isOpen(node25) && this.hasMalus(node17) && this.hasMalus(node2) && this.hasMalus(node4) && this.hasMalus(node7) && this.hasMalus(node12) && this.hasMalus(node14)) {
            outputArray[i++] = node25;
        }
        final Node node26 = this.findAcceptedNode(node.x - 1, node.y - 1, node.z - 1);
        if (this.isOpen(node26) && this.hasMalus(node18) && this.hasMalus(node5) && this.hasMalus(node3) && this.hasMalus(node7) && this.hasMalus(node15) && this.hasMalus(node13)) {
            outputArray[i++] = node26;
        }
        final Node node27 = this.findAcceptedNode(node.x - 1, node.y - 1, node.z + 1);
        if (this.isOpen(node27) && this.hasMalus(node19) && this.hasMalus(node2) && this.hasMalus(node3) && this.hasMalus(node7) && this.hasMalus(node12) && this.hasMalus(node13)) {
            outputArray[i++] = node27;
        }
        return i;
    }
    
    private boolean hasMalus(final Node node) {
        return node != null && node.costMalus >= 0.0f;
    }
    
    private boolean isOpen(final Node node) {
        return node != null && !node.closed;
    }
    
    protected Node findAcceptedNode(final int x, final int y, final int z) {
        Node node = null;
        final PathType cachedPathType = this.getCachedPathType(x, y, z);
        final float pathfindingMalus = super.mob.getPathfindingMalus(cachedPathType);
        if (pathfindingMalus >= 0.0f) {
            node = this.getNode(x, y, z);
            node.type = cachedPathType;
            node.costMalus = Math.max(node.costMalus, pathfindingMalus);
            if (cachedPathType == PathType.WALKABLE) {
                final Node node2 = node;
                ++node2.costMalus;
            }
        }
        return node;
    }
    
    @Override
    protected PathType getCachedPathType(final int x, final int y, final int z) {
        return this.pathTypeByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z), l -> this.getPathTypeOfMob(super.currentContext, x, y, z, super.mob));
    }
    
    @Override
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        PathType pathTypeFromState = context.getPathTypeFromState(x, y, z);
        if (pathTypeFromState == PathType.OPEN && y >= context.level().getMinY() + 1) {
            final BlockPos blockPos = new BlockPos(x, y - 1, z);
            final PathType pathTypeFromState2 = context.getPathTypeFromState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            if (pathTypeFromState2 == PathType.DAMAGE_FIRE || pathTypeFromState2 == PathType.LAVA) {
                pathTypeFromState = PathType.DAMAGE_FIRE;
            }
            else if (pathTypeFromState2 == PathType.DAMAGE_OTHER) {
                pathTypeFromState = PathType.DAMAGE_OTHER;
            }
            else if (pathTypeFromState2 == PathType.COCOA) {
                pathTypeFromState = PathType.COCOA;
            }
            else if (pathTypeFromState2 == PathType.FENCE) {
                if (!blockPos.equals(context.mobPosition())) {
                    pathTypeFromState = PathType.FENCE;
                }
            }
            else {
                pathTypeFromState = ((pathTypeFromState2 != PathType.WALKABLE && pathTypeFromState2 != PathType.OPEN && pathTypeFromState2 != PathType.WATER) ? PathType.WALKABLE : PathType.OPEN);
            }
        }
        if (pathTypeFromState == PathType.WALKABLE || pathTypeFromState == PathType.OPEN) {
            pathTypeFromState = WalkNodeEvaluator.checkNeighbourBlocks(context, x, y, z, pathTypeFromState);
        }
        return pathTypeFromState;
    }
    
    private Iterable<BlockPos> iteratePathfindingStartNodeCandidatePositions(final Mob mob) {
        final AABB boundingBox = mob.getBoundingBox();
        final boolean flag = boundingBox.getSize() < 1.0;
        if (!flag) {
            return List.of(BlockPos.containing(boundingBox.minX, mob.getBlockY(), boundingBox.minZ), BlockPos.containing(boundingBox.minX, mob.getBlockY(), boundingBox.maxZ), BlockPos.containing(boundingBox.maxX, mob.getBlockY(), boundingBox.minZ), BlockPos.containing(boundingBox.maxX, mob.getBlockY(), boundingBox.maxZ));
        }
        final double max = Math.max(0.0, 1.100000023841858 - boundingBox.getZsize());
        final double max2 = Math.max(0.0, 1.100000023841858 - boundingBox.getXsize());
        final double max3 = Math.max(0.0, 1.100000023841858 - boundingBox.getYsize());
        final AABB aabb = boundingBox.inflate(max2, max3, max);
        return BlockPos.randomBetweenClosed(mob.getRandom(), 10, Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ));
    }
}
