// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.CollisionGetter;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.core.Direction;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.phys.AABB;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;

public class WalkNodeEvaluator extends NodeEvaluator
{
    public static final double SPACE_BETWEEN_WALL_POSTS = 0.5;
    private static final double DEFAULT_MOB_JUMP_HEIGHT = 1.125;
    private final Long2ObjectMap<PathType> pathTypesByPosCacheByMob;
    private final Object2BooleanMap<AABB> collisionCache;
    private final Node[] reusableNeighbors;
    private static final byte[] NEIGHBOR_OFFSETS_FLAT;
    private static final int NEIGHBOR_OFFSETS_FLAT_LENGTH;
    
    public WalkNodeEvaluator() {
        this.pathTypesByPosCacheByMob = new Long2ObjectOpenHashMap<PathType>();
        this.collisionCache = new Object2BooleanOpenHashMap<AABB>();
        this.reusableNeighbors = new Node[Direction.Plane.HORIZONTAL.length()];
    }
    
    @Override
    public void prepare(final PathNavigationRegion level, final Mob mob) {
        super.prepare(level, mob);
        mob.onPathfindingStart();
    }
    
    @Override
    public void done() {
        super.mob.onPathfindingDone();
        this.pathTypesByPosCacheByMob.clear();
        this.collisionCache.clear();
        super.done();
    }
    
    @Override
    public Node getStart() {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int blockY = super.mob.getBlockY();
        BlockState blockState = super.currentContext.getBlockState(mutableBlockPos.set(super.mob.getX(), blockY, super.mob.getZ()));
        if (!super.mob.canStandOnFluid(blockState.getFluidState())) {
            if (this.canFloat() && super.mob.isInWater()) {
                while (blockState.is(Blocks.WATER) || blockState.getFluidState() == Fluids.WATER.getSource(false)) {
                    blockState = super.currentContext.getBlockState(mutableBlockPos.set(super.mob.getX(), ++blockY, super.mob.getZ()));
                }
                --blockY;
            }
            else if (super.mob.onGround()) {
                blockY = Mth.floor(super.mob.getY() + 0.5);
            }
            else {
                mutableBlockPos.set(super.mob.getX(), super.mob.getY() + 1.0, super.mob.getZ());
                while (mutableBlockPos.getY() > super.currentContext.level().getMinY()) {
                    blockY = mutableBlockPos.getY();
                    mutableBlockPos.setY(mutableBlockPos.getY() - 1);
                    final BlockState blockState2 = super.currentContext.getBlockState(mutableBlockPos);
                    if (!blockState2.isAir() && !blockState2.isPathfindable(PathComputationType.LAND)) {
                        break;
                    }
                }
            }
        }
        else {
            while (super.mob.canStandOnFluid(blockState.getFluidState())) {
                blockState = super.currentContext.getBlockState(mutableBlockPos.set(super.mob.getX(), ++blockY, super.mob.getZ()));
            }
            --blockY;
        }
        final BlockPos blockPos = super.mob.blockPosition();
        if (!this.canStartAt(mutableBlockPos.set(blockPos.getX(), blockY, blockPos.getZ()))) {
            final AABB boundingBox = super.mob.getBoundingBox();
            if (this.canStartAt(mutableBlockPos.set(boundingBox.minX, blockY, boundingBox.minZ)) || this.canStartAt(mutableBlockPos.set(boundingBox.minX, blockY, boundingBox.maxZ)) || this.canStartAt(mutableBlockPos.set(boundingBox.maxX, blockY, boundingBox.minZ)) || this.canStartAt(mutableBlockPos.set(boundingBox.maxX, blockY, boundingBox.maxZ))) {
                return this.getStartNode(mutableBlockPos);
            }
        }
        return this.getStartNode(new BlockPos(blockPos.getX(), blockY, blockPos.getZ()));
    }
    
    protected Node getStartNode(final BlockPos pos) {
        final Node node = this.getNode(pos);
        node.type = this.getCachedPathType(node.x, node.y, node.z);
        node.costMalus = super.mob.getPathfindingMalus(node.type);
        return node;
    }
    
    protected boolean canStartAt(final BlockPos pos) {
        final PathType cachedPathType = this.getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return cachedPathType != PathType.OPEN && super.mob.getPathfindingMalus(cachedPathType) >= 0.0f;
    }
    
    @Override
    public Target getTarget(final double x, final double y, final double z) {
        return this.getTargetNodeAt(x, y, z);
    }
    
