// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class SeagrassBlock extends VegetationBlock implements BonemealableBlock, LiquidBlockContainer
{
    public static final MapCodec<SeagrassBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<SeagrassBlock> codec() {
        return SeagrassBlock.CODEC;
    }
    
    protected SeagrassBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SeagrassBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.isFaceSturdy(level, pos, Direction.UP) && !state.is(Blocks.MAGMA_BLOCK);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return (fluidState.is(FluidTags.WATER) && fluidState.getAmount() == 8) ? super.getStateForPlacement(context) : null;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final BlockState blockState = super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        if (!blockState.isAir()) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return blockState;
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return level.getBlockState(pos.above()).is(Blocks.WATER);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource(false);
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockState blockState = Blocks.TALL_SEAGRASS.defaultBlockState();
        final BlockState blockState2 = ((StateHolder<O, BlockState>)blockState).setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.UPPER);
        final BlockPos blockPos = pos.above();
        level.setBlock(pos, blockState, 2);
        level.setBlock(blockPos, blockState2, 2);
    }
    
    @Override
    public boolean canPlaceLiquid(final LivingEntity owner, final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        return false;
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SeagrassBlock::new);
        SHAPE = Block.column(12.0, 0.0, 12.0);
    }
}
