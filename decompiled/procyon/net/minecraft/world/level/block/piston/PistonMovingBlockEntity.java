// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.piston;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PistonMovingBlockEntity extends BlockEntity
{
    private static final int TICKS_TO_EXTEND = 2;
    private static final double PUSH_OFFSET = 0.01;
    public static final double TICK_MOVEMENT = 0.51;
    private static final BlockState DEFAULT_BLOCK_STATE;
    private static final float DEFAULT_PROGRESS = 0.0f;
    private static final boolean DEFAULT_EXTENDING = false;
    private static final boolean DEFAULT_SOURCE = false;
    private BlockState movedState;
    private Direction direction;
    private boolean extending;
    private boolean isSourcePiston;
    private static final ThreadLocal<Direction> NOCLIP;
    private float progress;
    private float progressO;
    private long lastTicked;
    private int deathTicks;
    private VoxelShape collisionShape;
    private Direction shapeDirection;
    private float shapeProgress;
    private static final VoxelShape[] PISTON_BASE_WITH_MOVING_HEAD_SHAPES;
    
    public PistonMovingBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.PISTON, pos, blockState);
        this.movedState = PistonMovingBlockEntity.DEFAULT_BLOCK_STATE;
        this.direction = Direction.DOWN;
        this.extending = false;
        this.isSourcePiston = false;
        this.progress = 0.0f;
        this.progressO = 0.0f;
        this.collisionShape = Shapes.empty();
        this.shapeDirection = null;
        this.shapeProgress = Float.MIN_VALUE;
    }
    
    public PistonMovingBlockEntity(final BlockPos pos, final BlockState blockState, final BlockState movedState, final Direction direction, final boolean extending, final boolean isSourcePiston) {
        this(pos, blockState);
        this.movedState = movedState;
        this.direction = direction;
        this.extending = extending;
        this.isSourcePiston = isSourcePiston;
    }
    
    private static VoxelShape getOffsetAndSimplified(final VoxelShape blockShape, final float offset, final Direction direction) {
        VoxelShape offsetSimplifiedShape = blockShape.getOffsetSimplifiedShape(offset, direction);
        if (offsetSimplifiedShape == null) {
            offsetSimplifiedShape = blockShape.move(direction.getStepX() * offset, direction.getStepY() * offset, direction.getStepZ() * offset).optimize();
            blockShape.setShape(offset, direction, offsetSimplifiedShape);
        }
        return offsetSimplifiedShape;
    }
    
    private static VoxelShape[] precomputePistonBaseWithMovingHeadShapes() {
        final float[] offsets = { 0.0f, 0.5f, 1.0f };
        final Direction[] directions = Direction.VALUES;
        final VoxelShape[] mergedShapes = new VoxelShape[offsets.length * directions.length];
        for (final Direction facing : directions) {
            final VoxelShape baseShape = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.PISTON.defaultBlockState()).setValue((Property<Comparable>)PistonBaseBlock.EXTENDED, true)).setValue(DirectionalBlock.FACING, facing).getCollisionShape(null, null);
            for (final float offset : offsets) {
                final boolean isShort = offset < 0.25f;
                final VoxelShape headShape = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.PISTON_HEAD.defaultBlockState()).setValue(DirectionalBlock.FACING, facing)).setValue((Property<Comparable>)PistonHeadBlock.SHORT, isShort).getCollisionShape(null, null);
                final VoxelShape offsetHead = headShape.move(facing.getStepX() * offset, facing.getStepY() * offset, facing.getStepZ() * offset);
                mergedShapes[getIndexForMergedShape(offset, facing)] = Shapes.or(baseShape, offsetHead);
            }
        }
        return mergedShapes;
    }
    
    private static int getIndexForMergedShape(final float offset, final Direction direction) {
        if (offset != 0.0f && offset != 0.5f && offset != 1.0f) {
            return -1;
        }
        return (int)(2.0f * offset) + 3 * direction.get3DDataValue();
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public boolean isExtending() {
        return this.extending;
    }
    
    public Direction getDirection() {
        return this.direction;
    }
    
    public boolean isSourcePiston() {
        return this.isSourcePiston;
    }
    
    public float getProgress(float partialTick) {
        if (partialTick > 1.0f) {
            partialTick = 1.0f;
        }
        return Mth.lerp(partialTick, this.progressO, this.progress);
    }
    
    public float getXOff(final float partialTick) {
        return this.direction.getStepX() * this.getExtendedProgress(this.getProgress(partialTick));
    }
    
    public float getYOff(final float partialTick) {
        return this.direction.getStepY() * this.getExtendedProgress(this.getProgress(partialTick));
    }
    
    public float getZOff(final float partialTick) {
        return this.direction.getStepZ() * this.getExtendedProgress(this.getProgress(partialTick));
    }
    
    private float getExtendedProgress(final float progress) {
        return this.extending ? (progress - 1.0f) : (1.0f - progress);
    }
    
    private BlockState getCollisionRelatedBlockState() {
        return (!this.isExtending() && this.isSourcePiston() && this.movedState.getBlock() instanceof PistonBaseBlock) ? ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.PISTON_HEAD.defaultBlockState()).setValue((Property<Comparable>)PistonHeadBlock.SHORT, this.progress > 0.25f)).setValue(PistonHeadBlock.TYPE, this.movedState.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT)).setValue(DirectionalBlock.FACING, (Direction)this.movedState.getValue((Property<V>)DirectionalBlock.FACING)) : this.movedState;
    }
    
    private static void moveCollidedEntities(final Level level, final BlockPos pos, final float partialTick, final PistonMovingBlockEntity piston) {
        final Direction movementDirection = piston.getMovementDirection();
        final double d = partialTick - piston.progress;
        final VoxelShape collisionShape = piston.getCollisionRelatedBlockState().getCollisionShape(level, pos);
        if (!collisionShape.isEmpty()) {
            final AABB aabb = moveByPositionAndProgress(pos, collisionShape.bounds(), piston);
            final List<Entity> entities = level.getEntities(null, PistonMath.getMovementArea(aabb, movementDirection, d).minmax(aabb));
            if (!entities.isEmpty()) {
                final List<AABB> list = collisionShape.toAabbs();
                final boolean isSlimeBlock = piston.movedState.is(Blocks.SLIME_BLOCK);
                for (final Entity entity : entities) {
                    if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                        if (isSlimeBlock) {
                            if (entity instanceof ServerPlayer) {
                                continue;
                            }
                            final Vec3 deltaMovement = entity.getDeltaMovement();
                            double d2 = deltaMovement.x;
                            double d3 = deltaMovement.y;
                            double d4 = deltaMovement.z;
                            switch (movementDirection.getAxis()) {
                                case X: {
                                    d2 = movementDirection.getStepX();
                                    break;
                                }
                                case Y: {
                                    d3 = movementDirection.getStepY();
                                    break;
                                }
                                case Z: {
                                    d4 = movementDirection.getStepZ();
                                    break;
                                }
                            }
                            entity.setDeltaMovement(d2, d3, d4);
                            entity.activatedTick = Math.max(entity.activatedTick, MinecraftServer.currentTick + 10);
                            entity.activatedImmunityTick = Math.max(entity.activatedImmunityTick, MinecraftServer.currentTick + 10);
                        }
                        double d5 = 0.0;
                        for (final AABB aabb2 : list) {
                            final AABB movementArea = PistonMath.getMovementArea(moveByPositionAndProgress(pos, aabb2, piston), movementDirection, d);
                            final AABB boundingBox = entity.getBoundingBox();
                            if (movementArea.intersects(boundingBox)) {
                                d5 = Math.max(d5, getMovement(movementArea, movementDirection, boundingBox));
                                if (d5 >= d) {
                                    break;
                                }
                                continue;
                            }
                        }
                        if (d5 <= 0.0) {
                            continue;
                        }
                        d5 = Math.min(d5, d) + 0.01;
                        moveEntityByPiston(movementDirection, entity, d5, movementDirection);
                        if (piston.extending || !piston.isSourcePiston) {
                            continue;
                        }
                        fixEntityWithinPistonBase(pos, entity, movementDirection, d);
                    }
                }
            }
        }
    }
    
    private static void moveEntityByPiston(final Direction noClipDirection, final Entity entity, final double progress, final Direction direction) {
        PistonMovingBlockEntity.NOCLIP.set(noClipDirection);
        final Vec3 vec3 = entity.position();
        entity.move(MoverType.PISTON, new Vec3(progress * direction.getStepX(), progress * direction.getStepY(), progress * direction.getStepZ()));
        entity.applyEffectsFromBlocks(vec3, entity.position());
        entity.removeLatestMovementRecording();
        PistonMovingBlockEntity.NOCLIP.set(null);
    }
    
    private static void moveStuckEntities(final Level level, final BlockPos pos, final float partialTick, final PistonMovingBlockEntity piston) {
        if (piston.isStickyForEntities()) {
            final Direction movementDirection = piston.getMovementDirection();
            if (movementDirection.getAxis().isHorizontal()) {
                final double d = piston.movedState.getCollisionShape(level, pos).max(Direction.Axis.Y);
                final AABB aabb = moveByPositionAndProgress(pos, new AABB(0.0, d, 0.0, 1.0, 1.5000010000000001, 1.0), piston);
                final double d2 = partialTick - piston.progress;
                for (final Entity entity : level.getEntities(null, aabb, collidedEntity -> matchesStickyCritera(aabb, collidedEntity, pos))) {
                    moveEntityByPiston(movementDirection, entity, d2, movementDirection);
                }
            }
        }
    }
    
    private static boolean matchesStickyCritera(final AABB box, final Entity entity, final BlockPos pos) {
        return entity.getPistonPushReaction() == PushReaction.NORMAL && entity.onGround() && (entity.isSupportedBy(pos) || (entity.getX() >= box.minX && entity.getX() <= box.maxX && entity.getZ() >= box.minZ && entity.getZ() <= box.maxZ));
    }
    
    private boolean isStickyForEntities() {
        return this.movedState.is(Blocks.HONEY_BLOCK);
    }
    
    public Direction getMovementDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }
    
    private static double getMovement(final AABB headShape, final Direction direction, final AABB facing) {
        switch (direction) {
            case EAST: {
                return headShape.maxX - facing.minX;
            }
            case WEST: {
                return facing.maxX - headShape.minX;
            }
            default: {
                return headShape.maxY - facing.minY;
            }
            case DOWN: {
                return facing.maxY - headShape.minY;
            }
            case SOUTH: {
                return headShape.maxZ - facing.minZ;
            }
            case NORTH: {
                return facing.maxZ - headShape.minZ;
            }
        }
    }
    
    private static AABB moveByPositionAndProgress(final BlockPos pos, final AABB aabb, final PistonMovingBlockEntity pistonMovingBlockEntity) {
        final double d = pistonMovingBlockEntity.getExtendedProgress(pistonMovingBlockEntity.progress);
        return aabb.move(pos.getX() + d * pistonMovingBlockEntity.direction.getStepX(), pos.getY() + d * pistonMovingBlockEntity.direction.getStepY(), pos.getZ() + d * pistonMovingBlockEntity.direction.getStepZ());
    }
    
    private static void fixEntityWithinPistonBase(final BlockPos pos, final Entity entity, final Direction dir, final double progress) {
        final AABB boundingBox = entity.getBoundingBox();
        final AABB aabb = Shapes.block().bounds().move(pos);
        if (boundingBox.intersects(aabb)) {
            final Direction opposite = dir.getOpposite();
            double d = getMovement(aabb, opposite, boundingBox) + 0.01;
            final double d2 = getMovement(aabb, opposite, boundingBox.intersect(aabb)) + 0.01;
            if (Math.abs(d - d2) < 0.01) {
                d = Math.min(d, progress) + 0.01;
                moveEntityByPiston(dir, entity, d, opposite);
            }
        }
    }
    
    public BlockState getMovedState() {
        return this.movedState;
    }
    
    public void finalTick() {
        if (super.level != null && (this.progressO < 1.0f || super.level.isClientSide())) {
            this.progress = 1.0f;
            this.progressO = this.progress;
            super.level.removeBlockEntity(super.worldPosition);
            this.setRemoved();
            if (super.level.getBlockState(super.worldPosition).is(Blocks.MOVING_PISTON)) {
                BlockState blockState;
                if (this.isSourcePiston) {
                    blockState = Blocks.AIR.defaultBlockState();
                }
                else {
                    blockState = Block.updateFromNeighbourShapes(this.movedState, super.level, super.worldPosition);
                }
                super.level.setBlock(super.worldPosition, blockState, 3);
                super.level.neighborChanged(super.worldPosition, blockState.getBlock(), ExperimentalRedstoneUtils.initialOrientation(super.level, this.getPushDirection(), null));
            }
        }
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        this.finalTick();
    }
    
    public Direction getPushDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }
    
    public static void tick(final Level level, final BlockPos pos, final BlockState state, final PistonMovingBlockEntity blockEntity) {
        blockEntity.lastTicked = level.getGameTime();
        blockEntity.progressO = blockEntity.progress;
        if (blockEntity.progressO >= 1.0f) {
            if (level.isClientSide() && blockEntity.deathTicks < 5) {
                ++blockEntity.deathTicks;
            }
            else {
                level.removeBlockEntity(pos);
                blockEntity.setRemoved();
                if (level.getBlockState(pos).is(Blocks.MOVING_PISTON)) {
                    BlockState blockState = Block.updateFromNeighbourShapes(blockEntity.movedState, level, pos);
                    if (blockState.isAir()) {
                        level.setBlock(pos, blockEntity.movedState, 0x154 | (GlobalConfiguration.get().unsupportedSettings.allowPistonDuplication ? 0 : 2));
                        Block.updateOrDestroy(blockEntity.movedState, blockState, level, pos, 3);
                    }
                    else {
                        if (blockState.hasProperty(BlockStateProperties.WATERLOGGED) && blockState.getValue((Property<Boolean>)BlockStateProperties.WATERLOGGED)) {
                            blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, false);
                        }
                        level.setBlock(pos, blockState, 67);
                        level.neighborChanged(pos, blockState.getBlock(), ExperimentalRedstoneUtils.initialOrientation(level, blockEntity.getPushDirection(), null));
                    }
                }
            }
        }
        else {
            final float f = blockEntity.progress + 0.5f;
            moveCollidedEntities(level, pos, f, blockEntity);
            moveStuckEntities(level, pos, f, blockEntity);
            blockEntity.progress = f;
            if (blockEntity.progress >= 1.0f) {
                blockEntity.progress = 1.0f;
            }
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.movedState = input.read("blockState", BlockState.CODEC).orElse(PistonMovingBlockEntity.DEFAULT_BLOCK_STATE);
        this.direction = input.read("facing", Direction.LEGACY_ID_CODEC).orElse(Direction.DOWN);
        this.progress = input.getFloatOr("progress", 0.0f);
        this.progressO = this.progress;
        this.extending = input.getBooleanOr("extending", false);
        this.isSourcePiston = input.getBooleanOr("source", false);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("blockState", BlockState.CODEC, this.movedState);
        output.store("facing", Direction.LEGACY_ID_CODEC, this.direction);
        output.putFloat("progress", this.progressO);
        output.putBoolean("extending", this.extending);
        output.putBoolean("source", this.isSourcePiston);
    }
    
    public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos) {
        final Direction direction = PistonMovingBlockEntity.NOCLIP.get();
        if (this.progress == this.shapeProgress && direction == this.shapeDirection) {
            return this.collisionShape;
        }
        this.shapeProgress = this.progress;
        this.shapeDirection = direction;
        return this.collisionShape = this.createCollisionShape(level, pos, direction);
    }
    
    private VoxelShape createCollisionShape(final BlockGetter world, final BlockPos pos, final Direction direction) {
        VoxelShape collisionShape;
        if (!this.extending && this.isSourcePiston && this.movedState.getBlock() instanceof PistonBaseBlock) {
            collisionShape = ((StateHolder<O, BlockState>)this.movedState).setValue((Property<Comparable>)PistonBaseBlock.EXTENDED, true).getCollisionShape(super.level, pos);
        }
        else {
            collisionShape = Shapes.empty();
        }
        if (this.progress < 1.0 && direction == this.getMovementDirection()) {
            return collisionShape;
        }
        BlockState blockState;
        if (this.isSourcePiston()) {
            blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.PISTON_HEAD.defaultBlockState()).setValue(DirectionalBlock.FACING, this.direction)).setValue((Property<Comparable>)PistonHeadBlock.SHORT, this.extending != 1.0f - this.progress < 0.25f);
        }
        else {
            blockState = this.movedState;
        }
        final float extendedProgress = this.getExtendedProgress(this.progress);
        if (this.extending || !this.isSourcePiston || !(this.movedState.getBlock() instanceof PistonBaseBlock)) {
            final VoxelShape blockShape = blockState.getCollisionShape(super.level, pos);
            return getOffsetAndSimplified(blockShape, Math.abs(extendedProgress), (extendedProgress < 0.0f) ? this.direction.getOpposite() : this.direction);
        }
        return PistonMovingBlockEntity.PISTON_BASE_WITH_MOVING_HEAD_SHAPES[getIndexForMergedShape(extendedProgress, this.direction)];
    }
    
    public long getLastTicked() {
        return this.lastTicked;
    }
    
    @Override
    public void setLevel(final Level level) {
        super.setLevel(level);
        if (level.holderLookup((ResourceKey<? extends Registry<?>>)Registries.BLOCK).get(this.movedState.getBlock().builtInRegistryHolder().key()).isEmpty()) {
            this.movedState = Blocks.AIR.defaultBlockState();
        }
    }
    
    static {
        DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        NOCLIP = ThreadLocal.withInitial(() -> null);
        PISTON_BASE_WITH_MOVING_HEAD_SHAPES = precomputePistonBaseWithMovingHeadShapes();
    }
}
