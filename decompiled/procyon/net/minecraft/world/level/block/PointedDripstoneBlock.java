// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import java.util.function.Predicate;
import net.minecraft.world.level.pathfinder.PathComputationType;
import java.util.function.BiPredicate;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class PointedDripstoneBlock extends Block implements Fallable, SimpleWaterloggedBlock
{
    public static final MapCodec<PointedDripstoneBlock> CODEC;
    public static final EnumProperty<Direction> TIP_DIRECTION;
    public static final EnumProperty<DripstoneThickness> THICKNESS;
    public static final BooleanProperty WATERLOGGED;
    private static final int MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE = 11;
    private static final int DELAY_BEFORE_FALLING = 2;
    private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02f;
    private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK_IF_UNDER_LIQUID_SOURCE = 0.12f;
    private static final int MAX_SEARCH_LENGTH_BETWEEN_STALACTITE_TIP_AND_CAULDRON = 11;
    private static final float WATER_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.17578125f;
    private static final float LAVA_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.05859375f;
    private static final double MIN_TRIDENT_VELOCITY_TO_BREAK_DRIPSTONE = 0.6;
    private static final float STALACTITE_DAMAGE_PER_FALL_DISTANCE_AND_SIZE = 1.0f;
    private static final int STALACTITE_MAX_DAMAGE = 40;
    private static final int MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION = 6;
    private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5f;
    private static final int STALAGMITE_FALL_DAMAGE_MODIFIER = 2;
    private static final float AVERAGE_DAYS_PER_GROWTH = 5.0f;
    private static final float GROWTH_PROBABILITY_PER_RANDOM_TICK = 0.011377778f;
    private static final int MAX_GROWTH_LENGTH = 7;
    private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
    private static final VoxelShape SHAPE_TIP_MERGE;
    private static final VoxelShape SHAPE_TIP_UP;
    private static final VoxelShape SHAPE_TIP_DOWN;
    private static final VoxelShape SHAPE_FRUSTUM;
    private static final VoxelShape SHAPE_MIDDLE;
    private static final VoxelShape SHAPE_BASE;
    private static final double STALACTITE_DRIP_START_PIXEL;
    private static final float MAX_HORIZONTAL_OFFSET;
    private static final VoxelShape REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK;
    
    public MapCodec<PointedDripstoneBlock> codec() {
        return PointedDripstoneBlock.CODEC;
    }
    
    public PointedDripstoneBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.UP)).setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP)).setValue((Property<Comparable>)PointedDripstoneBlock.WATERLOGGED, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PointedDripstoneBlock.TIP_DIRECTION, PointedDripstoneBlock.THICKNESS, PointedDripstoneBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isValidPointedDripstonePlacement(level, pos, state.getValue(PointedDripstoneBlock.TIP_DIRECTION));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)PointedDripstoneBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction != Direction.UP && direction != Direction.DOWN) {
            return state;
        }
        final Direction direction2 = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
        if (direction2 == Direction.DOWN && scheduledTickAccess.getBlockTicks().hasScheduledTick(pos, this)) {
            return state;
        }
        if (direction == direction2.getOpposite() && !this.canSurvive(state, level, pos)) {
            if (direction2 == Direction.DOWN) {
                scheduledTickAccess.scheduleTick(pos, this, 2);
            }
            else {
                scheduledTickAccess.scheduleTick(pos, this, 1);
            }
            return state;
        }
        final boolean flag = state.getValue(PointedDripstoneBlock.THICKNESS) == DripstoneThickness.TIP_MERGE;
        final DripstoneThickness dripstoneThickness = calculateDripstoneThickness(level, pos, direction2, flag);
        return ((StateHolder<O, BlockState>)state).setValue(PointedDripstoneBlock.THICKNESS, dripstoneThickness);
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        if (!level.isClientSide()) {
            final BlockPos blockPos = hit.getBlockPos();
            if (level instanceof final ServerLevel serverLevel) {
                if (projectile.mayInteract(serverLevel, blockPos) && projectile.mayBreak(serverLevel) && projectile instanceof ThrownTrident && projectile.getDeltaMovement().length() > 0.6) {
                    if (!CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock())) {
                        return;
                    }
                    level.destroyBlock(blockPos, true);
                }
            }
        }
    }
    
    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.UP && state.getValue(PointedDripstoneBlock.THICKNESS) == DripstoneThickness.TIP) {
            entity.causeFallDamage(fallDistance + 2.5, 2.0f, level.damageSources().stalagmite().eventBlockDamager(level, pos));
        }
        else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (canDrip(state)) {
            final float randomFloat = random.nextFloat();
            if (randomFloat <= 0.12f) {
                getFluidAboveStalactite(level, pos, state).filter(fluidInfo -> randomFloat < 0.02f || canFillCauldron(fluidInfo.fluid)).ifPresent(fluidInfo -> spawnDripParticle(level, pos, state, fluidInfo.fluid, fluidInfo.pos));
            }
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (isStalagmite(state) && !this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
        else {
            spawnFallingStalactite(state, level, pos);
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        maybeTransferFluid(state, level, pos, random.nextFloat());
        if (random.nextFloat() < 0.011377778f && isStalactiteStartPos(state, level, pos)) {
            growStalactiteOrStalagmiteIfPossible(state, level, pos, random);
        }
    }
    
    @VisibleForTesting
    public static void maybeTransferFluid(final BlockState state, final ServerLevel level, final BlockPos pos, final float randChance) {
        if ((randChance <= 0.17578125f || randChance <= 0.05859375f) && isStalactiteStartPos(state, level, pos)) {
            final Optional<FluidInfo> fluidAboveStalactite = getFluidAboveStalactite(level, pos, state);
            if (!fluidAboveStalactite.isEmpty()) {
                final Fluid fluid = fluidAboveStalactite.get().fluid;
                float f;
                if (fluid == Fluids.WATER) {
                    f = 0.17578125f;
                }
                else {
                    if (fluid != Fluids.LAVA) {
                        return;
                    }
                    f = 0.05859375f;
                }
                if (randChance < f) {
                    final BlockPos blockPos = findTip(state, level, pos, 11, false);
                    if (blockPos != null) {
                        if (fluidAboveStalactite.get().sourceState.is(Blocks.MUD) && fluid == Fluids.WATER) {
                            final BlockState blockState = Blocks.CLAY.defaultBlockState();
                            if (CraftEventFactory.handleBlockFormEvent(level, fluidAboveStalactite.get().pos, blockState, 3)) {
                                Block.pushEntitiesUp(fluidAboveStalactite.get().sourceState, blockState, level, fluidAboveStalactite.get().pos);
                                level.gameEvent(GameEvent.BLOCK_CHANGE, fluidAboveStalactite.get().pos, GameEvent.Context.of(blockState));
                                level.levelEvent(1504, blockPos, 0);
                            }
                        }
                        else {
                            final BlockPos blockPos2 = findFillableCauldronBelowStalactiteTip(level, blockPos, fluid);
                            if (blockPos2 != null) {
                                level.levelEvent(1504, blockPos, 0);
                                final int i = blockPos.getY() - blockPos2.getY();
                                final int i2 = 50 + i;
                                final BlockState blockState2 = level.getBlockState(blockPos2);
                                level.scheduleTick(blockPos2, blockState2.getBlock(), i2);
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final LevelAccessor level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction opposite = context.getNearestLookingVerticalDirection().getOpposite();
        final Direction direction = calculateTipDirection(level, clickedPos, opposite);
        if (direction == null) {
            return null;
        }
        final boolean flag = !context.isSecondaryUseActive();
        final DripstoneThickness dripstoneThickness = calculateDripstoneThickness(level, clickedPos, direction, flag);
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(PointedDripstoneBlock.TIP_DIRECTION, direction)).setValue(PointedDripstoneBlock.THICKNESS, dripstoneThickness)).setValue((Property<Comparable>)PointedDripstoneBlock.WATERLOGGED, level.getFluidState(clickedPos).getType() == Fluids.WATER);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)PointedDripstoneBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final VoxelShape voxelShape = switch (state.getValue(PointedDripstoneBlock.THICKNESS)) {
            default -> throw new MatchException(null, null);
            case TIP_MERGE -> PointedDripstoneBlock.SHAPE_TIP_MERGE;
            case TIP -> (state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN) ? PointedDripstoneBlock.SHAPE_TIP_DOWN : PointedDripstoneBlock.SHAPE_TIP_UP;
            case FRUSTUM -> PointedDripstoneBlock.SHAPE_FRUSTUM;
            case MIDDLE -> PointedDripstoneBlock.SHAPE_MIDDLE;
            case BASE -> PointedDripstoneBlock.SHAPE_BASE;
        };
        return voxelShape.move(state.getOffset(pos));
    }
    
    @Override
    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return false;
    }
    
    @Override
    protected float getMaxHorizontalOffset() {
        return PointedDripstoneBlock.MAX_HORIZONTAL_OFFSET;
    }
    
    @Override
    public void onBrokenAfterFall(final Level level, final BlockPos pos, final FallingBlockEntity fallingBlock) {
        if (!fallingBlock.isSilent()) {
            level.levelEvent(1045, pos, 0);
        }
    }
    
    @Override
    public DamageSource getFallDamageSource(final Entity entity) {
        return entity.damageSources().fallingStalactite(entity);
    }
    
    private static void spawnFallingStalactite(final BlockState state, final ServerLevel level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (BlockState blockState = state; isStalactite(blockState); blockState = level.getBlockState(mutableBlockPos)) {
            final FallingBlockEntity fallingBlockEntity = FallingBlockEntity.fall(level, mutableBlockPos, blockState);
            if (isTip(blockState, true)) {
                final int max = Math.max(1 + pos.getY() - mutableBlockPos.getY(), 6);
                final float f = 1.0f * max;
                fallingBlockEntity.setHurtsEntities(f, 40);
                break;
            }
            mutableBlockPos.move(Direction.DOWN);
        }
    }
    
    @VisibleForTesting
    public static void growStalactiteOrStalagmiteIfPossible(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockState blockState = level.getBlockState(pos.above(1));
        final BlockState blockState2 = level.getBlockState(pos.above(2));
        if (canGrow(blockState, blockState2)) {
            final BlockPos blockPos = findTip(state, level, pos, 7, false);
            if (blockPos != null) {
                final BlockState blockState3 = level.getBlockState(blockPos);
                if (canDrip(blockState3) && canTipGrow(blockState3, level, blockPos)) {
                    if (random.nextBoolean()) {
                        grow(level, blockPos, Direction.DOWN);
                    }
                    else {
                        growStalagmiteBelow(level, blockPos);
                    }
                }
            }
        }
    }
    
    private static void growStalagmiteBelow(final ServerLevel level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = 0; i < 10; ++i) {
            mutableBlockPos.move(Direction.DOWN);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!blockState.getFluidState().isEmpty()) {
                return;
            }
            if (isUnmergedTipWithDirection(blockState, Direction.UP) && canTipGrow(blockState, level, mutableBlockPos)) {
                grow(level, mutableBlockPos, Direction.UP);
                return;
            }
            if (isValidPointedDripstonePlacement(level, mutableBlockPos, Direction.UP) && !level.isWaterAt(mutableBlockPos.below())) {
                grow(level, mutableBlockPos.below(), Direction.UP);
                return;
            }
            if (!canDripThrough(level, mutableBlockPos, blockState)) {
                return;
            }
        }
    }
    
    private static void grow(final ServerLevel server, final BlockPos pos, final Direction direction) {
        final BlockPos blockPos = pos.relative(direction);
        final BlockState blockState = server.getBlockState(blockPos);
        if (isUnmergedTipWithDirection(blockState, direction.getOpposite())) {
            createMergedTips(blockState, server, blockPos);
        }
        else if (blockState.isAir() || blockState.is(Blocks.WATER)) {
            createDripstone(server, blockPos, direction, DripstoneThickness.TIP, pos);
        }
    }
    
    private static void createDripstone(final LevelAccessor level, final BlockPos pos, final Direction direction, final DripstoneThickness thickness, final BlockPos source) {
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.POINTED_DRIPSTONE.defaultBlockState()).setValue(PointedDripstoneBlock.TIP_DIRECTION, direction)).setValue(PointedDripstoneBlock.THICKNESS, thickness)).setValue((Property<Comparable>)PointedDripstoneBlock.WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        CraftEventFactory.handleBlockSpreadEvent(level, source, pos, blockState, 3);
    }
    
    private static void createMergedTips(final BlockState state, final LevelAccessor level, final BlockPos pos) {
        BlockPos blockPos;
        BlockPos blockPos2;
        if (state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.UP) {
            blockPos = pos;
            blockPos2 = pos.above();
        }
        else {
            blockPos2 = pos;
            blockPos = pos.below();
        }
        createDripstone(level, blockPos2, Direction.DOWN, DripstoneThickness.TIP_MERGE, pos);
        createDripstone(level, blockPos, Direction.UP, DripstoneThickness.TIP_MERGE, pos);
    }
    
    public static void spawnDripParticle(final Level level, final BlockPos pos, final BlockState state) {
        getFluidAboveStalactite(level, pos, state).ifPresent(fluidInfo -> spawnDripParticle(level, pos, state, fluidInfo.fluid, fluidInfo.pos));
    }
    
    private static void spawnDripParticle(final Level level, final BlockPos pos, final BlockState state, final Fluid fluid, final BlockPos fluidPos) {
        final Vec3 offset = state.getOffset(pos);
        final double d = 0.0625;
        final double d2 = pos.getX() + 0.5 + offset.x;
        final double d3 = pos.getY() + PointedDripstoneBlock.STALACTITE_DRIP_START_PIXEL - 0.0625;
        final double d4 = pos.getZ() + 0.5 + offset.z;
        final ParticleOptions dripParticle = getDripParticle(level, fluid, fluidPos);
        level.addParticle(dripParticle, d2, d3, d4, 0.0, 0.0, 0.0);
    }
    
    private static BlockPos findTip(final BlockState state, final LevelAccessor level, final BlockPos pos, final int maxIterations, final boolean isTipMerge) {
        if (isTip(state, isTipMerge)) {
            return pos;
        }
        final Direction direction = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
        final BiPredicate<BlockPos, BlockState> biPredicate = (predPos, predState) -> predState.is(Blocks.POINTED_DRIPSTONE) && predState.getValue(PointedDripstoneBlock.TIP_DIRECTION) == direction;
        return findBlockVertical(level, pos, direction.getAxisDirection(), biPredicate, predState -> isTip(predState, isTipMerge), maxIterations).orElse(null);
    }
    
    private static Direction calculateTipDirection(final LevelReader level, final BlockPos pos, final Direction dir) {
        Direction direction;
        if (isValidPointedDripstonePlacement(level, pos, dir)) {
            direction = dir;
        }
        else {
            if (!isValidPointedDripstonePlacement(level, pos, dir.getOpposite())) {
                return null;
            }
            direction = dir.getOpposite();
        }
        return direction;
    }
    
    private static DripstoneThickness calculateDripstoneThickness(final LevelReader level, final BlockPos pos, final Direction dir, final boolean isTipMerge) {
        final Direction opposite = dir.getOpposite();
        final BlockState blockState = level.getBlockState(pos.relative(dir));
        if (isPointedDripstoneWithDirection(blockState, opposite)) {
            return (!isTipMerge && blockState.getValue(PointedDripstoneBlock.THICKNESS) != DripstoneThickness.TIP_MERGE) ? DripstoneThickness.TIP : DripstoneThickness.TIP_MERGE;
        }
        if (!isPointedDripstoneWithDirection(blockState, dir)) {
            return DripstoneThickness.TIP;
        }
        final DripstoneThickness dripstoneThickness = blockState.getValue(PointedDripstoneBlock.THICKNESS);
        if (dripstoneThickness != DripstoneThickness.TIP && dripstoneThickness != DripstoneThickness.TIP_MERGE) {
            final BlockState blockState2 = level.getBlockState(pos.relative(opposite));
            return isPointedDripstoneWithDirection(blockState2, dir) ? DripstoneThickness.MIDDLE : DripstoneThickness.BASE;
        }
        return DripstoneThickness.FRUSTUM;
    }
    
    public static boolean canDrip(final BlockState state) {
        return isStalactite(state) && state.getValue(PointedDripstoneBlock.THICKNESS) == DripstoneThickness.TIP && !state.getValue((Property<Boolean>)PointedDripstoneBlock.WATERLOGGED);
    }
    
    private static boolean canTipGrow(final BlockState state, final ServerLevel level, final BlockPos pos) {
        final Direction direction = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
        final BlockPos blockPos = pos.relative(direction);
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.getFluidState().isEmpty() && (blockState.isAir() || isUnmergedTipWithDirection(blockState, direction.getOpposite()));
    }
    
    private static Optional<BlockPos> findRootBlock(final Level level, final BlockPos pos, final BlockState state, final int maxIterations) {
        final Direction direction = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
        final BiPredicate<BlockPos, BlockState> biPredicate = (predPos, predState) -> predState.is(Blocks.POINTED_DRIPSTONE) && predState.getValue(PointedDripstoneBlock.TIP_DIRECTION) == direction;
        return findBlockVertical(level, pos, direction.getOpposite().getAxisDirection(), biPredicate, predState -> !predState.is(Blocks.POINTED_DRIPSTONE), maxIterations);
    }
    
    private static boolean isValidPointedDripstonePlacement(final LevelReader level, final BlockPos pos, final Direction dir) {
        final BlockPos blockPos = pos.relative(dir.getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.isFaceSturdy(level, blockPos, dir) || isPointedDripstoneWithDirection(blockState, dir);
    }
    
    private static boolean isTip(final BlockState state, final boolean isTipMerge) {
        if (!state.is(Blocks.POINTED_DRIPSTONE)) {
            return false;
        }
        final DripstoneThickness dripstoneThickness = state.getValue(PointedDripstoneBlock.THICKNESS);
        return dripstoneThickness == DripstoneThickness.TIP || (isTipMerge && dripstoneThickness == DripstoneThickness.TIP_MERGE);
    }
    
    private static boolean isUnmergedTipWithDirection(final BlockState state, final Direction dir) {
        return isTip(state, false) && state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == dir;
    }
    
    private static boolean isStalactite(final BlockState state) {
        return isPointedDripstoneWithDirection(state, Direction.DOWN);
    }
    
    private static boolean isStalagmite(final BlockState state) {
        return isPointedDripstoneWithDirection(state, Direction.UP);
    }
    
    private static boolean isStalactiteStartPos(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isStalactite(state) && !level.getBlockState(pos.above()).is(Blocks.POINTED_DRIPSTONE);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    private static boolean isPointedDripstoneWithDirection(final BlockState state, final Direction dir) {
        return state.is(Blocks.POINTED_DRIPSTONE) && state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == dir;
    }
    
    private static BlockPos findFillableCauldronBelowStalactiteTip(final Level level, final BlockPos pos, final Fluid fluid) {
        final Predicate<BlockState> predicate = state -> state.getBlock() instanceof AbstractCauldronBlock && ((AbstractCauldronBlock)state.getBlock()).canReceiveStalactiteDrip(fluid);
        final BiPredicate<BlockPos, BlockState> biPredicate = (predPos, predState) -> canDripThrough(level, predPos, predState);
        return findBlockVertical(level, pos, Direction.DOWN.getAxisDirection(), biPredicate, predicate, 11).orElse(null);
    }
    
    public static BlockPos findStalactiteTipAboveCauldron(final Level level, final BlockPos pos) {
        final BiPredicate<BlockPos, BlockState> biPredicate = (predPos, predState) -> canDripThrough(level, predPos, predState);
        return findBlockVertical(level, pos, Direction.UP.getAxisDirection(), biPredicate, PointedDripstoneBlock::canDrip, 11).orElse(null);
    }
    
    public static Fluid getCauldronFillFluidType(final ServerLevel level, final BlockPos pos) {
        return getFluidAboveStalactite(level, pos, level.getBlockState(pos)).map(fluidInfo -> fluidInfo.fluid).filter(PointedDripstoneBlock::canFillCauldron).orElse(Fluids.EMPTY);
    }
    
    private static Optional<FluidInfo> getFluidAboveStalactite(final Level level, final BlockPos pos, final BlockState state) {
        return isStalactite(state) ? findRootBlock(level, pos, state, 11).map(rootBlockPos -> {
            final BlockPos blockPos = rootBlockPos.above();
            final BlockState blockState = level.getBlockState(blockPos);
            Fluid fluid;
            if (blockState.is(Blocks.MUD) && !level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, blockPos)) {
                fluid = Fluids.WATER;
            }
            else {
                fluid = blockState.getFluidState().getType();
            }
            return new FluidInfo(blockPos, fluid, blockState);
        }) : Optional.empty();
    }
    
    private static boolean canFillCauldron(final Fluid fluid) {
        return fluid == Fluids.LAVA || fluid == Fluids.WATER;
    }
    
    private static boolean canGrow(final BlockState dripstoneState, final BlockState state) {
        return dripstoneState.is(Blocks.DRIPSTONE_BLOCK) && state.is(Blocks.WATER) && state.getFluidState().isSource();
    }
    
    private static ParticleOptions getDripParticle(final Level level, final Fluid fluid, final BlockPos pos) {
        if (fluid.isSame(Fluids.EMPTY)) {
            return level.environmentAttributes().getValue(EnvironmentAttributes.DEFAULT_DRIPSTONE_PARTICLE, pos);
        }
        return fluid.is(FluidTags.LAVA) ? ParticleTypes.DRIPPING_DRIPSTONE_LAVA : ParticleTypes.DRIPPING_DRIPSTONE_WATER;
    }
    
    private static Optional<BlockPos> findBlockVertical(final LevelAccessor level, final BlockPos pos, final Direction.AxisDirection axis, final BiPredicate<BlockPos, BlockState> positionalStatePredicate, final Predicate<BlockState> statePredicate, final int maxIterations) {
        final Direction direction = Direction.get(axis, Direction.Axis.Y);
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = 1; i < maxIterations; ++i) {
            mutableBlockPos.move(direction);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            if (statePredicate.test(blockState)) {
                return Optional.of(mutableBlockPos.immutable());
            }
            if (level.isOutsideBuildHeight(mutableBlockPos.getY()) || !positionalStatePredicate.test(mutableBlockPos, blockState)) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
    
    private static boolean canDripThrough(final BlockGetter level, final BlockPos pos, final BlockState state) {
        if (state.isAir()) {
            return true;
        }
        if (state.isSolidRender()) {
            return false;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        final VoxelShape collisionShape = state.getCollisionShape(level, pos);
        return !Shapes.joinIsNotEmpty(PointedDripstoneBlock.REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK, collisionShape, BooleanOp.AND);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PointedDripstoneBlock::new);
        TIP_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;
        THICKNESS = BlockStateProperties.DRIPSTONE_THICKNESS;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_TIP_MERGE = Block.column(6.0, 0.0, 16.0);
        SHAPE_TIP_UP = Block.column(6.0, 0.0, 11.0);
        SHAPE_TIP_DOWN = Block.column(6.0, 5.0, 16.0);
        SHAPE_FRUSTUM = Block.column(8.0, 0.0, 16.0);
        SHAPE_MIDDLE = Block.column(10.0, 0.0, 16.0);
        SHAPE_BASE = Block.column(12.0, 0.0, 16.0);
        STALACTITE_DRIP_START_PIXEL = PointedDripstoneBlock.SHAPE_TIP_DOWN.min(Direction.Axis.Y);
        MAX_HORIZONTAL_OFFSET = (float)PointedDripstoneBlock.SHAPE_BASE.min(Direction.Axis.X);
        REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK = Block.column(4.0, 0.0, 16.0);
    }
    
    record FluidInfo(BlockPos pos, Fluid fluid, BlockState sourceState) {}
}
