// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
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

public class LadderBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<LadderBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty WATERLOGGED;
    public static final Map<Direction, VoxelShape> SHAPES;
    
    public MapCodec<LadderBlock> codec() {
        return LadderBlock.CODEC;
    }
    
    protected LadderBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(LadderBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)LadderBlock.WATERLOGGED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return LadderBlock.SHAPES.get(state.getValue(LadderBlock.FACING));
    }
    
    private boolean canAttachTo(final BlockGetter level, final BlockPos pos, final Direction direction) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.isFaceSturdy(level, pos, direction);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction direction = state.getValue(LadderBlock.FACING);
        return this.canAttachTo(level, pos.relative(direction.getOpposite()), direction);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction.getOpposite() == state.getValue(LadderBlock.FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue((Property<Boolean>)LadderBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        if (!context.replacingClickedOnBlock()) {
            final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
            if (blockState.is(this) && blockState.getValue(LadderBlock.FACING) == context.getClickedFace()) {
                return null;
            }
        }
        BlockState blockState = this.defaultBlockState();
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(LadderBlock.FACING, direction.getOpposite());
                if (blockState.canSurvive(level, clickedPos)) {
                    return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)LadderBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(LadderBlock.FACING, rotation.rotate(state.getValue(LadderBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(LadderBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LadderBlock.FACING, LadderBlock.WATERLOGGED);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)LadderBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LadderBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 13.0, 16.0));
    }
}
