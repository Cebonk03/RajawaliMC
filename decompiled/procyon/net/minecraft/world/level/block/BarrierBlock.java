// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class BarrierBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<BarrierBlock> CODEC;
    public static final BooleanProperty WATERLOGGED;
    
    public MapCodec<BarrierBlock> codec() {
        return BarrierBlock.CODEC;
    }
    
    protected BarrierBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BarrierBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return state.getFluidState().isEmpty();
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    @Override
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return 1.0f;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)BarrierBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)BarrierBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BarrierBlock.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BarrierBlock.WATERLOGGED);
    }
    
    @Override
    public ItemStack pickupBlock(final LivingEntity owner, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        if (owner instanceof final Player player) {
            if (player.isCreative()) {
                return super.pickupBlock(owner, level, pos, state);
            }
        }
        return ItemStack.EMPTY;
    }
    
    @Override
    public boolean canPlaceLiquid(final LivingEntity owner, final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        if (owner instanceof final Player player) {
            if (player.isCreative() && super.canPlaceLiquid(owner, level, pos, state, fluid)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BarrierBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
