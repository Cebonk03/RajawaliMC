// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class MangroveRootsBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<MangroveRootsBlock> CODEC;
    public static final BooleanProperty WATERLOGGED;
    
    public MapCodec<MangroveRootsBlock> codec() {
        return MangroveRootsBlock.CODEC;
    }
    
    protected MangroveRootsBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)MangroveRootsBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean skipRendering(final BlockState state, final BlockState adjacentState, final Direction direction) {
        return adjacentState.is(Blocks.MANGROVE_ROOTS) && direction.getAxis() == Direction.Axis.Y;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)MangroveRootsBlock.WATERLOGGED, flag);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)MangroveRootsBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)MangroveRootsBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MangroveRootsBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(MangroveRootsBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
