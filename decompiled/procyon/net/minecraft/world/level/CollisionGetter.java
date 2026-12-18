// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.stream.Stream;
import java.util.function.Function;
import java.util.stream.StreamSupport;
import java.util.Optional;
import net.minecraft.core.Position;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.google.common.collect.Iterables;
import java.util.List;
import net.minecraft.world.phys.shapes.BooleanOp;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.border.WorldBorder;

public interface CollisionGetter extends BlockGetter
{
    WorldBorder getWorldBorder();
    
    BlockGetter getChunkForCollisions(final int p0, final int p1);
    
    default boolean isUnobstructed(final Entity entity, final VoxelShape shape) {
        return true;
    }
    
    default boolean isUnobstructed(final BlockState state, final BlockPos pos, final CollisionContext context) {
        final VoxelShape collisionShape = state.getCollisionShape(this, pos, context);
        return collisionShape.isEmpty() || this.isUnobstructed(null, collisionShape.move(pos));
    }
    
    default boolean isUnobstructed(final Entity entity) {
        return this.isUnobstructed(entity, Shapes.create(entity.getBoundingBox()));
    }
    
    default boolean noCollision(final AABB collisionBox) {
        return this.noCollision(null, collisionBox);
    }
    
    default boolean noCollision(final Entity entity) {
        return this.noCollision(entity, entity.getBoundingBox());
    }
    
    default boolean noCollision(final Entity entity, final AABB collisionBox) {
        return this.noCollision(entity, collisionBox, false);
    }
    
    default boolean noCollision(final Entity entity, final AABB collisionBox, final boolean checkLiquid) {
        return this.noBlockCollision(entity, collisionBox, checkLiquid) && this.noEntityCollision(entity, collisionBox) && this.noBorderCollision(entity, collisionBox);
    }
    
    default boolean noBlockCollision(final Entity entity, final AABB boundingBox) {
        return this.noBlockCollision(entity, boundingBox, false);
    }
    
