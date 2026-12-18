// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class LanternBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<LanternBlock> CODEC;
    public static final BooleanProperty HANGING;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE_STANDING;
    private static final VoxelShape SHAPE_HANGING;
    
    public MapCodec<? extends LanternBlock> codec() {
        return LanternBlock.CODEC;
    }
    
    public LanternBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)LanternBlock.HANGING, false)).setValue((Property<Comparable>)LanternBlock.WATERLOGGED, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis() == Direction.Axis.Y) {
                final BlockState blockState = ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)LanternBlock.HANGING, direction == Direction.UP);
                if (blockState.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)LanternBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)LanternBlock.HANGING) ? LanternBlock.SHAPE_HANGING : LanternBlock.SHAPE_STANDING;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LanternBlock.HANGING, LanternBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction opposite = getConnectedDirection(state).getOpposite();
        return Block.canSupportCenter(level, pos.relative(opposite), opposite.getOpposite());
    }
    
    protected static Direction getConnectedDirection(final BlockState state) {
        return state.getValue((Property<Boolean>)LanternBlock.HANGING) ? Direction.DOWN : Direction.UP;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)LanternBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return (getConnectedDirection(state).getOpposite() == direction && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)LanternBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LanternBlock::new);
        HANGING = BlockStateProperties.HANGING;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_STANDING = Shapes.or(Block.column(4.0, 7.0, 9.0), Block.column(6.0, 0.0, 7.0));
        SHAPE_HANGING = LanternBlock.SHAPE_STANDING.move(0.0, 0.0625, 0.0).optimize();
    }
}
