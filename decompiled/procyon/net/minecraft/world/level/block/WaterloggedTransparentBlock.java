// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class WaterloggedTransparentBlock extends TransparentBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<WaterloggedTransparentBlock> CODEC;
    public static final BooleanProperty WATERLOGGED;
    
    @Override
    protected MapCodec<? extends WaterloggedTransparentBlock> codec() {
        return WaterloggedTransparentBlock.CODEC;
    }
    
    protected WaterloggedTransparentBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)WaterloggedTransparentBlock.WATERLOGGED, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)WaterloggedTransparentBlock.WATERLOGGED, fluidState.is(Fluids.WATER));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)WaterloggedTransparentBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)WaterloggedTransparentBlock.WATERLOGGED) ? Fluids.WATER.getSource(true) : super.getFluidState(state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WaterloggedTransparentBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WaterloggedTransparentBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