    default boolean noBlockCollision(final Entity entity, final AABB aabb, final boolean flag) {
        for (final VoxelShape voxelShape : flag ? this.getBlockAndLiquidCollisions(entity, aabb) : this.getBlockCollisions(entity, aabb)) {
            if (!voxelShape.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    default boolean noEntityCollision(final Entity entity, final AABB aabb) {
        return this.getEntityCollisions(entity, aabb).isEmpty();
    }
    
    default boolean noBorderCollision(final Entity entity, final AABB aabb) {
        if (entity == null) {
            return true;
        }
        final VoxelShape voxelShape = this.borderCollision(entity, aabb);
        return voxelShape == null || !Shapes.joinIsNotEmpty(voxelShape, Shapes.create(aabb), BooleanOp.AND);
    }
    
    List<VoxelShape> getEntityCollisions(final Entity p0, final AABB p1);
    
    default Iterable<VoxelShape> getCollisions(final Entity entity, final AABB collisionBox) {
        final List<VoxelShape> entityCollisions = this.getEntityCollisions(entity, collisionBox);
        final Iterable<VoxelShape> blockCollisions = this.getBlockCollisions(entity, collisionBox);
        return entityCollisions.isEmpty() ? blockCollisions : Iterables.concat((Iterable<? extends VoxelShape>)entityCollisions, (Iterable<? extends VoxelShape>)blockCollisions);
    }
    
    default Iterable<VoxelShape> getPreMoveCollisions(final Entity entity, final AABB collisionBox, final Vec3 pos) {
        final List<VoxelShape> entityCollisions = this.getEntityCollisions(entity, collisionBox);
        final Iterable<VoxelShape> blockCollisionsFromContext = this.getBlockCollisionsFromContext(CollisionContext.withPosition(entity, pos.y), collisionBox);
        return entityCollisions.isEmpty() ? blockCollisionsFromContext : Iterables.concat((Iterable<? extends VoxelShape>)entityCollisions, (Iterable<? extends VoxelShape>)blockCollisionsFromContext);
    }
    
    default Iterable<VoxelShape> getBlockCollisions(final Entity entity, final AABB collisionBox) {
        return this.getBlockCollisionsFromContext((entity == null) ? CollisionContext.empty() : CollisionContext.of(entity), collisionBox);
    }
    
    default Iterable<VoxelShape> getBlockAndLiquidCollisions(final Entity entity, final AABB collisionBox) {
        return this.getBlockCollisionsFromContext((entity == null) ? CollisionContext.emptyWithFluidCollisions() : CollisionContext.of(entity, true), collisionBox);
    }
    
    default Iterable<VoxelShape> getBlockCollisionsFromContext(final CollisionContext context, final AABB collisionBox) {
        return () -> new BlockCollisions<Object>(this, context, collisionBox, false, (mutableBlockPos, voxelShape) -> voxelShape);
    }
    
    default VoxelShape borderCollision(final Entity entity, final AABB box) {
        final WorldBorder worldBorder = this.getWorldBorder();
        return worldBorder.isInsideCloseToBorder(entity, box) ? worldBorder.getCollisionShape() : null;
    }
    
    default BlockHitResult clipIncludingBorder(final ClipContext clipContext) {
        final BlockHitResult blockHitResult = this.clip(clipContext);
        final WorldBorder worldBorder = this.getWorldBorder();
        if (worldBorder.isWithinBounds(clipContext.getFrom()) && !worldBorder.isWithinBounds(blockHitResult.getLocation())) {
            final Vec3 vec3 = blockHitResult.getLocation().subtract(clipContext.getFrom());
            final Direction approximateNearest = Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z);
            final Vec3 vec4 = worldBorder.clampVec3ToBound(blockHitResult.getLocation());
            return new BlockHitResult(vec4, approximateNearest, BlockPos.containing(vec4), false, true);
        }
        return blockHitResult;
    }
    
    default boolean collidesWithSuffocatingBlock(final Entity entity, final AABB box) {
        final BlockCollisions<VoxelShape> blockCollisions = new BlockCollisions<VoxelShape>(this, entity, box, true, (mutableBlockPos, voxelShape) -> voxelShape);
        while (blockCollisions.hasNext()) {
            if (!blockCollisions.next().isEmpty()) {
                return true;
            }
        }
        return false;
    }
    
    default Optional<BlockPos> findSupportingBlock(final Entity entity, final AABB box) {
        BlockPos blockPos = null;
        double d = Double.MAX_VALUE;
        final BlockCollisions<BlockPos> blockCollisions = new BlockCollisions<BlockPos>(this, entity, box, false, (mutableBlockPos, voxelShape) -> mutableBlockPos);
        while (blockCollisions.hasNext()) {
            final BlockPos blockPos2 = blockCollisions.next();
            final double d2 = blockPos2.distToCenterSqr(entity.position());
            if (d2 < d || (d2 == d && (blockPos == null || blockPos.compareTo((Vec3i)blockPos2) < 0))) {
                blockPos = blockPos2.immutable();
                d = d2;
            }
        }
        return Optional.ofNullable(blockPos);
    }
    
    default Optional<Vec3> findFreePosition(final Entity entity, final VoxelShape shape, final Vec3 pos, final double x, final double y, final double z) {
        if (shape.isEmpty()) {
            return Optional.empty();
        }
        final AABB aabb = shape.bounds().inflate(x, y, z);
        final VoxelShape voxelShape2;
        final VoxelShape voxelShape = StreamSupport.stream(this.getBlockCollisions(entity, aabb).spliterator(), false).filter(voxelShape2 -> this.getWorldBorder() == null || this.getWorldBorder().isWithinBounds(voxelShape2.bounds())).flatMap(voxelShape2 -> voxelShape2.toAabbs().stream()).map(aabb1 -> aabb1.inflate(x / 2.0, y / 2.0, z / 2.0)).map((Function<? super Object, ? extends VoxelShape>)Shapes::create).reduce(Shapes.empty(), Shapes::or);
        voxelShape2 = Shapes.join(shape, voxelShape, BooleanOp.ONLY_FIRST);
        return voxelShape2.closestPointTo(pos);
    }
}