    @Override
    public int getNeighbors(final Node[] outputArray, final Node node) {
        int i = 0;
        int i2 = 0;
        final PathType cachedPathType = this.getCachedPathType(node.x, node.y + 1, node.z);
        final PathType cachedPathType2 = this.getCachedPathType(node.x, node.y, node.z);
        if (super.mob.getPathfindingMalus(cachedPathType) >= 0.0f && cachedPathType2 != PathType.STICKY_HONEY) {
            i2 = Mth.floor(Math.max(1.0f, super.mob.maxUpStep()));
        }
        final double floorLevel = this.getFloorLevel(new BlockPos(node.x, node.y, node.z));
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final Node node2 = this.findAcceptedNode(node.x + direction.getStepX(), node.y, node.z + direction.getStepZ(), i2, floorLevel, direction, cachedPathType2);
            this.reusableNeighbors[direction.get2DDataValue()] = node2;
            if (this.isNeighborValid(node2, node)) {
                outputArray[i++] = node2;
            }
        }
        for (final Direction directionx : Direction.Plane.HORIZONTAL) {
            final Direction clockWise = directionx.getClockWise();
            if (this.isDiagonalValid(node, this.reusableNeighbors[directionx.get2DDataValue()], this.reusableNeighbors[clockWise.get2DDataValue()])) {
                final Node node3 = this.findAcceptedNode(node.x + directionx.getStepX() + clockWise.getStepX(), node.y, node.z + directionx.getStepZ() + clockWise.getStepZ(), i2, floorLevel, directionx, cachedPathType2);
                if (!this.isDiagonalValid(node3)) {
                    continue;
                }
                outputArray[i++] = node3;
            }
        }
        return i;
    }
    
    protected boolean isNeighborValid(final Node neighbor, final Node node) {
        return neighbor != null && !neighbor.closed && (neighbor.costMalus >= 0.0f || node.costMalus < 0.0f);
    }
    
    protected boolean isDiagonalValid(final Node root, final Node xNode, final Node zNode) {
        if (zNode == null || xNode == null || zNode.y > root.y || xNode.y > root.y) {
            return false;
        }
        if (xNode.type != PathType.WALKABLE_DOOR && zNode.type != PathType.WALKABLE_DOOR) {
            final boolean flag = zNode.type == PathType.FENCE && xNode.type == PathType.FENCE && super.mob.getBbWidth() < 0.5;
            return (zNode.y < root.y || zNode.costMalus >= 0.0f || flag) && (xNode.y < root.y || xNode.costMalus >= 0.0f || flag);
        }
        return false;
    }
    
    protected boolean isDiagonalValid(final Node node) {
        return node != null && !node.closed && node.type != PathType.WALKABLE_DOOR && node.costMalus >= 0.0f;
    }
    
    private static boolean doesBlockHavePartialCollision(final PathType pathType) {
        return pathType == PathType.FENCE || pathType == PathType.DOOR_WOOD_CLOSED || pathType == PathType.DOOR_IRON_CLOSED;
    }
    
    private boolean canReachWithoutCollision(final Node node) {
        AABB boundingBox = super.mob.getBoundingBox();
        Vec3 vec3 = new Vec3(node.x - super.mob.getX() + boundingBox.getXsize() / 2.0, node.y - super.mob.getY() + boundingBox.getYsize() / 2.0, node.z - super.mob.getZ() + boundingBox.getZsize() / 2.0);
        final int ceil = Mth.ceil(vec3.length() / boundingBox.getSize());
        vec3 = vec3.scale(1.0f / ceil);
        for (int i = 1; i <= ceil; ++i) {
            boundingBox = boundingBox.move(vec3);
            if (this.hasCollisions(boundingBox)) {
                return false;
            }
        }
        return true;
    }
    
    protected double getFloorLevel(final BlockPos pos) {
        final BlockGetter blockGetter = super.currentContext.level();
        return ((this.canFloat() || this.isAmphibious()) && blockGetter.getFluidState(pos).is(FluidTags.WATER)) ? (pos.getY() + 0.5) : getFloorLevel(blockGetter, pos);
    }
    
    public static double getFloorLevel(final BlockGetter level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final VoxelShape collisionShape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
        return blockPos.getY() + (collisionShape.isEmpty() ? 0.0 : collisionShape.max(Direction.Axis.Y));
    }
    
    protected boolean isAmphibious() {
        return false;
    }
    
    protected Node findAcceptedNode(final int x, final int y, final int z, final int verticalDeltaLimit, final double nodeFloorLevel, final Direction direction, final PathType pathType) {
        Node node = null;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final double floorLevel = this.getFloorLevel(mutableBlockPos.set(x, y, z));
        if (floorLevel - nodeFloorLevel > this.getMobJumpHeight()) {
            return null;
        }
        final PathType cachedPathType = this.getCachedPathType(x, y, z);
        final float pathfindingMalus = super.mob.getPathfindingMalus(cachedPathType);
        if (pathfindingMalus >= 0.0f) {
            node = this.getNodeAndUpdateCostToMax(x, y, z, cachedPathType, pathfindingMalus);
        }
        if (doesBlockHavePartialCollision(pathType) && node != null && node.costMalus >= 0.0f && !this.canReachWithoutCollision(node)) {
            node = null;
        }
        if (cachedPathType != PathType.WALKABLE && (!this.isAmphibious() || cachedPathType != PathType.WATER)) {
            if ((node == null || node.costMalus < 0.0f) && verticalDeltaLimit > 0 && (cachedPathType != PathType.FENCE || this.canWalkOverFences()) && cachedPathType != PathType.UNPASSABLE_RAIL && cachedPathType != PathType.TRAPDOOR && cachedPathType != PathType.POWDER_SNOW) {
                node = this.tryJumpOn(x, y, z, verticalDeltaLimit, nodeFloorLevel, direction, pathType, mutableBlockPos);
            }
            else if (!this.isAmphibious() && cachedPathType == PathType.WATER && !this.canFloat()) {
                node = this.tryFindFirstNonWaterBelow(x, y, z, node);
            }
            else if (cachedPathType == PathType.OPEN) {
                node = this.tryFindFirstGroundNodeBelow(x, y, z);
            }
            else if (doesBlockHavePartialCollision(cachedPathType) && node == null) {
                node = this.getClosedNode(x, y, z, cachedPathType);
            }
            return node;
        }
        return node;
    }
    
    private double getMobJumpHeight() {
        return Math.max(1.125, super.mob.maxUpStep());
    }
    
    private Node getNodeAndUpdateCostToMax(final int x, final int y, final int z, final PathType pathType, final float malus) {
        final Node node = this.getNode(x, y, z);
        node.type = pathType;
        node.costMalus = Math.max(node.costMalus, malus);
        return node;
    }
    
    private Node getBlockedNode(final int x, final int y, final int z) {
        final Node node = this.getNode(x, y, z);
        node.type = PathType.BLOCKED;
        node.costMalus = -1.0f;
        return node;
    }
    
    private Node getClosedNode(final int x, final int y, final int z, final PathType pathType) {
        final Node node = this.getNode(x, y, z);
        node.closed = true;
        node.type = pathType;
        node.costMalus = pathType.getMalus();
        return node;
    }
    
    private Node tryJumpOn(final int x, final int y, final int z, final int verticalDeltaLimit, final double nodeFloorLevel, final Direction direction, final PathType pathType, final BlockPos.MutableBlockPos pos) {
        final Node node = this.findAcceptedNode(x, y + 1, z, verticalDeltaLimit - 1, nodeFloorLevel, direction, pathType);
        if (node == null) {
            return null;
        }
        if (super.mob.getBbWidth() >= 1.0f) {
            return node;
        }
        if (node.type != PathType.OPEN && node.type != PathType.WALKABLE) {
            return node;
        }
        final double d = x - direction.getStepX() + 0.5;
        final double d2 = z - direction.getStepZ() + 0.5;
        final double d3 = super.mob.getBbWidth() / 2.0;
        final AABB aabb = new AABB(d - d3, this.getFloorLevel(pos.set(d, y + 1, d2)) + 0.001, d2 - d3, d + d3, super.mob.getBbHeight() + this.getFloorLevel(pos.set(node.x, node.y, (double)node.z)) - 0.002, d2 + d3);
        return this.hasCollisions(aabb) ? null : node;
    }
    
    private Node tryFindFirstNonWaterBelow(final int x, int y, final int z, Node node) {
        --y;
        while (y > super.mob.level().getMinY()) {
            final PathType cachedPathType = this.getCachedPathType(x, y, z);
            if (cachedPathType != PathType.WATER) {
                return node;
            }
            node = this.getNodeAndUpdateCostToMax(x, y, z, cachedPathType, super.mob.getPathfindingMalus(cachedPathType));
            --y;
        }
        return node;
    }
    
    private Node tryFindFirstGroundNodeBelow(final int x, final int y, final int z) {
        int i = y - 1;
        while (i >= super.mob.level().getMinY()) {
            if (y - i > super.mob.getMaxFallDistance()) {
                return this.getBlockedNode(x, i, z);
            }
            final PathType cachedPathType = this.getCachedPathType(x, i, z);
            final float pathfindingMalus = super.mob.getPathfindingMalus(cachedPathType);
            if (cachedPathType != PathType.OPEN) {
                if (pathfindingMalus >= 0.0f) {
                    return this.getNodeAndUpdateCostToMax(x, i, z, cachedPathType, pathfindingMalus);
                }
                return this.getBlockedNode(x, i, z);
            }
            else {
                --i;
            }
        }
        return this.getBlockedNode(x, y, z);
    }
    
    private boolean hasCollisions(final AABB boundingBox) {
        return this.collisionCache.computeIfAbsent(boundingBox, key -> !super.currentContext.level().noCollision(super.mob, boundingBox));
    }
    
    protected PathType getCachedPathType(final int x, final int y, final int z) {
        return this.pathTypesByPosCacheByMob.computeIfAbsent(BlockPos.asLong(x, y, z), l -> this.getPathTypeOfMob(super.currentContext, x, y, z, super.mob));
    }
    
    @Override
    public PathType getPathTypeOfMob(final PathfindingContext context, final int x, final int y, final int z, final Mob mob) {
        final Set<PathType> pathTypeWithinMobBb = this.getPathTypeWithinMobBB(context, x, y, z);
        if (pathTypeWithinMobBb.contains(PathType.FENCE)) {
            return PathType.FENCE;
        }
        if (pathTypeWithinMobBb.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL;
        }
        PathType pathType = PathType.BLOCKED;
        for (final PathType pathType2 : pathTypeWithinMobBb) {
            if (mob.getPathfindingMalus(pathType2) < 0.0f) {
                return pathType2;
            }
            if (mob.getPathfindingMalus(pathType2) < mob.getPathfindingMalus(pathType)) {
                continue;
            }
            pathType = pathType2;
        }
        return (super.entityWidth <= 1 && pathType != PathType.OPEN && mob.getPathfindingMalus(pathType) == 0.0f && this.getPathType(context, x, y, z) == PathType.OPEN) ? PathType.OPEN : pathType;
    }
    
    public Set<PathType> getPathTypeWithinMobBB(final PathfindingContext context, final int x, final int y, final int z) {
        final EnumSet<PathType> set = EnumSet.noneOf(PathType.class);
        for (int i = 0; i < super.entityWidth; ++i) {
            for (int i2 = 0; i2 < super.entityHeight; ++i2) {
                for (int i3 = 0; i3 < super.entityDepth; ++i3) {
                    final int i4 = i + x;
                    final int i5 = i2 + y;
                    final int i6 = i3 + z;
                    PathType pathType = this.getPathType(context, i4, i5, i6);
                    final BlockPos blockPos = super.mob.blockPosition();
                    final boolean canPassDoors = this.canPassDoors();
                    if (pathType == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && canPassDoors) {
                        pathType = PathType.WALKABLE_DOOR;
                    }
                    if (pathType == PathType.DOOR_OPEN && !canPassDoors) {
                        pathType = PathType.BLOCKED;
                    }
                    if (pathType == PathType.RAIL && this.getPathType(context, blockPos.getX(), blockPos.getY(), blockPos.getZ()) != PathType.RAIL && this.getPathType(context, blockPos.getX(), blockPos.getY() - 1, blockPos.getZ()) != PathType.RAIL) {
                        pathType = PathType.UNPASSABLE_RAIL;
                    }
                    set.add(pathType);
                }
            }
        }
        return set;
    }
    
    @Override
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        return getPathTypeStatic(context, new BlockPos.MutableBlockPos(x, y, z));
    }
    
    public static PathType getPathTypeStatic(final Mob mob, final BlockPos pos) {
        return getPathTypeStatic(new PathfindingContext(mob.level(), mob), pos.mutable());
    }
    
    public static PathType getPathTypeStatic(final PathfindingContext context, final BlockPos.MutableBlockPos pos) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final PathType pathTypeFromState = context.getPathTypeFromState(x, y, z);
        if (pathTypeFromState == PathType.OPEN && y >= context.level().getMinY() + 1) {
            return switch (context.getPathTypeFromState(x, y - 1, z)) {
                case OPEN,  WATER,  LAVA,  WALKABLE -> PathType.OPEN;
                case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
                case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
                case STICKY_HONEY -> PathType.STICKY_HONEY;
                case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
                case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
                case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
                default -> checkNeighbourBlocks(context, x, y, z, PathType.WALKABLE);
            };
        }
        return pathTypeFromState;
    }
    
    public static PathType checkNeighbourBlocks(final PathfindingContext context, final int x, final int y, final int z, final PathType pathType) {
        int itr = 0;
        while (itr < WalkNodeEvaluator.NEIGHBOR_OFFSETS_FLAT_LENGTH) {
            final PathType pathTypeFromState = context.getPathTypeFromState(x + WalkNodeEvaluator.NEIGHBOR_OFFSETS_FLAT[itr], y + WalkNodeEvaluator.NEIGHBOR_OFFSETS_FLAT[itr + 1], z + WalkNodeEvaluator.NEIGHBOR_OFFSETS_FLAT[itr + 2]);
            switch (pathTypeFromState) {
                case DAMAGE_OTHER: {
                    return PathType.DAMAGE_OTHER;
                }
                case LAVA:
                case DAMAGE_FIRE: {
                    return PathType.DANGER_FIRE;
                }
                case WATER: {
                    return PathType.WATER_BORDER;
                }
                case DAMAGE_CAUTIOUS: {
                    return PathType.DAMAGE_CAUTIOUS;
                }
                default: {
                    itr += 3;
                    continue;
                }
            }
        }
        return pathType;
    }
    
    protected static PathType getPathTypeFromState(final BlockGetter level, final BlockPos pos) {
        final BlockState blockState = level.getBlockStateIfLoaded(pos);
        if (blockState == null) {
            return PathType.BLOCKED;
        }
        return ((BlockBehaviour.BlockStateBase)blockState).pathType;
    }
    
    public static PathType getPathTypeFromStateInternal(final BlockState blockState) {
        final Block block = blockState.getBlock();
        if (blockState.isAir()) {
            return PathType.OPEN;
        }
        if (blockState.is(BlockTags.TRAPDOORS) || blockState.is(Blocks.LILY_PAD) || blockState.is(Blocks.BIG_DRIPLEAF)) {
            return PathType.TRAPDOOR;
        }
        if (blockState.is(Blocks.POWDER_SNOW)) {
            return PathType.POWDER_SNOW;
        }
        if (blockState.is(Blocks.CACTUS) || blockState.is(Blocks.SWEET_BERRY_BUSH)) {
            return PathType.DAMAGE_OTHER;
        }
        if (blockState.is(Blocks.HONEY_BLOCK)) {
            return PathType.STICKY_HONEY;
        }
        if (blockState.is(Blocks.COCOA)) {
            return PathType.COCOA;
        }
        if (blockState.is(Blocks.WITHER_ROSE) || blockState.is(Blocks.POINTED_DRIPSTONE)) {
            return PathType.DAMAGE_CAUTIOUS;
        }
        final FluidState fluidState = blockState.getFluidState();
        if (fluidState.is(FluidTags.LAVA)) {
            return PathType.LAVA;
        }
        if (NodeEvaluator.isBurningBlock(blockState)) {
            return PathType.DAMAGE_FIRE;
        }
        if (block instanceof final DoorBlock doorBlock) {
            if (blockState.getValue((Property<Boolean>)DoorBlock.OPEN)) {
                return PathType.DOOR_OPEN;
            }
            return doorBlock.type().canOpenByHand() ? PathType.DOOR_WOOD_CLOSED : PathType.DOOR_IRON_CLOSED;
        }
        else {
            if (block instanceof BaseRailBlock) {
                return PathType.RAIL;
            }
            if (block instanceof LeavesBlock) {
                return PathType.LEAVES;
            }
            if (blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS) || (block instanceof FenceGateBlock && !blockState.getValue((Property<Boolean>)FenceGateBlock.OPEN))) {
                return PathType.FENCE;
            }
            if (!blockState.isPathfindable(PathComputationType.LAND)) {
                return PathType.BLOCKED;
            }
            return fluidState.is(FluidTags.WATER) ? PathType.WATER : PathType.OPEN;
        }
    }
    
    static {
        NEIGHBOR_OFFSETS_FLAT = new byte[] { -1, -1, -1, -1, -1, 0, -1, -1, 1, -1, 0, -1, -1, 0, 0, -1, 0, 1, -1, 1, -1, -1, 1, 0, -1, 1, 1, 0, -1, -1, 0, -1, 1, 0, 0, -1, 0, 0, 1, 0, 1, -1, 0, 1, 1, 1, -1, -1, 1, -1, 0, 1, -1, 1, 1, 0, -1, 1, 0, 0, 1, 0, 1, 1, 1, -1, 1, 1, 0, 1, 1, 1 };
        NEIGHBOR_OFFSETS_FLAT_LENGTH = WalkNodeEvaluator.NEIGHBOR_OFFSETS_FLAT.length;
    }
}
