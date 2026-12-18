// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.google.common.base.MoreObjects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class TripWireHookBlock extends Block
{
    public static final MapCodec<TripWireHookBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty ATTACHED;
    protected static final int WIRE_DIST_MIN = 1;
    protected static final int WIRE_DIST_MAX = 42;
    private static final int RECHECK_PERIOD = 10;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    public MapCodec<TripWireHookBlock> codec() {
        return TripWireHookBlock.CODEC;
    }
    
    public TripWireHookBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(TripWireHookBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)TripWireHookBlock.POWERED, false)).setValue((Property<Comparable>)TripWireHookBlock.ATTACHED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return TripWireHookBlock.SHAPES.get(state.getValue(TripWireHookBlock.FACING));
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction direction = state.getValue(TripWireHookBlock.FACING);
        final BlockPos blockPos = pos.relative(direction.getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        return direction.getAxis().isHorizontal() && blockState.isFaceSturdy(level, blockPos, direction);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getOpposite() == state.getValue(TripWireHookBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)TripWireHookBlock.POWERED, false)).setValue((Property<Comparable>)TripWireHookBlock.ATTACHED, false);
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction[] nearestLookingDirections2;
        final Direction[] nearestLookingDirections = nearestLookingDirections2 = context.getNearestLookingDirections();
        for (final Direction direction : nearestLookingDirections2) {
            if (direction.getAxis().isHorizontal()) {
                final Direction opposite = direction.getOpposite();
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(TripWireHookBlock.FACING, opposite);
                if (blockState.canSurvive(level, clickedPos)) {
                    return blockState;
                }
            }
        }
        return null;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        calculateState(level, pos, state, false, false, -1, null);
    }
    
    public static void calculateState(final Level level, final BlockPos pos, final BlockState hookState, final boolean attaching, final boolean shouldNotifyNeighbours, final int searchRange, final BlockState state) {
        final Optional<Direction> optionalValue = hookState.getOptionalValue(TripWireHookBlock.FACING);
        if (optionalValue.isPresent()) {
            final Direction direction = optionalValue.get();
            final boolean flag = hookState.getOptionalValue((Property<Boolean>)TripWireHookBlock.ATTACHED).orElse(false);
            final boolean flag2 = hookState.getOptionalValue((Property<Boolean>)TripWireHookBlock.POWERED).orElse(false);
            final Block block = hookState.getBlock();
            boolean flag3 = !attaching;
            boolean flag4 = false;
            int i = 0;
            final BlockState[] blockStates = new BlockState[42];
            int i2 = 1;
            while (i2 < 42) {
                final BlockPos blockPos = pos.relative(direction, i2);
                BlockState blockState = level.getBlockState(blockPos);
                if (blockState.is(Blocks.TRIPWIRE_HOOK)) {
                    if (blockState.getValue(TripWireHookBlock.FACING) == direction.getOpposite()) {
                        i = i2;
                        break;
                    }
                    break;
                }
                else {
                    if (!blockState.is(Blocks.TRIPWIRE) && i2 != searchRange) {
                        blockStates[i2] = null;
                        flag3 = false;
                    }
                    else {
                        if (i2 == searchRange) {
                            blockState = MoreObjects.firstNonNull(state, blockState);
                        }
                        final boolean flag5 = !blockState.getValue((Property<Boolean>)TripWireBlock.DISARMED);
                        final boolean poweredValue = blockState.getValue((Property<Boolean>)TripWireBlock.POWERED);
                        flag4 |= (flag5 && poweredValue);
                        blockStates[i2] = blockState;
                        if (i2 == searchRange) {
                            level.scheduleTick(pos, block, 10);
                            flag3 &= flag5;
                        }
                    }
                    ++i2;
                }
            }
            flag3 &= (i > 1);
            flag4 &= flag3;
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)block.defaultBlockState()).trySetValue((Property<Comparable>)TripWireHookBlock.ATTACHED, flag3)).trySetValue((Property<Comparable>)TripWireHookBlock.POWERED, flag4);
            boolean cancelledEmitterHook = false;
            boolean cancelledReceiverHook = false;
            final boolean wasPowered = flag2;
            final boolean willBePowered = flag4;
            if (i > 0) {
                final BlockPos blockPosx = pos.relative(direction, i);
                if (wasPowered != willBePowered) {
                    final int newCurrent = willBePowered ? 15 : 0;
                    final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, blockPosx), wasPowered ? 15 : 0, newCurrent);
                    event.callEvent();
                    cancelledReceiverHook = (event.getNewCurrent() != newCurrent);
                }
                if (!cancelledReceiverHook) {
                    final Direction opposite = direction.getOpposite();
                    level.setBlock(blockPosx, ((StateHolder<O, BlockState>)blockState2).setValue(TripWireHookBlock.FACING, opposite), 3);
                    notifyNeighbors(block, level, blockPosx, opposite);
                    emitState(level, blockPosx, flag3, flag4, flag, flag2);
                }
            }
            if (wasPowered != willBePowered) {
                final int newCurrent2 = willBePowered ? 15 : 0;
                final BlockRedstoneEvent event2 = new BlockRedstoneEvent(CraftBlock.at(level, pos), wasPowered ? 15 : 0, newCurrent2);
                event2.callEvent();
                cancelledEmitterHook = (event2.getNewCurrent() != newCurrent2);
            }
            if (!cancelledEmitterHook) {
                emitState(level, pos, flag3, flag4, flag, flag2);
                if (!attaching) {
                    if (GlobalConfiguration.get().unsupportedSettings.skipTripwireHookPlacementValidation || level.getBlockState(pos).is(Blocks.TRIPWIRE_HOOK)) {
                        level.setBlock(pos, ((StateHolder<O, BlockState>)blockState2).setValue(TripWireHookBlock.FACING, direction), 3);
                    }
                    if (shouldNotifyNeighbours) {
                        notifyNeighbors(block, level, pos, direction);
                    }
                }
            }
            if (flag != flag3) {
                for (int i3 = 1; i3 < i; ++i3) {
                    final BlockPos blockPos2 = pos.relative(direction, i3);
                    final BlockState blockState3 = blockStates[i3];
                    if (blockState3 != null) {
                        final BlockState blockState4 = level.getBlockState(blockPos2);
                        if ((UniverseConfig.allowTripwireDisarmingExploit || blockState4.is(Blocks.TRIPWIRE) || blockState4.is(Blocks.TRIPWIRE_HOOK)) && (!GlobalConfiguration.get().blockUpdates.disableTripwireUpdates || !blockState4.is(Blocks.TRIPWIRE))) {
                            level.setBlock(blockPos2, ((StateHolder<O, BlockState>)blockState3).trySetValue((Property<Comparable>)TripWireHookBlock.ATTACHED, flag3), 3);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        calculateState(level, pos, state, false, true, -1, null);
    }
    
    private static void emitState(final Level level, final BlockPos pos, final boolean attached, final boolean powered, final boolean wasAttached, final boolean wasPowered) {
        if (powered && !wasPowered) {
            level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.4f, 0.6f);
            level.gameEvent(null, GameEvent.BLOCK_ACTIVATE, pos);
        }
        else if (!powered && wasPowered) {
            level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_OFF, SoundSource.BLOCKS, 0.4f, 0.5f);
            level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
        }
        else if (attached && !wasAttached) {
            level.playSound(null, pos, SoundEvents.TRIPWIRE_ATTACH, SoundSource.BLOCKS, 0.4f, 0.7f);
            level.gameEvent(null, GameEvent.BLOCK_ATTACH, pos);
        }
        else if (!attached && wasAttached) {
            level.playSound(null, pos, SoundEvents.TRIPWIRE_DETACH, SoundSource.BLOCKS, 0.4f, 1.2f / (level.random.nextFloat() * 0.2f + 0.9f));
            level.gameEvent(null, GameEvent.BLOCK_DETACH, pos);
        }
    }
    
    private static void notifyNeighbors(final Block block, final Level level, final BlockPos pos, final Direction direction) {
        final Direction opposite = direction.getOpposite();
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, opposite, Direction.UP);
        level.updateNeighborsAt(pos, block, orientation);
        level.updateNeighborsAt(pos.relative(opposite), block, orientation);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            final boolean attachedValue = state.getValue((Property<Boolean>)TripWireHookBlock.ATTACHED);
            final boolean poweredValue = state.getValue((Property<Boolean>)TripWireHookBlock.POWERED);
            if (attachedValue || poweredValue) {
                calculateState(level, pos, state, true, false, -1, null);
            }
            if (poweredValue) {
                notifyNeighbors(this, level, pos, state.getValue(TripWireHookBlock.FACING));
            }
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Boolean>)TripWireHookBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        if (!state.getValue((Property<Boolean>)TripWireHookBlock.POWERED)) {
            return 0;
        }
        return (state.getValue(TripWireHookBlock.FACING) == side) ? 15 : 0;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(TripWireHookBlock.FACING, rotation.rotate(state.getValue(TripWireHookBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(TripWireHookBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TripWireHookBlock.FACING, TripWireHookBlock.POWERED, TripWireHookBlock.ATTACHED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TripWireHookBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        POWERED = BlockStateProperties.POWERED;
        ATTACHED = BlockStateProperties.ATTACHED;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(6.0, 0.0, 10.0, 10.0, 16.0));
    }
}
