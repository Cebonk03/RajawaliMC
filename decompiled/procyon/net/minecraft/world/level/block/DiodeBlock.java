// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class DiodeBlock extends HorizontalDirectionalBlock
{
    public static final BooleanProperty POWERED;
    private static final VoxelShape SHAPE;
    
    protected DiodeBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected abstract MapCodec<? extends DiodeBlock> codec();
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return DiodeBlock.SHAPE;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return this.canSurviveOn(level, blockPos, level.getBlockState(blockPos));
    }
    
    protected boolean canSurviveOn(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.RIGID);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!this.isLocked(level, pos, state)) {
            final boolean poweredValue = state.getValue((Property<Boolean>)DiodeBlock.POWERED);
            final boolean shouldTurnOn = this.shouldTurnOn(level, pos, state);
            if (poweredValue && !shouldTurnOn) {
                if (CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                    return;
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DiodeBlock.POWERED, false), 2);
            }
            else if (!poweredValue) {
                if (CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                    return;
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DiodeBlock.POWERED, true), 2);
                if (!shouldTurnOn) {
                    level.scheduleTick(pos, this, this.getDelay(state), TickPriority.VERY_HIGH);
                }
            }
        }
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getSignal(level, pos, side);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        if (!state.getValue((Property<Boolean>)DiodeBlock.POWERED)) {
            return 0;
        }
        return (state.getValue(HorizontalDirectionalBlock.FACING) == side) ? this.getOutputSignal(level, pos, state) : 0;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (state.canSurvive(level, pos)) {
            this.checkTickOnNeighbor(level, pos, state);
        }
        else {
            final BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            Block.dropResources(state, level, pos, blockEntity);
            level.removeBlock(pos, false);
            for (final Direction direction : Direction.VALUES) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
        }
    }
    
    protected void checkTickOnNeighbor(final Level level, final BlockPos pos, final BlockState state) {
        if (!this.isLocked(level, pos, state)) {
            final boolean poweredValue = state.getValue((Property<Boolean>)DiodeBlock.POWERED);
            final boolean shouldTurnOn = this.shouldTurnOn(level, pos, state);
            if (poweredValue != shouldTurnOn && !level.getBlockTicks().willTickThisTick(pos, this)) {
                TickPriority tickPriority = TickPriority.HIGH;
                if (this.shouldPrioritize(level, pos, state)) {
                    tickPriority = TickPriority.EXTREMELY_HIGH;
                }
                else if (poweredValue) {
                    tickPriority = TickPriority.VERY_HIGH;
                }
                level.scheduleTick(pos, this, this.getDelay(state), tickPriority);
            }
        }
    }
    
    public boolean isLocked(final LevelReader level, final BlockPos pos, final BlockState state) {
        return false;
    }
    
    protected boolean shouldTurnOn(final Level level, final BlockPos pos, final BlockState state) {
        return this.getInputSignal(level, pos, state) > 0;
    }
    
    protected int getInputSignal(final Level level, final BlockPos pos, final BlockState state) {
        final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
        final BlockPos blockPos = pos.relative(direction);
        final int signal = level.getSignal(blockPos, direction);
        if (signal >= 15) {
            return signal;
        }
        final BlockState blockState = level.getBlockState(blockPos);
        return Math.max(signal, blockState.is(Blocks.REDSTONE_WIRE) ? ((int)blockState.getValue((Property<Integer>)RedStoneWireBlock.POWER)) : 0);
    }
    
    protected int getAlternateSignal(final SignalGetter level, final BlockPos pos, final BlockState state) {
        final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
        final Direction clockWise = direction.getClockWise();
        final Direction counterClockWise = direction.getCounterClockWise();
        final boolean flag = this.sideInputDiodesOnly();
        return Math.max(level.getControlInputSignal(pos.relative(clockWise), clockWise, flag), level.getControlInputSignal(pos.relative(counterClockWise), counterClockWise, flag));
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (this.shouldTurnOn(level, pos, state)) {
            level.scheduleTick(pos, this, 1);
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        this.updateNeighborsInFront(level, pos, state);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            this.updateNeighborsInFront(level, pos, state);
        }
    }
    
    protected void updateNeighborsInFront(final Level level, final BlockPos pos, final BlockState state) {
        final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
        final BlockPos blockPos = pos.relative(direction.getOpposite());
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, direction.getOpposite(), Direction.UP);
        level.neighborChanged(blockPos, this, orientation);
        level.updateNeighborsAtExceptFromFacing(blockPos, this, direction, orientation);
    }
    
    protected boolean sideInputDiodesOnly() {
        return false;
    }
    
    protected int getOutputSignal(final BlockGetter level, final BlockPos pos, final BlockState state) {
        return 15;
    }
    
    public static boolean isDiode(final BlockState state) {
        return state.getBlock() instanceof DiodeBlock;
    }
    
    public boolean shouldPrioritize(final BlockGetter level, final BlockPos pos, final BlockState state) {
        final Direction opposite = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        final BlockState blockState = level.getBlockState(pos.relative(opposite));
        return isDiode(blockState) && blockState.getValue(HorizontalDirectionalBlock.FACING) != opposite;
    }
    
    protected abstract int getDelay(final BlockState p0);
    
    static {
        POWERED = BlockStateProperties.POWERED;
        SHAPE = Block.column(16.0, 0.0, 2.0);
    }
}
