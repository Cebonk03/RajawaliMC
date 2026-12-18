// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.Validate;
import java.util.Objects;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;

public abstract class HangingEntity extends BlockAttachedEntity
{
    public static final EntityDataAccessor<Direction> DATA_DIRECTION;
    private static final Direction DEFAULT_DIRECTION;
    
    protected HangingEntity(final EntityType<? extends HangingEntity> type, final Level level) {
        super(type, level);
    }
    
    protected HangingEntity(final EntityType<? extends HangingEntity> type, final Level level, final BlockPos pos) {
        this(type, level);
        super.pos = pos;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(HangingEntity.DATA_DIRECTION, HangingEntity.DEFAULT_DIRECTION);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(HangingEntity.DATA_DIRECTION)) {
            this.setDirection(this.getDirection());
        }
    }
    
    @Override
    public Direction getDirection() {
        return super.entityData.get(HangingEntity.DATA_DIRECTION);
    }
    
    protected void setDirectionRaw(final Direction direction) {
        super.entityData.set(HangingEntity.DATA_DIRECTION, direction);
    }
    
    public void setDirection(final Direction facingDirection) {
        Objects.requireNonNull(facingDirection);
        Validate.isTrue(facingDirection.getAxis().isHorizontal());
        this.setDirectionRaw(facingDirection);
        this.setYRot((float)(facingDirection.get2DDataValue() * 90));
        super.yRotO = this.getYRot();
        this.recalculateBoundingBox();
    }
    
    @Override
    protected void recalculateBoundingBox() {
        if (this.getDirection() != null) {
            final AABB aabb = this.calculateBoundingBox(super.pos, this.getDirection());
            final Vec3 center = aabb.getCenter();
            this.setPosRaw(center.x, center.y, center.z);
            this.setBoundingBox(aabb);
        }
    }
    
    protected abstract AABB calculateBoundingBox(final BlockPos p0, final Direction p1);
    
    @Override
    public boolean survives() {
        if (this.hasLevelCollision(this.getPopBox())) {
            return false;
        }
        final boolean flag = BlockPos.betweenClosedStream(this.calculateSupportBox()).allMatch(blockPos -> {
            final BlockState blockState = this.level().getBlockState(blockPos);
            return blockState.isSolid() || DiodeBlock.isDiode(blockState);
        });
        return flag && this.canCoexist(false);
    }
    
    protected AABB calculateSupportBox() {
        return this.getBoundingBox().move(this.getDirection().step().mul(-0.5f)).deflate(1.0E-7);
    }
    
    protected boolean canCoexist(final boolean ignoreType) {
        final Predicate<HangingEntity> predicate = hangingEntity -> {
            final boolean flag = !ignoreType && hangingEntity.getType() == this.getType();
            final boolean flag2 = hangingEntity.getDirection() == this.getDirection();
            return hangingEntity != this && (flag || flag2);
        };
        return !this.level().hasEntities((EntityTypeTest<Entity, Entity>)EntityTypeTest.forClass((Class<T>)HangingEntity.class), this.getPopBox(), (Predicate<? super Entity>)predicate);
    }
    
    protected boolean hasLevelCollision(final AABB aabb) {
        final Level level = this.level();
        return !level.noBlockCollision(this, aabb) || !level.noBorderCollision(this, aabb);
    }
    
    protected AABB getPopBox() {
        return this.getBoundingBox();
    }
    
    public abstract void playPlacementSound();
    
    @Override
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack stack, final float yOffset) {
        final ItemEntity itemEntity = new ItemEntity(this.level(), this.getX() + this.getDirection().getStepX() * 0.15f, this.getY() + yOffset, this.getZ() + this.getDirection().getStepZ() * 0.15f, stack);
        itemEntity.setDefaultPickUpDelay();
        this.level().addFreshEntity(itemEntity);
        return itemEntity;
    }
    
    @Override
    public float rotate(final Rotation transformRotation) {
        Direction direction = this.getDirection();
        if (direction.getAxis() != Direction.Axis.Y) {
            switch (transformRotation) {
                case CLOCKWISE_180: {
                    direction = direction.getOpposite();
                    break;
                }
                case COUNTERCLOCKWISE_90: {
                    direction = direction.getCounterClockWise();
                    break;
                }
                case CLOCKWISE_90: {
                    direction = direction.getClockWise();
                    break;
                }
            }
            this.setDirection(direction);
        }
        final float f = Mth.wrapDegrees(this.getYRot());
        return switch (transformRotation) {
            case CLOCKWISE_180 -> f + 180.0f;
            case COUNTERCLOCKWISE_90 -> f + 90.0f;
            case CLOCKWISE_90 -> f + 270.0f;
            default -> f;
        };
    }
    
    @Override
    public float mirror(final Mirror transformMirror) {
        return this.rotate(transformMirror.getRotation(this.getDirection()));
    }
    
    static {
        DATA_DIRECTION = SynchedEntityData.defineId(HangingEntity.class, EntityDataSerializers.DIRECTION);
        DEFAULT_DIRECTION = Direction.SOUTH;
    }
}
