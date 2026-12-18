// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import java.util.Map;
import com.google.common.collect.Maps;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;

public class SwimNodeEvaluator extends NodeEvaluator
{
    public final boolean allowBreaching;
    private final Long2ObjectMap<PathType> pathTypesByPosCache;
    
    public SwimNodeEvaluator(final boolean allowBreaching) {
        this.pathTypesByPosCache = new Long2ObjectOpenHashMap<PathType>();
        this.allowBreaching = allowBreaching;
    }
    
    @Override
    public void prepare(final PathNavigationRegion level, final Mob mob) {
        super.prepare(level, mob);
        this.pathTypesByPosCache.clear();
    }
    
    @Override
    public void done() {
        super.done();
        this.pathTypesByPosCache.clear();
    }
    
    @Override
    public Node getStart() {
        return this.getNode(Mth.floor(super.mob.getBoundingBox().minX), Mth.floor(super.mob.getBoundingBox().minY + 0.5), Mth.floor(super.mob.getBoundingBox().minZ));
    }
    
    @Override
    public Target getTarget(final double x, final double y, final double z) {
        return this.getTargetNodeAt(x, y, z);
    }
    
    @Override
    public int getNeighbors(final Node[] outputArray, final Node node) {
        int i = 0;
        final Map<Direction, Node> map = (Map<Direction, Node>)Maps.newEnumMap(Direction.class);
        for (final Direction direction : Direction.VALUES) {
            final Node node2 = this.findAcceptedNode(node.x + direction.getStepX(), node.y + direction.getStepY(), node.z + direction.getStepZ());
            map.put(direction, node2);
            if (this.isNodeValid(node2)) {
                outputArray[i++] = node2;
            }
        }
        for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
            final Direction clockWise = direction2.getClockWise();
            if (hasMalus(map.get(direction2)) && hasMalus(map.get(clockWise))) {
                final Node node3 = this.findAcceptedNode(node.x + direction2.getStepX() + clockWise.getStepX(), node.y, node.z + direction2.getStepZ() + clockWise.getStepZ());
                if (!this.isNodeValid(node3)) {
                    continue;
                }
                outputArray[i++] = node3;
            }
        }
        return i;
    }
    
    protected boolean isNodeValid(final Node node) {
        return node != null && !node.closed;
    }
    
    private static boolean hasMalus(final Node node) {
        return node != null && node.costMalus >= 0.0f;
    }
    
    protected Node findAcceptedNode(final int x, final int y, final int z) {
        Node node = null;
        final PathType cachedBlockType = this.getCachedBlockType(x, y, z);
        if ((this.allowBreaching && cachedBlockType == PathType.BREACH) || cachedBlockType == PathType.WATER) {
            final float pathfindingMalus = super.mob.getPathfindingMalus(cachedBlockType);
            if (pathfindingMalus >= 0.0f) {
                node = this.getNode(x, y, z);
                node.type = cachedBlockType;
                node.costMalus = Math.max(node.costMalus, pathfindingMalus);
                if (super.currentContext.level().getFluidState(new BlockPos(x, y, z)).isEmpty()) {
                    final Node node2 = node;
                    node2.costMalus += 8.0f;
                }
            }
        }
        return node;
    }
    
    protected PathType getCachedBlockType(final int x, final int y, final int z) {
        return this.pathTypesByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z), l -> this.getPathType(super.currentContext, x, y, z));
    }
    
    @Override
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        return this.getPathTypeOfMob(context, x, y, z, super.mob);
    }
    
    @Override
    public PathType getPathTypeOfMob(final PathfindingContext context, final int x, final int y, final int z, final Mob mob) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = x; i < x + super.entityWidth; ++i) {
            for (int i2 = y; i2 < y + super.entityHeight; ++i2) {
                for (int i3 = z; i3 < z + super.entityDepth; ++i3) {
                    final BlockState blockState = context.getBlockState(mutableBlockPos.set(i, i2, i3));
                    final FluidState fluidState = blockState.getFluidState();
                    if (fluidState.isEmpty() && blockState.isPathfindable(PathComputationType.WATER) && blockState.isAir()) {
                        return PathType.BREACH;
                    }
                    if (!fluidState.is(FluidTags.WATER)) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }
        final BlockState blockState2 = context.getBlockState(mutableBlockPos);
        return blockState2.isPathfindable(PathComputationType.WATER) ? PathType.WATER : PathType.BLOCKED;
    }
}
