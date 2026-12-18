/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public interface CollisionGetter
extends BlockGetter {
    public WorldBorder getWorldBorder();

    public @Nullable BlockGetter getChunkForCollisions(int var1, int var2);

    default public boolean isUnobstructed(@Nullable Entity entity, VoxelShape shape) {
        return true;
    }

    default public boolean isUnobstructed(BlockState state, BlockPos pos, CollisionContext context) {
        VoxelShape collisionShape = state.getCollisionShape(this, pos, context);
        return collisionShape.isEmpty() || this.isUnobstructed(null, collisionShape.move(pos));
    }

    default public boolean isUnobstructed(Entity entity) {
        return this.isUnobstructed(entity, Shapes.create(entity.getBoundingBox()));
    }

    default public boolean noCollision(AABB collisionBox) {
        return this.noCollision(null, collisionBox);
    }

    default public boolean noCollision(Entity entity) {
        return this.noCollision(entity, entity.getBoundingBox());
    }

    default public boolean noCollision(@Nullable Entity entity, AABB collisionBox) {
        return this.noCollision(entity, collisionBox, false);
    }

    default public boolean noCollision(@Nullable Entity entity, AABB collisionBox, boolean checkLiquid) {
        return this.noBlockCollision(entity, collisionBox, checkLiquid) && this.noEntityCollision(entity, collisionBox) && this.noBorderCollision(entity, collisionBox);
    }

    default public boolean noBlockCollision(@Nullable Entity entity, AABB boundingBox) {
        return this.noBlockCollision(entity, boundingBox, false);
    }

    default public boolean noBlockCollision(@Nullable Entity entity, AABB aabb, boolean flag) {
        for (VoxelShape voxelShape : flag ? this.getBlockAndLiquidCollisions(entity, aabb) : this.getBlockCollisions(entity, aabb)) {
            if (voxelShape.isEmpty()) continue;
            return false;
        }
        return true;
    }

    default public boolean noEntityCollision(@Nullable Entity entity, AABB aabb) {
        return this.getEntityCollisions(entity, aabb).isEmpty();
    }

    default public boolean noBorderCollision(@Nullable Entity entity, AABB aabb) {
        if (entity == null) {
            return true;
        }
        VoxelShape voxelShape = this.borderCollision(entity, aabb);
        return voxelShape == null || !Shapes.joinIsNotEmpty(voxelShape, Shapes.create(aabb), BooleanOp.AND);
    }

    public List<VoxelShape> getEntityCollisions(@Nullable Entity var1, AABB var2);

    default public Iterable<VoxelShape> getCollisions(@Nullable Entity entity, AABB collisionBox) {
        List<VoxelShape> entityCollisions = this.getEntityCollisions(entity, collisionBox);
        Iterable<VoxelShape> blockCollisions = this.getBlockCollisions(entity, collisionBox);
        return entityCollisions.isEmpty() ? blockCollisions : Iterables.concat(entityCollisions, blockCollisions);
    }

    default public Iterable<VoxelShape> getPreMoveCollisions(@Nullable Entity entity, AABB collisionBox, Vec3 pos) {
        List<VoxelShape> entityCollisions = this.getEntityCollisions(entity, collisionBox);
        Iterable<VoxelShape> blockCollisionsFromContext = this.getBlockCollisionsFromContext(CollisionContext.withPosition(entity, pos.y), collisionBox);
        return entityCollisions.isEmpty() ? blockCollisionsFromContext : Iterables.concat(entityCollisions, blockCollisionsFromContext);
    }

    default public Iterable<VoxelShape> getBlockCollisions(@Nullable Entity entity, AABB collisionBox) {
        return this.getBlockCollisionsFromContext(entity == null ? CollisionContext.empty() : CollisionContext.of(entity), collisionBox);
    }

    default public Iterable<VoxelShape> getBlockAndLiquidCollisions(@Nullable Entity entity, AABB collisionBox) {
        return this.getBlockCollisionsFromContext(entity == null ? CollisionContext.emptyWithFluidCollisions() : CollisionContext.of(entity, true), collisionBox);
    }

    private Iterable<VoxelShape> getBlockCollisionsFromContext(CollisionContext context, AABB collisionBox) {
        return () -> new BlockCollisions<VoxelShape>(this, context, collisionBox, false, (mutableBlockPos, voxelShape) -> voxelShape);
    }

    private @Nullable VoxelShape borderCollision(Entity entity, AABB box) {
        WorldBorder worldBorder = this.getWorldBorder();
        return worldBorder.isInsideCloseToBorder(entity, box) ? worldBorder.getCollisionShape() : null;
    }

    default public BlockHitResult clipIncludingBorder(ClipContext clipContext) {
        BlockHitResult blockHitResult = this.clip(clipContext);
        WorldBorder worldBorder = this.getWorldBorder();
        if (worldBorder.isWithinBounds(clipContext.getFrom()) && !worldBorder.isWithinBounds(blockHitResult.getLocation())) {
            Vec3 vec3 = blockHitResult.getLocation().subtract(clipContext.getFrom());
            Direction approximateNearest = Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z);
            Vec3 vec31 = worldBorder.clampVec3ToBound(blockHitResult.getLocation());
            return new BlockHitResult(vec31, approximateNearest, BlockPos.containing(vec31), false, true);
        }
        return blockHitResult;
    }

    default public boolean collidesWithSuffocatingBlock(@Nullable Entity entity, AABB box) {
        BlockCollisions<VoxelShape> blockCollisions = new BlockCollisions<VoxelShape>(this, entity, box, true, (mutableBlockPos, voxelShape) -> voxelShape);
        while (blockCollisions.hasNext()) {
            if (((VoxelShape)blockCollisions.next()).isEmpty()) continue;
            return true;
        }
        return false;
    }

    default public Optional<BlockPos> findSupportingBlock(Entity entity, AABB box) {
        BlockPos blockPos = null;
        double d = Double.MAX_VALUE;
        BlockCollisions<BlockPos> blockCollisions = new BlockCollisions<BlockPos>(this, entity, box, false, (mutableBlockPos, voxelShape) -> mutableBlockPos);
        while (blockCollisions.hasNext()) {
            BlockPos blockPos1 = (BlockPos)blockCollisions.next();
            double d1 = blockPos1.distToCenterSqr(entity.position());
            if (!(d1 < d) && (d1 != d || blockPos != null && blockPos.compareTo(blockPos1) >= 0)) continue;
            blockPos = blockPos1.immutable();
            d = d1;
        }
        return Optional.ofNullable(blockPos);
    }

    default public Optional<Vec3> findFreePosition(@Nullable Entity entity, VoxelShape shape, Vec3 pos, double x, double y, double z) {
        if (shape.isEmpty()) {
            return Optional.empty();
        }
        AABB aabb = shape.bounds().inflate(x, y, z);
        VoxelShape voxelShape = StreamSupport.stream(this.getBlockCollisions(entity, aabb).spliterator(), false).filter(voxelShape2 -> this.getWorldBorder() == null || this.getWorldBorder().isWithinBounds(voxelShape2.bounds())).flatMap(voxelShape2 -> voxelShape2.toAabbs().stream()).map(aabb1 -> aabb1.inflate(x / 2.0, y / 2.0, z / 2.0)).map(Shapes::create).reduce(Shapes.empty(), Shapes::or);
        VoxelShape voxelShape1 = Shapes.join(shape, voxelShape, BooleanOp.ONLY_FIRST);
        return voxelShape1.closestPointTo(pos);
    }
}

