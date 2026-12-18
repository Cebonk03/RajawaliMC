// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class ObserverBlock extends DirectionalBlock
{
    public static final MapCodec<ObserverBlock> CODEC;
    public static final BooleanProperty POWERED;
    
    public MapCodec<ObserverBlock> codec() {
        return ObserverBlock.CODEC;
    }
    
    public ObserverBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DirectionalBlock.FACING, Direction.SOUTH)).setValue((Property<Comparable>)ObserverBlock.POWERED, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalBlock.FACING, ObserverBlock.POWERED);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(DirectionalBlock.FACING, rotation.rotate(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)ObserverBlock.POWERED)) {
            if (CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ObserverBlock.POWERED, false), 2);
        }
        else {
            if (CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ObserverBlock.POWERED, true), 2);
            level.scheduleTick(pos, this, 2);
        }
        this.updateNeighborsInFront(level, pos, state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue(DirectionalBlock.FACING) == direction && !state.getValue((Property<Boolean>)ObserverBlock.POWERED)) {
            this.startSignal(level, scheduledTickAccess, pos);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    private void startSignal(final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos) {
        if (!level.isClientSide() && !scheduledTickAccess.getBlockTicks().hasScheduledTick(pos, this)) {
            scheduledTickAccess.scheduleTick(pos, this, 2);
        }
    }
    
    protected void updateNeighborsInFront(final Level level, final BlockPos pos, final BlockState state) {
        final Direction direction = state.getValue(DirectionalBlock.FACING);
        final BlockPos blockPos = pos.relative(direction.getOpposite());
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, direction.getOpposite(), null);
        level.neighborChanged(blockPos, this, orientation);
        level.updateNeighborsAtExceptFromFacing(blockPos, this, direction, orientation);
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getSignal(level, pos, side);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (state.getValue((Property<Boolean>)ObserverBlock.POWERED) && state.getValue(DirectionalBlock.FACING) == side) ? 15 : 0;
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!state.is(oldState.getBlock()) && !level.isClientSide() && state.getValue((Property<Boolean>)ObserverBlock.POWERED) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ObserverBlock.POWERED, false);
            level.setBlock(pos, blockState, 18);
            this.updateNeighborsInFront(level, pos, blockState);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (state.getValue((Property<Boolean>)ObserverBlock.POWERED) && level.getBlockTicks().hasScheduledTick(pos, this)) {
            this.updateNeighborsInFront(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ObserverBlock.POWERED, false));
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, context.getNearestLookingDirection().getOpposite().getOpposite());
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ObserverBlock::new);
        POWERED = BlockStateProperties.POWERED;
    }
}
