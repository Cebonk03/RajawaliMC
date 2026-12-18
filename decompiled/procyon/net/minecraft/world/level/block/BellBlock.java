// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class BellBlock extends BaseEntityBlock
{
    public static final MapCodec<BellBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<BellAttachType> ATTACHMENT;
    public static final BooleanProperty POWERED;
    private static final VoxelShape BELL_SHAPE;
    private static final VoxelShape SHAPE_CEILING;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_FLOOR;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_DOUBLE_WALL;
    private static final Map<Direction, VoxelShape> SHAPE_SINGLE_WALL;
    public static final int EVENT_BELL_RING = 1;
    
    public MapCodec<BellBlock> codec() {
        return BellBlock.CODEC;
    }
    
    public BellBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(BellBlock.FACING, Direction.NORTH)).setValue(BellBlock.ATTACHMENT, BellAttachType.FLOOR)).setValue((Property<Comparable>)BellBlock.POWERED, false));
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
        if (hasNeighborSignal != state.getValue((Property<Boolean>)BellBlock.POWERED)) {
            if (hasNeighborSignal) {
                this.attemptToRing(level, pos, null);
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BellBlock.POWERED, hasNeighborSignal), 3);
        }
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        final Entity owner = projectile.getOwner();
        Player player3;
        if (owner instanceof final Player player4) {
            final Player player = player3 = player4;
        }
        else {
            player3 = null;
        }
        final Player player2 = player3;
        this.onHit(level, state, hit, player2, true);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return this.onHit(level, state, hitResult, player, true) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    
    public boolean onHit(final Level level, final BlockState state, final BlockHitResult result, final Player player, final boolean canRingBell) {
        final Direction direction = result.getDirection();
        final BlockPos blockPos = result.getBlockPos();
        final boolean flag = !canRingBell || this.isProperHit(state, direction, result.getLocation().y - blockPos.getY());
        if (flag) {
            final boolean flag2 = this.attemptToRing(player, level, blockPos, direction);
            if (flag2 && player != null) {
                player.awardStat(Stats.BELL_RING);
            }
            return true;
        }
        return false;
    }
    
    private boolean isProperHit(final BlockState state, final Direction direction, final double distanceY) {
        if (direction.getAxis() == Direction.Axis.Y || distanceY > 0.8123999834060669) {
            return false;
        }
        final Direction direction2 = state.getValue(BellBlock.FACING);
        final BellAttachType bellAttachType = state.getValue(BellBlock.ATTACHMENT);
        switch (bellAttachType) {
            case FLOOR: {
                return direction2.getAxis() == direction.getAxis();
            }
            case SINGLE_WALL:
            case DOUBLE_WALL: {
                return direction2.getAxis() != direction.getAxis();
            }
            case CEILING: {
                return true;
            }
            default: {
                return false;
            }
        }
    }
    
    public boolean attemptToRing(final Level level, final BlockPos pos, final Direction direction) {
        return this.attemptToRing(null, level, pos, direction);
    }
    
    public boolean attemptToRing(final Entity entity, final Level level, final BlockPos pos, Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (level.isClientSide() || !(blockEntity instanceof BellBlockEntity)) {
            return false;
        }
        if (direction == null) {
            direction = level.getBlockState(pos).getValue(BellBlock.FACING);
        }
        if (!CraftEventFactory.handleBellRingEvent(level, pos, direction, entity)) {
            return false;
        }
        ((BellBlockEntity)blockEntity).onHit(direction);
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0f, 1.0f);
        level.gameEvent(entity, GameEvent.BLOCK_CHANGE, pos);
        return true;
    }
    
    private VoxelShape getVoxelShape(final BlockState state) {
        final Direction direction = state.getValue(BellBlock.FACING);
        return switch (state.getValue(BellBlock.ATTACHMENT)) {
            default -> throw new MatchException(null, null);
            case FLOOR -> BellBlock.SHAPE_FLOOR.get(direction.getAxis());
            case SINGLE_WALL -> BellBlock.SHAPE_SINGLE_WALL.get(direction);
            case DOUBLE_WALL -> BellBlock.SHAPE_DOUBLE_WALL.get(direction.getAxis());
            case CEILING -> BellBlock.SHAPE_CEILING;
        };
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.getVoxelShape(state);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.getVoxelShape(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction clickedFace = context.getClickedFace();
        final BlockPos clickedPos = context.getClickedPos();
        final Level level = context.getLevel();
        final Direction.Axis axis = clickedFace.getAxis();
        if (axis == Direction.Axis.Y) {
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(BellBlock.ATTACHMENT, (clickedFace == Direction.DOWN) ? BellAttachType.CEILING : BellAttachType.FLOOR)).setValue(BellBlock.FACING, context.getHorizontalDirection());
            if (blockState.canSurvive(context.getLevel(), clickedPos)) {
                return blockState;
            }
        }
        else {
            final boolean flag = (axis == Direction.Axis.X && level.getBlockState(clickedPos.west()).isFaceSturdy(level, clickedPos.west(), Direction.EAST) && level.getBlockState(clickedPos.east()).isFaceSturdy(level, clickedPos.east(), Direction.WEST)) || (axis == Direction.Axis.Z && level.getBlockState(clickedPos.north()).isFaceSturdy(level, clickedPos.north(), Direction.SOUTH) && level.getBlockState(clickedPos.south()).isFaceSturdy(level, clickedPos.south(), Direction.NORTH));
            BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(BellBlock.FACING, clickedFace.getOpposite())).setValue(BellBlock.ATTACHMENT, flag ? BellAttachType.DOUBLE_WALL : BellAttachType.SINGLE_WALL);
            if (blockState2.canSurvive(context.getLevel(), context.getClickedPos())) {
                return blockState2;
            }
            final boolean isFaceSturdy = level.getBlockState(clickedPos.below()).isFaceSturdy(level, clickedPos.below(), Direction.UP);
            blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue(BellBlock.ATTACHMENT, isFaceSturdy ? BellAttachType.FLOOR : BellAttachType.CEILING);
            if (blockState2.canSurvive(context.getLevel(), context.getClickedPos())) {
                return blockState2;
            }
        }
        return null;
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks()) {
            this.attemptToRing(level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final BellAttachType bellAttachType = state.getValue(BellBlock.ATTACHMENT);
        final Direction opposite = getConnectedDirection(state).getOpposite();
        if (opposite == direction && !state.canSurvive(level, pos) && bellAttachType != BellAttachType.DOUBLE_WALL) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction.getAxis() == state.getValue(BellBlock.FACING).getAxis()) {
            if (bellAttachType == BellAttachType.DOUBLE_WALL && !neighborState.isFaceSturdy(level, neighborPos, direction)) {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(BellBlock.ATTACHMENT, BellAttachType.SINGLE_WALL)).setValue(BellBlock.FACING, direction.getOpposite());
            }
            if (bellAttachType == BellAttachType.SINGLE_WALL && opposite.getOpposite() == direction && neighborState.isFaceSturdy(level, neighborPos, state.getValue(BellBlock.FACING))) {
                return ((StateHolder<O, BlockState>)state).setValue(BellBlock.ATTACHMENT, BellAttachType.DOUBLE_WALL);
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction opposite = getConnectedDirection(state).getOpposite();
        return (opposite == Direction.UP) ? Block.canSupportCenter(level, pos.above(), Direction.DOWN) : FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, opposite);
    }
    
    private static Direction getConnectedDirection(final BlockState state) {
        switch (state.getValue(BellBlock.ATTACHMENT)) {
            case FLOOR: {
                return Direction.UP;
            }
            case CEILING: {
                return Direction.DOWN;
            }
            default: {
                return state.getValue(BellBlock.FACING).getOpposite();
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BellBlock.FACING, BellBlock.ATTACHMENT, BellBlock.POWERED);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new BellBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.BELL, level.isClientSide() ? BellBlockEntity::clientTick : BellBlockEntity::serverTick);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(BellBlock.FACING, rotation.rotate(state.getValue(BellBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(BellBlock.FACING)));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BellBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        ATTACHMENT = BlockStateProperties.BELL_ATTACHMENT;
        POWERED = BlockStateProperties.POWERED;
        BELL_SHAPE = Shapes.or(Block.column(6.0, 6.0, 13.0), Block.column(8.0, 4.0, 6.0));
        SHAPE_CEILING = Shapes.or(BellBlock.BELL_SHAPE, Block.column(2.0, 13.0, 16.0));
        SHAPE_FLOOR = Shapes.rotateHorizontalAxis(Block.cube(16.0, 16.0, 8.0));
        SHAPE_DOUBLE_WALL = Shapes.rotateHorizontalAxis(Shapes.or(BellBlock.BELL_SHAPE, Block.column(2.0, 16.0, 13.0, 15.0)));
        SHAPE_SINGLE_WALL = Shapes.rotateHorizontal(Shapes.or(BellBlock.BELL_SHAPE, Block.boxZ(2.0, 13.0, 15.0, 0.0, 13.0)));
    }
}
