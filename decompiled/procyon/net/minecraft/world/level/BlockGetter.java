// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.core.Vec3i;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import com.universeprojects.util.collection.iterable.BlockPosIterator;
import net.minecraft.util.Mth;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.craftbukkit.block.CraftBlock;
import java.util.function.Predicate;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public interface BlockGetter extends LevelHeightAccessor
{
    public static final double POINT_NINETY_NINE_NINE_NINE_NINE_SQUARE = Mth.square(1.0E-5f);
    
    BlockEntity getBlockEntity(final BlockPos p0);
    
    default <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        final BlockEntity blockEntity = this.getBlockEntity(pos);
        return (blockEntity != null && blockEntity.getType() == type) ? Optional.of(blockEntity) : Optional.empty();
    }
    
    BlockState getBlockState(final BlockPos p0);
    
    BlockState getBlockStateIfLoaded(final BlockPos p0);
    
    default Block getBlockIfLoaded(final BlockPos pos) {
        final BlockState type = this.getBlockStateIfLoaded(pos);
        return (type == null) ? null : type.getBlock();
    }
    
    FluidState getFluidIfLoaded(final BlockPos p0);
    
    FluidState getFluidState(final BlockPos p0);
    
    default int getLightEmission(final BlockPos pos) {
        return this.getBlockState(pos).getLightEmission();
    }
    
    default Stream<BlockState> getBlockStates(final AABB area) {
        return BlockPos.betweenClosedStream(area).map((Function<? super BlockPos, ? extends BlockState>)this::getBlockState);
    }
    
    default BlockHitResult isBlockInLine(final ClipBlockStateContext context) {
        return traverseBlocks(context.getFrom(), context.getTo(), context, (traverseContext, traversePos) -> {
            final BlockState blockState = this.getBlockState(traversePos);
            final Vec3 vec3 = traverseContext.getFrom().subtract(traverseContext.getTo());
            Object o3 = null;
            if (traverseContext.isTargetBlock().test(blockState)) {
                new(net.minecraft.world.phys.BlockHitResult.class)();
                new BlockHitResult(traverseContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(traverseContext.getTo()), false);
            }
            else {
                o3 = null;
            }
            return o3;
        }, failContext -> {
            final Vec3 vec4 = failContext.getFrom().subtract(failContext.getTo());
            return BlockHitResult.miss(failContext.getTo(), Direction.getApproximateNearest(vec4.x, vec4.y, vec4.z), BlockPos.containing(failContext.getTo()));
        });
    }
    
    default BlockHitResult clip(final ClipContext traverseContext, final BlockPos traversePos) {
        return this.clip(traverseContext, traversePos, null);
    }
    
    default BlockHitResult clip(final ClipContext traverseContext, final BlockPos traversePos, final Predicate<? super org.bukkit.block.Block> canCollide) {
        final BlockState blockState = this.getBlockStateIfLoaded(traversePos);
        if (blockState == null) {
            final Vec3 vec3d = traverseContext.getFrom().subtract(traverseContext.getTo());
            return BlockHitResult.miss(traverseContext.getTo(), Direction.getApproximateNearest(vec3d.x, vec3d.y, vec3d.z), BlockPos.containing(traverseContext.getTo()));
        }
        if (!blockState.isAir()) {
            if (canCollide != null && this instanceof LevelAccessor) {
                final LevelAccessor levelAccessor = (LevelAccessor)this;
                if (!canCollide.test(CraftBlock.at(levelAccessor, traversePos))) {
                    return null;
                }
            }
            final FluidState fluidState = blockState.getFluidState();
            final Vec3 from = traverseContext.getFrom();
            final Vec3 to = traverseContext.getTo();
            final VoxelShape blockShape = traverseContext.getBlockShape(blockState, this, traversePos);
            final BlockHitResult blockHitResult = this.clipWithInteractionOverride(from, to, traversePos, blockShape, blockState);
            final VoxelShape fluidShape = traverseContext.getFluidShape(fluidState, this, traversePos);
            final BlockHitResult blockHitResult2 = fluidShape.clip(from, to, traversePos);
            final double d = (blockHitResult == null) ? Double.MAX_VALUE : traverseContext.getFrom().distanceToSqr(blockHitResult.getLocation());
            final double d2 = (blockHitResult2 == null) ? Double.MAX_VALUE : traverseContext.getFrom().distanceToSqr(blockHitResult2.getLocation());
            return (d <= d2) ? blockHitResult : blockHitResult2;
        }
        return null;
    }
    
    default BlockHitResult clip(final ClipContext context) {
        return this.clip(context, (Predicate<? super org.bukkit.block.Block>)null);
    }
    
    default BlockHitResult clip(final ClipContext context, final Predicate<? super org.bukkit.block.Block> canCollide) {
        return traverseBlocks(context.getFrom(), context.getTo(), context, (raytrace1, blockposition) -> this.clip(raytrace1, blockposition, canCollide), failContext -> {
            final Vec3 vec3 = failContext.getFrom().subtract(failContext.getTo());
            return BlockHitResult.miss(failContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(failContext.getTo()));
        });
    }
    
    default BlockHitResult clipWithInteractionOverride(final Vec3 startVec, final Vec3 endVec, final BlockPos pos, final VoxelShape shape, final BlockState state) {
        final BlockHitResult blockHitResult = shape.clip(startVec, endVec, pos);
        if (blockHitResult != null) {
            final BlockHitResult blockHitResult2 = state.getInteractionShape(this, pos).clip(startVec, endVec, pos);
            if (blockHitResult2 != null && blockHitResult2.getLocation().subtract(startVec).lengthSqr() < blockHitResult.getLocation().subtract(startVec).lengthSqr()) {
                return blockHitResult.withDirection(blockHitResult2.getDirection());
            }
        }
        return blockHitResult;
    }
    
    default double getBlockFloorHeight(final VoxelShape shape, final Supplier<VoxelShape> belowShapeSupplier) {
        if (!shape.isEmpty()) {
            return shape.max(Direction.Axis.Y);
        }
        final double d = belowShapeSupplier.get().max(Direction.Axis.Y);
        return (d >= 1.0) ? (d - 1.0) : Double.NEGATIVE_INFINITY;
    }
    
    default double getBlockFloorHeight(final BlockPos pos) {
        return this.getBlockFloorHeight(this.getBlockState(pos).getCollisionShape(this, pos), () -> {
            final BlockPos blockPos = pos.below();
            return this.getBlockState(blockPos).getCollisionShape(this, blockPos);
        });
    }
    
    default <T, C> T traverseBlocks(final Vec3 from, final Vec3 to, final C context, final BiFunction<C, BlockPos, T> tester, final Function<C, T> onFail) {
        if (from.equals(to)) {
            return onFail.apply(context);
        }
        final double d = Mth.lerp(-1.0E-7, to.x, from.x);
        final double d2 = Mth.lerp(-1.0E-7, to.y, from.y);
        final double d3 = Mth.lerp(-1.0E-7, to.z, from.z);
        final double d4 = Mth.lerp(-1.0E-7, from.x, to.x);
        final double d5 = Mth.lerp(-1.0E-7, from.y, to.y);
        final double d6 = Mth.lerp(-1.0E-7, from.z, to.z);
        int floor = Mth.floor(d4);
        int floor2 = Mth.floor(d5);
        int floor3 = Mth.floor(d6);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(floor, floor2, floor3);
        final T object = tester.apply(context, mutableBlockPos);
        if (object != null) {
            return object;
        }
        final double d7 = d - d4;
        final double d8 = d2 - d5;
        final double d9 = d3 - d6;
        final int i = Mth.sign(d7);
        final int i2 = Mth.sign(d8);
        final int i3 = Mth.sign(d9);
        final double d10 = (i == 0) ? Double.MAX_VALUE : (i / d7);
        final double d11 = (i2 == 0) ? Double.MAX_VALUE : (i2 / d8);
        final double d12 = (i3 == 0) ? Double.MAX_VALUE : (i3 / d9);
        double d13 = d10 * ((i > 0) ? (1.0 - Mth.frac(d4)) : Mth.frac(d4));
        double d14 = d11 * ((i2 > 0) ? (1.0 - Mth.frac(d5)) : Mth.frac(d5));
        double d15 = d12 * ((i3 > 0) ? (1.0 - Mth.frac(d6)) : Mth.frac(d6));
        while (d13 <= 1.0 || d14 <= 1.0 || d15 <= 1.0) {
            if (d13 < d14) {
                if (d13 < d15) {
                    floor += i;
                    d13 += d10;
                }
                else {
                    floor3 += i3;
                    d15 += d12;
                }
            }
            else if (d14 < d15) {
                floor2 += i2;
                d14 += d11;
            }
            else {
                floor3 += i3;
                d15 += d12;
            }
            final T object2 = tester.apply(context, mutableBlockPos.set(floor, floor2, floor3));
            if (object2 != null) {
                return object2;
            }
        }
        return onFail.apply(context);
    }
    
    default boolean forEachBlockIntersectedBetween(final Vec3 from, final Vec3 to, final AABB boundingBox, final BlockStepVisitor visitor) {
        final Vec3 vec3 = to.subtract(from);
        if (vec3.lengthSqr() < BlockGetter.POINT_NINETY_NINE_NINE_NINE_NINE_SQUARE) {
            for (final BlockPos blockPos : BlockPosIterator.iterable(boundingBox)) {
                if (!visitor.visit(blockPos, 0)) {
                    return false;
                }
            }
            return true;
        }
        final LongSet set = new LongOpenHashSet();
        for (final BlockPos blockPos2 : BlockPos.betweenCornersInDirection(boundingBox.move(vec3.scale(-1.0)), vec3)) {
            if (!visitor.visit(blockPos2, 0)) {
                return false;
            }
            set.add(blockPos2.asLong());
        }
        final int i = addCollisionsAlongTravel(set, vec3, boundingBox, visitor);
        if (i < 0) {
            return false;
        }
        for (final BlockPos blockPos3 : BlockPos.betweenCornersInDirection(boundingBox, vec3)) {
            if (set.add(blockPos3.asLong()) && !visitor.visit(blockPos3, i + 1)) {
                return false;
            }
        }
        return true;
    }
    
    default int addCollisionsAlongTravel(final LongSet output, final Vec3 travelVector, final AABB boundingBox, final BlockStepVisitor stepVisitor) {
        final double xsize = boundingBox.getXsize();
        final double ysize = boundingBox.getYsize();
        final double zsize = boundingBox.getZsize();
        final Vec3i furthestCorner = getFurthestCorner(travelVector);
        final Vec3 center = boundingBox.getCenter();
        final Vec3 vec3 = new Vec3(center.x() + xsize * 0.5 * furthestCorner.getX(), center.y() + ysize * 0.5 * furthestCorner.getY(), center.z() + zsize * 0.5 * furthestCorner.getZ());
        final Vec3 vec4 = vec3.subtract(travelVector);
        int floor = Mth.floor(vec4.x);
        int floor2 = Mth.floor(vec4.y);
        int floor3 = Mth.floor(vec4.z);
        final int i = Mth.sign(travelVector.x);
        final int i2 = Mth.sign(travelVector.y);
        final int i3 = Mth.sign(travelVector.z);
        final double d = (i == 0) ? Double.MAX_VALUE : (i / travelVector.x);
        final double d2 = (i2 == 0) ? Double.MAX_VALUE : (i2 / travelVector.y);
        final double d3 = (i3 == 0) ? Double.MAX_VALUE : (i3 / travelVector.z);
        double d4 = d * ((i > 0) ? (1.0 - Mth.frac(vec4.x)) : Mth.frac(vec4.x));
        double d5 = d2 * ((i2 > 0) ? (1.0 - Mth.frac(vec4.y)) : Mth.frac(vec4.y));
        double d6 = d3 * ((i3 > 0) ? (1.0 - Mth.frac(vec4.z)) : Mth.frac(vec4.z));
        int i4 = 0;
        while (d4 <= 1.0 || d5 <= 1.0 || d6 <= 1.0) {
            if (d4 < d5) {
                if (d4 < d6) {
                    floor += i;
                    d4 += d;
                }
                else {
                    floor3 += i3;
                    d6 += d3;
                }
            }
            else if (d5 < d6) {
                floor2 += i2;
                d5 += d2;
            }
            else {
                floor3 += i3;
                d6 += d3;
            }
            final Optional<Vec3> optional = AABB.clip(floor, floor2, floor3, floor + 1, floor2 + 1, floor3 + 1, vec4, vec3);
            if (!optional.isEmpty()) {
                ++i4;
                final Vec3 vec5 = optional.get();
                final double d7 = Mth.clamp(vec5.x, floor + 1.0E-5f, floor + 1.0 - 9.999999747378752E-6);
                final double d8 = Mth.clamp(vec5.y, floor2 + 1.0E-5f, floor2 + 1.0 - 9.999999747378752E-6);
                final double d9 = Mth.clamp(vec5.z, floor3 + 1.0E-5f, floor3 + 1.0 - 9.999999747378752E-6);
                final int floor4 = Mth.floor(d7 - xsize * furthestCorner.getX());
                final int floor5 = Mth.floor(d8 - ysize * furthestCorner.getY());
                final int floor6 = Mth.floor(d9 - zsize * furthestCorner.getZ());
                final int i5 = i4;
                for (final BlockPos blockPos : BlockPos.betweenCornersInDirection(floor, floor2, floor3, floor4, floor5, floor6, travelVector)) {
                    if (output.add(blockPos.asLong()) && !stepVisitor.visit(blockPos, i5)) {
                        return -1;
                    }
                }
            }
        }
        return i4;
    }
    
    default Vec3i getFurthestCorner(final Vec3 vector) {
        final double abs = Math.abs(Vec3.X_AXIS.dot(vector));
        final double abs2 = Math.abs(Vec3.Y_AXIS.dot(vector));
        final double abs3 = Math.abs(Vec3.Z_AXIS.dot(vector));
        final int i = (vector.x >= 0.0) ? 1 : -1;
        final int i2 = (vector.y >= 0.0) ? 1 : -1;
        final int i3 = (vector.z >= 0.0) ? 1 : -1;
        if (abs <= abs2 && abs <= abs3) {
            return new Vec3i(-i, -i3, i2);
        }
        return (abs2 <= abs3) ? new Vec3i(i3, -i2, -i) : new Vec3i(-i2, i, -i3);
    }
    
    @FunctionalInterface
    public interface BlockStepVisitor
    {
        boolean visit(final BlockPos p0, final int p1);
    }
}
