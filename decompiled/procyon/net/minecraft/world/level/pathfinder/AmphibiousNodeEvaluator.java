// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

public class AmphibiousNodeEvaluator extends WalkNodeEvaluator
{
    private final boolean prefersShallowSwimming;
    private float oldWalkableCost;
    private float oldWaterBorderCost;
    
    public AmphibiousNodeEvaluator(final boolean prefersShallowSwimming) {
        this.prefersShallowSwimming = prefersShallowSwimming;
    }
    
    @Override
    public void prepare(final PathNavigationRegion level, final Mob mob) {
        super.prepare(level, mob);
        mob.setPathfindingMalus(PathType.WATER, 0.0f);
        this.oldWalkableCost = mob.getPathfindingMalus(PathType.WALKABLE);
        mob.setPathfindingMalus(PathType.WALKABLE, 6.0f);
        this.oldWaterBorderCost = mob.getPathfindingMalus(PathType.WATER_BORDER);
        mob.setPathfindingMalus(PathType.WATER_BORDER, 4.0f);
    }
    
    @Override
    public void done() {
        super.mob.setPathfindingMalus(PathType.WALKABLE, this.oldWalkableCost);
        super.mob.setPathfindingMalus(PathType.WATER_BORDER, this.oldWaterBorderCost);
        super.done();
    }
    
    @Override
    public Node getStart() {
        return super.mob.isInWater() ? this.getStartNode(new BlockPos(Mth.floor(super.mob.getBoundingBox().minX), Mth.floor(super.mob.getBoundingBox().minY + 0.5), Mth.floor(super.mob.getBoundingBox().minZ))) : super.getStart();
    }
    
    @Override
    public Target getTarget(final double x, final double y, final double z) {
        return this.getTargetNodeAt(x, y + 0.5, z);
    }
    
    @Override
    public int getNeighbors(final Node[] outputArray, final Node node) {
        int i = super.getNeighbors(outputArray, node);
        final PathType cachedPathType = this.getCachedPathType(node.x, node.y + 1, node.z);
        final PathType cachedPathType2 = this.getCachedPathType(node.x, node.y, node.z);
        int floor;
        if (super.mob.getPathfindingMalus(cachedPathType) >= 0.0f && cachedPathType2 != PathType.STICKY_HONEY) {
            floor = Mth.floor(Math.max(1.0f, super.mob.maxUpStep()));
        }
        else {
            floor = 0;
        }
        final double floorLevel = this.getFloorLevel(new BlockPos(node.x, node.y, node.z));
        final Node node2 = this.findAcceptedNode(node.x, node.y + 1, node.z, Math.max(0, floor - 1), floorLevel, Direction.UP, cachedPathType2);
        final Node node3 = this.findAcceptedNode(node.x, node.y - 1, node.z, floor, floorLevel, Direction.DOWN, cachedPathType2);
        if (this.isVerticalNeighborValid(node2, node)) {
            outputArray[i++] = node2;
        }
        if (this.isVerticalNeighborValid(node3, node) && cachedPathType2 != PathType.TRAPDOOR) {
            outputArray[i++] = node3;
        }
        for (final Node node4 : outputArray) {
            if (node4.type == PathType.WATER && this.prefersShallowSwimming && node4.y < super.mob.level().getSeaLevel() - 10) {
                final Node node5 = node4;
                ++node5.costMalus;
            }
        }
        return i;
    }
    
    private boolean isVerticalNeighborValid(final Node neighbor, final Node node) {
        return this.isNeighborValid(neighbor, node) && neighbor.type == PathType.WATER;
    }
    
    @Override
    protected boolean isAmphibious() {
        return true;
    }
    
    @Override
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        final PathType pathTypeFromState = context.getPathTypeFromState(x, y, z);
        if (pathTypeFromState == PathType.WATER) {
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (final Direction direction : Direction.VALUES) {
                mutableBlockPos.set(x, y, z).move(direction);
                final PathType pathTypeFromState2 = context.getPathTypeFromState(mutableBlockPos.getX(), mutableBlockPos.getY(), mutableBlockPos.getZ());
                if (pathTypeFromState2 == PathType.BLOCKED) {
                    return PathType.WATER_BORDER;
                }
            }
            return PathType.WATER;
        }
        return super.getPathType(context, x, y, z);
    }
}
