// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class HangingRootsBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<HangingRootsBlock> CODEC;
    private static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE;
    
    public MapCodec<HangingRootsBlock> codec() {
        return HangingRootsBlock.CODEC;
    }
    
    protected HangingRootsBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)HangingRootsBlock.WATERLOGGED, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HangingRootsBlock.WATERLOGGED);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)HangingRootsBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = super.getStateForPlacement(context);
        if (blockState != null) {
            final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
            return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)HangingRootsBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
        }
        return null;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.isFaceSturdy(level, blockPos, Direction.DOWN);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return HangingRootsBlock.SHAPE;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.UP && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue((Property<Boolean>)HangingRootsBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(HangingRootsBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(12.0, 10.0, 16.0);
    }
}
