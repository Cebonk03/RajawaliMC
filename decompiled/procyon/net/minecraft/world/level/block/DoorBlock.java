// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class DoorBlock extends Block
{
    public static final MapCodec<DoorBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF;
    public static final EnumProperty<DoorHingeSide> HINGE;
    public static final BooleanProperty OPEN;
    public static final BooleanProperty POWERED;
    private static final Map<Direction, VoxelShape> SHAPES;
    private final BlockSetType type;
    
    public MapCodec<? extends DoorBlock> codec() {
        return DoorBlock.CODEC;
    }
    
    protected DoorBlock(final BlockSetType type, final Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DoorBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)DoorBlock.OPEN, false)).setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)).setValue((Property<Comparable>)DoorBlock.POWERED, false)).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
    }
    
    public BlockSetType type() {
        return this.type;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final Direction direction = state.getValue(DoorBlock.FACING);
        final Direction direction2 = state.getValue((Property<Boolean>)DoorBlock.OPEN) ? ((state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT) ? direction.getCounterClockWise() : direction.getClockWise()) : direction;
        return DoorBlock.SHAPES.get(direction2);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final DoubleBlockHalf doubleBlockHalf = state.getValue(DoorBlock.HALF);
        if (direction.getAxis() != Direction.Axis.Y || doubleBlockHalf == DoubleBlockHalf.LOWER != (direction == Direction.UP)) {
            return (doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        return (neighborState.getBlock() instanceof DoorBlock && neighborState.getValue(DoorBlock.HALF) != doubleBlockHalf) ? ((StateHolder<O, BlockState>)neighborState).setValue(DoorBlock.HALF, doubleBlockHalf) : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks() && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && this.type.canOpenByWindCharge() && !state.getValue((Property<Boolean>)DoorBlock.POWERED)) {
            this.setOpen(null, level, state, pos, !this.isOpen(state));
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide() && (player.preventsBlockDrops() || !player.hasCorrectToolForDrops(state))) {
            DoublePlantBlock.preventDropFromBottomPart(level, pos, state, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return switch (pathComputationType) {
            default -> throw new MatchException(null, null);
            case LAND,  AIR -> state.getValue((Property<Boolean>)DoorBlock.OPEN);
            case WATER -> false;
        };
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final Level level = context.getLevel();
        if (clickedPos.getY() < level.getMaxY() && level.getBlockState(clickedPos.above()).canBeReplaced(context)) {
            final boolean flag = level.hasNeighborSignal(clickedPos) || level.hasNeighborSignal(clickedPos.above());
            return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DoorBlock.FACING, context.getHorizontalDirection())).setValue(DoorBlock.HINGE, this.getHinge(context))).setValue((Property<Comparable>)DoorBlock.POWERED, flag)).setValue((Property<Comparable>)DoorBlock.OPEN, flag)).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        }
        return null;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        level.setBlock(pos.above(), ((StateHolder<O, BlockState>)state).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
    }
    
    private DoorHingeSide getHinge(final BlockPlaceContext context) {
        final BlockGetter level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction horizontalDirection = context.getHorizontalDirection();
        final BlockPos blockPos = clickedPos.above();
        final Direction counterClockWise = horizontalDirection.getCounterClockWise();
        final BlockPos blockPos2 = clickedPos.relative(counterClockWise);
        final BlockState blockState = level.getBlockState(blockPos2);
        final BlockPos blockPos3 = blockPos.relative(counterClockWise);
        final BlockState blockState2 = level.getBlockState(blockPos3);
        final Direction clockWise = horizontalDirection.getClockWise();
        final BlockPos blockPos4 = clickedPos.relative(clockWise);
        final BlockState blockState3 = level.getBlockState(blockPos4);
        final BlockPos blockPos5 = blockPos.relative(clockWise);
        final BlockState blockState4 = level.getBlockState(blockPos5);
        final int i = (blockState.isCollisionShapeFullBlock(level, blockPos2) ? -1 : 0) + (blockState2.isCollisionShapeFullBlock(level, blockPos3) ? -1 : 0) + (blockState3.isCollisionShapeFullBlock(level, blockPos4) ? 1 : 0) + (blockState4.isCollisionShapeFullBlock(level, blockPos5) ? 1 : 0);
        final boolean flag = blockState.getBlock() instanceof DoorBlock && blockState.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        final boolean flag2 = blockState3.getBlock() instanceof DoorBlock && blockState3.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        if ((flag && !flag2) || i > 0) {
            return DoorHingeSide.RIGHT;
        }
        if ((!flag2 || flag) && i >= 0) {
            final int stepX = horizontalDirection.getStepX();
            final int stepZ = horizontalDirection.getStepZ();
            final Vec3 clickLocation = context.getClickLocation();
            final double d = clickLocation.x - clickedPos.getX();
            final double d2 = clickLocation.z - clickedPos.getZ();
            return ((stepX >= 0 || d2 >= 0.5) && (stepX <= 0 || d2 <= 0.5) && (stepZ >= 0 || d <= 0.5) && (stepZ <= 0 || d >= 0.5)) ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT;
        }
        return DoorHingeSide.LEFT;
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!this.type.canOpenByHand()) {
            return InteractionResult.PASS;
        }
        state = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)DoorBlock.OPEN);
        level.setBlock(pos, state, 10);
        this.playSound(player, level, pos, state.getValue((Property<Boolean>)DoorBlock.OPEN));
        level.gameEvent(player, this.isOpen(state) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.SUCCESS;
    }
    
    public boolean isOpen(final BlockState state) {
        return state.getValue((Property<Boolean>)DoorBlock.OPEN);
    }
    
    public void setOpen(final Entity entity, final Level level, final BlockState state, final BlockPos pos, final boolean _open) {
        if (state.is(this) && state.getValue((Property<Boolean>)DoorBlock.OPEN) != _open) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DoorBlock.OPEN, _open), 10);
            this.playSound(entity, level, pos, _open);
            level.gameEvent(entity, _open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        final BlockPos otherHalf = pos.relative((state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) ? Direction.UP : Direction.DOWN);
        final org.bukkit.block.Block bukkitBlock = CraftBlock.at(level, pos);
        final org.bukkit.block.Block blockTop = CraftBlock.at(level, otherHalf);
        int power = bukkitBlock.getBlockPower();
        final int powerTop = blockTop.getBlockPower();
        if (powerTop > power) {
            power = powerTop;
        }
        final int oldPower = state.getValue((Property<Boolean>)DoorBlock.POWERED) ? 15 : 0;
        if (oldPower == 0 ^ power == 0) {
            final BlockRedstoneEvent event = new BlockRedstoneEvent(bukkitBlock, oldPower, power);
            event.callEvent();
            final boolean flag = event.getNewCurrent() > 0;
            if (flag != state.getValue((Property<Boolean>)DoorBlock.OPEN)) {
                this.playSound(null, level, pos, flag);
                level.gameEvent(null, flag ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DoorBlock.POWERED, flag)).setValue((Property<Comparable>)DoorBlock.OPEN, flag), 2);
        }
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) ? blockState.isFaceSturdy(level, blockPos, Direction.UP) : blockState.is(this);
    }
    
    private void playSound(final Entity source, final Level level, final BlockPos pos, final boolean isOpening) {
        level.playSound(source, pos, isOpening ? this.type.doorOpen() : this.type.doorClose(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1f + 0.9f);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(DoorBlock.FACING, rotation.rotate(state.getValue(DoorBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return (mirror == Mirror.NONE) ? state : ((StateHolder<O, BlockState>)state.rotate(mirror.getRotation(state.getValue(DoorBlock.FACING)))).cycle(DoorBlock.HINGE);
    }
    
    @Override
    protected long getSeed(final BlockState state, final BlockPos pos) {
        return Mth.getSeed(pos.getX(), pos.below((state.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) ? 1 : 0).getY(), pos.getZ());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DoorBlock.HALF, DoorBlock.FACING, DoorBlock.OPEN, DoorBlock.HINGE, DoorBlock.POWERED);
    }
    
    public static boolean isWoodenDoor(final Level level, final BlockPos pos) {
        return isWoodenDoor(level.getBlockState(pos));
    }
    
    public static boolean isWoodenDoor(final BlockState state) {
        final Block block = state.getBlock();
        if (block instanceof final DoorBlock doorBlock) {
            if (doorBlock.type().canOpenByHand()) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(DoorBlock::type), BlockBehaviour.propertiesCodec()).apply(instance, DoorBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
        HINGE = BlockStateProperties.DOOR_HINGE;
        OPEN = BlockStateProperties.OPEN;
        POWERED = BlockStateProperties.POWERED;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 13.0, 16.0));
    }
}
