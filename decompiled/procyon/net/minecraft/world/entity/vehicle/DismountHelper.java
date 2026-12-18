// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle;

import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.EntityType;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.core.Direction;

public class DismountHelper
{
    public static int[][] offsetsForDirection(final Direction direction) {
        final Direction clockWise = direction.getClockWise();
        final Direction opposite = clockWise.getOpposite();
        final Direction opposite2 = direction.getOpposite();
        return new int[][] { { clockWise.getStepX(), clockWise.getStepZ() }, { opposite.getStepX(), opposite.getStepZ() }, { opposite2.getStepX() + clockWise.getStepX(), opposite2.getStepZ() + clockWise.getStepZ() }, { opposite2.getStepX() + opposite.getStepX(), opposite2.getStepZ() + opposite.getStepZ() }, { direction.getStepX() + clockWise.getStepX(), direction.getStepZ() + clockWise.getStepZ() }, { direction.getStepX() + opposite.getStepX(), direction.getStepZ() + opposite.getStepZ() }, { opposite2.getStepX(), opposite2.getStepZ() }, { direction.getStepX(), direction.getStepZ() } };
    }
    
    public static boolean isBlockFloorValid(final double distance) {
        return !Double.isInfinite(distance) && distance < 1.0;
    }
    
    public static boolean canDismountTo(final CollisionGetter level, final LivingEntity passenger, final AABB boundingBox) {
        for (final VoxelShape voxelShape : level.getBlockCollisions(passenger, boundingBox)) {
            if (!voxelShape.isEmpty()) {
                return false;
            }
        }
        return level.getWorldBorder().isWithinBounds(boundingBox);
    }
    
    public static boolean canDismountTo(final CollisionGetter level, final Vec3 offset, final LivingEntity passenger, final Pose pose) {
        return canDismountTo(level, passenger, passenger.getLocalBoundsForPose(pose).move(offset));
    }
    
    public static VoxelShape nonClimbableShape(final BlockGetter level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return (!blockState.is(BlockTags.CLIMBABLE) && (!(blockState.getBlock() instanceof TrapDoorBlock) || !blockState.getValue((Property<Boolean>)TrapDoorBlock.OPEN))) ? blockState.getCollisionShape(level, pos) : Shapes.empty();
    }
    
    public static double findCeilingFrom(final BlockPos pos, final int ceiling, final Function<BlockPos, VoxelShape> shapeForPos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        int i = 0;
        while (i < ceiling) {
            final VoxelShape voxelShape = shapeForPos.apply(mutableBlockPos);
            if (!voxelShape.isEmpty()) {
                return pos.getY() + i + voxelShape.min(Direction.Axis.Y);
            }
            ++i;
            mutableBlockPos.move(Direction.UP);
        }
        return Double.POSITIVE_INFINITY;
    }
    
    public static Vec3 findSafeDismountLocation(final EntityType<?> entityType, final CollisionGetter level, final BlockPos pos, final boolean onlySafePositions) {
        if (onlySafePositions && entityType.isBlockDangerous(level.getBlockState(pos))) {
            return null;
        }
        final double blockFloorHeight = level.getBlockFloorHeight(nonClimbableShape(level, pos), () -> nonClimbableShape(level, pos.below()));
        if (!isBlockFloorValid(blockFloorHeight)) {
            return null;
        }
        if (onlySafePositions && blockFloorHeight <= 0.0 && entityType.isBlockDangerous(level.getBlockState(pos.below()))) {
            return null;
        }
        final Vec3 vec3 = Vec3.upFromBottomCenterOf(pos, blockFloorHeight);
        final AABB aabb = entityType.getDimensions().makeBoundingBox(vec3);
        for (final VoxelShape voxelShape : level.getBlockCollisions(null, aabb)) {
            if (!voxelShape.isEmpty()) {
                return null;
            }
        }
        if (entityType != EntityType.PLAYER || (!level.getBlockState(pos).is(BlockTags.INVALID_SPAWN_INSIDE) && !level.getBlockState(pos.above()).is(BlockTags.INVALID_SPAWN_INSIDE))) {
            return level.getWorldBorder().isWithinBounds(aabb) ? vec3 : null;
        }
        return null;
    }
}
