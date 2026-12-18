// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.portal;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.BlockUtil;
import org.bukkit.World;
import org.bukkit.event.Event;
import java.util.List;
import org.bukkit.event.world.PortalCreateEvent;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.world.level.BlockGetter;
import java.util.function.Predicate;
import java.util.Optional;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class PortalShape
{
    private static final int MIN_WIDTH = 2;
    public static final int MAX_WIDTH = 21;
    private static final int MIN_HEIGHT = 3;
    public static final int MAX_HEIGHT = 21;
    private static final BlockBehaviour.StatePredicate FRAME;
    private static final float SAFE_TRAVEL_MAX_ENTITY_XY = 4.0f;
    private static final double SAFE_TRAVEL_MAX_VERTICAL_DELTA = 1.0;
    private final Direction.Axis axis;
    private final Direction rightDir;
    private final int numPortalBlocks;
    private final BlockPos bottomLeft;
    private final int height;
    private final int width;
    private final BlockStateListPopulator blocks;
    
    private PortalShape(final Direction.Axis axis, final int numPortalBlocks, final Direction rightDir, final BlockPos bottomLeft, final int width, final int height, final BlockStateListPopulator blocks) {
        this.blocks = blocks;
        this.axis = axis;
        this.numPortalBlocks = numPortalBlocks;
        this.rightDir = rightDir;
        this.bottomLeft = bottomLeft;
        this.width = width;
        this.height = height;
    }
    
    public static Optional<PortalShape> findEmptyPortalShape(final LevelAccessor level, final BlockPos bottomLeft, final Direction.Axis axis) {
        return findPortalShape(level, bottomLeft, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
    }
    
    public static Optional<PortalShape> findPortalShape(final LevelAccessor level, final BlockPos bottomLeft, final Predicate<PortalShape> predicate, final Direction.Axis axis) {
        final Optional<PortalShape> optional = Optional.of(findAnyShape(level, bottomLeft, axis)).filter(predicate);
        if (optional.isPresent()) {
            return optional;
        }
        final Direction.Axis axis2 = (axis == Direction.Axis.X) ? Direction.Axis.Z : Direction.Axis.X;
        return Optional.of(findAnyShape(level, bottomLeft, axis2)).filter(predicate);
    }
    
    public static PortalShape findAnyShape(final BlockGetter level, final BlockPos bottomLeft, final Direction.Axis axis) {
        final BlockStateListPopulator blocks = new BlockStateListPopulator(((LevelAccessor)level).getMinecraftWorld());
        final Direction direction = (axis == Direction.Axis.X) ? Direction.WEST : Direction.SOUTH;
        final BlockPos blockPos = calculateBottomLeft(level, direction, bottomLeft, blocks);
        if (blockPos == null) {
            return new PortalShape(axis, 0, direction, bottomLeft, 0, 0, blocks);
        }
        final int i = calculateWidth(level, blockPos, direction, blocks);
        if (i == 0) {
            return new PortalShape(axis, 0, direction, blockPos, 0, 0, blocks);
        }
        final MutableInt mutableInt = new MutableInt();
        final int i2 = calculateHeight(level, blockPos, direction, i, mutableInt, blocks);
        return new PortalShape(axis, mutableInt.intValue(), direction, blockPos, i, i2, blocks);
    }
    
    private static BlockPos calculateBottomLeft(final BlockGetter level, final Direction direction, BlockPos pos, final BlockStateListPopulator blocks) {
        for (int max = Math.max(level.getMinY(), pos.getY() - 21); pos.getY() > max && isEmpty(level.getBlockState(pos.below())); pos = pos.below()) {}
        final Direction opposite = direction.getOpposite();
        final int i = getDistanceUntilEdgeAboveFrame(level, pos, opposite, blocks) - 1;
        return (i < 0) ? null : pos.relative(opposite, i);
    }
    
    private static int calculateWidth(final BlockGetter level, final BlockPos bottomLeft, final Direction direction, final BlockStateListPopulator blocks) {
        final int distanceUntilEdgeAboveFrame = getDistanceUntilEdgeAboveFrame(level, bottomLeft, direction, blocks);
        return (distanceUntilEdgeAboveFrame >= 2 && distanceUntilEdgeAboveFrame <= 21) ? distanceUntilEdgeAboveFrame : 0;
    }
    
    private static int getDistanceUntilEdgeAboveFrame(final BlockGetter level, final BlockPos pos, final Direction direction, final BlockStateListPopulator blocks) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = 0;
        while (i <= 21) {
            mutableBlockPos.set(pos).move(direction, i);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!isEmpty(blockState)) {
                if (PortalShape.FRAME.test(blockState, level, mutableBlockPos)) {
                    blocks.setBlock(mutableBlockPos, blockState, 18);
                    return i;
                }
                break;
            }
            else {
                final BlockState blockState2 = level.getBlockState(mutableBlockPos.move(Direction.DOWN));
                if (!PortalShape.FRAME.test(blockState2, level, mutableBlockPos)) {
                    break;
                }
                blocks.setBlock(mutableBlockPos, blockState2, 18);
                ++i;
            }
        }
        return 0;
    }
    
    private static int calculateHeight(final BlockGetter level, final BlockPos pos, final Direction direction, final int width, final MutableInt portalBlocks, final BlockStateListPopulator blocks) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final int distanceUntilTop = getDistanceUntilTop(level, pos, direction, mutableBlockPos, width, portalBlocks, blocks);
        return (distanceUntilTop >= 3 && distanceUntilTop <= 21 && hasTopFrame(level, pos, direction, mutableBlockPos, width, distanceUntilTop, blocks)) ? distanceUntilTop : 0;
    }
    
    private static boolean hasTopFrame(final BlockGetter level, final BlockPos pos, final Direction direction, final BlockPos.MutableBlockPos checkPos, final int width, final int distanceUntilTop, final BlockStateListPopulator blocks) {
        for (int i = 0; i < width; ++i) {
            final BlockPos.MutableBlockPos mutableBlockPos = checkPos.set(pos).move(Direction.UP, distanceUntilTop).move(direction, i);
            if (!PortalShape.FRAME.test(level.getBlockState(mutableBlockPos), level, mutableBlockPos)) {
                return false;
            }
            blocks.setBlock(mutableBlockPos, level.getBlockState(mutableBlockPos), 18);
        }
        return true;
    }
    
    private static int getDistanceUntilTop(final BlockGetter level, final BlockPos pos, final Direction direction, final BlockPos.MutableBlockPos checkPos, final int width, final MutableInt portalBlocks, final BlockStateListPopulator blocks) {
        for (int i = 0; i < 21; ++i) {
            checkPos.set(pos).move(Direction.UP, i).move(direction, -1);
            if (!PortalShape.FRAME.test(level.getBlockState(checkPos), level, checkPos)) {
                return i;
            }
            checkPos.set(pos).move(Direction.UP, i).move(direction, width);
            if (!PortalShape.FRAME.test(level.getBlockState(checkPos), level, checkPos)) {
                return i;
            }
            for (int i2 = 0; i2 < width; ++i2) {
                checkPos.set(pos).move(Direction.UP, i).move(direction, i2);
                final BlockState blockState = level.getBlockState(checkPos);
                if (!isEmpty(blockState)) {
                    return i;
                }
                if (blockState.is(Blocks.NETHER_PORTAL)) {
                    portalBlocks.increment();
                }
            }
            blocks.setBlock(checkPos.set(pos).move(Direction.UP, i).move(direction, -1), level.getBlockState(checkPos), 18);
            blocks.setBlock(checkPos.set(pos).move(Direction.UP, i).move(direction, width), level.getBlockState(checkPos), 18);
        }
        return 21;
    }
    
    private static boolean isEmpty(final BlockState state) {
        return state.isAir() || state.is(BlockTags.FIRE) || state.is(Blocks.NETHER_PORTAL);
    }
    
    public boolean isValid() {
        return this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
    }
    
    public boolean createPortalBlocks(final LevelAccessor level, final Entity entity) {
        final World bworld = level.getMinecraftWorld().getWorld();
        final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.NETHER_PORTAL.defaultBlockState()).setValue(NetherPortalBlock.AXIS, this.axis);
        BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)).forEach(pos -> this.blocks.setBlock(pos, blockState, 18));
        final PortalCreateEvent event = new PortalCreateEvent((List<org.bukkit.block.BlockState>)this.blocks.getSnapshotBlocks(), bworld, (entity == null) ? null : entity.getBukkitEntity(), PortalCreateEvent.CreateReason.FIRE);
        level.getMinecraftWorld().getServer().server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)).forEach(pos -> level.setBlock(pos, blockState, 18));
        return true;
    }
    
    public boolean isComplete() {
        return this.isValid() && this.numPortalBlocks == this.width * this.height;
    }
    
    public static Vec3 getRelativePosition(final BlockUtil.FoundRectangle foundRectangle, final Direction.Axis axis, final Vec3 pos, final EntityDimensions entityDimensions) {
        final double d = foundRectangle.axis1Size - (double)entityDimensions.width();
        final double d2 = foundRectangle.axis2Size - (double)entityDimensions.height();
        final BlockPos blockPos = foundRectangle.minCorner;
        double d4;
        if (d > 0.0) {
            final double d3 = blockPos.get(axis) + entityDimensions.width() / 2.0;
            d4 = Mth.clamp(Mth.inverseLerp(pos.get(axis) - d3, 0.0, d), 0.0, 1.0);
        }
        else {
            d4 = 0.5;
        }
        double d3;
        if (d2 > 0.0) {
            final Direction.Axis axis2 = Direction.Axis.Y;
            d3 = Mth.clamp(Mth.inverseLerp(pos.get(axis2) - blockPos.get(axis2), 0.0, d2), 0.0, 1.0);
        }
        else {
            d3 = 0.0;
        }
        final Direction.Axis axis2 = (axis == Direction.Axis.X) ? Direction.Axis.Z : Direction.Axis.X;
        final double d5 = pos.get(axis2) - (blockPos.get(axis2) + 0.5);
        return new Vec3(d4, d3, d5);
    }
    
    public static Vec3 findCollisionFreePosition(final Vec3 pos, final ServerLevel level, final Entity entity, final EntityDimensions dimensions) {
        if (dimensions.width() <= 4.0f && dimensions.height() <= 4.0f) {
            final double d = dimensions.height() / 2.0;
            final Vec3 vec3 = pos.add(0.0, d, 0.0);
            final VoxelShape voxelShape = Shapes.create(AABB.ofSize(vec3, dimensions.width(), 0.0, dimensions.width()).expandTowards(0.0, 1.0, 0.0).inflate(1.0E-6));
            final Optional<Vec3> optional = level.findFreePosition(entity, voxelShape, vec3, dimensions.width(), dimensions.height(), dimensions.width());
            final Optional<Vec3> optional2 = optional.map(freePos -> freePos.subtract(0.0, d, 0.0));
            return optional2.orElse(pos);
        }
        return pos;
    }
    
    static {
        FRAME = ((state, level, pos) -> state.is(Blocks.OBSIDIAN));
    }
}
