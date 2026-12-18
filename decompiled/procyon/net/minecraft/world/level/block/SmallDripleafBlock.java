// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class SmallDripleafBlock extends DoublePlantBlock implements BonemealableBlock, SimpleWaterloggedBlock
{
    public static final MapCodec<SmallDripleafBlock> CODEC;
    private static final BooleanProperty WATERLOGGED;
    public static final EnumProperty<Direction> FACING;
    private static final VoxelShape SHAPE;
    
    @Override
    public MapCodec<SmallDripleafBlock> codec() {
        return SmallDripleafBlock.CODEC;
    }
    
    public SmallDripleafBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER)).setValue((Property<Comparable>)SmallDripleafBlock.WATERLOGGED, false)).setValue(SmallDripleafBlock.FACING, Direction.NORTH));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SmallDripleafBlock.SHAPE;
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(BlockTags.SMALL_DRIPLEAF_PLACEABLE) || (level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER) && super.mayPlaceOn(state, level, pos));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = super.getStateForPlacement(context);
        return (blockState != null) ? DoublePlantBlock.copyWaterloggedFrom(context.getLevel(), context.getClickedPos(), ((StateHolder<O, BlockState>)blockState).setValue(SmallDripleafBlock.FACING, context.getHorizontalDirection().getOpposite())) : null;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (!level.isClientSide()) {
            final BlockPos blockPos = pos.above();
            final BlockState blockState = DoublePlantBlock.copyWaterloggedFrom(level, blockPos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER)).setValue(SmallDripleafBlock.FACING, (Direction)state.getValue((Property<V>)SmallDripleafBlock.FACING)));
            level.setBlock(blockPos, blockState, 3);
        }
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SmallDripleafBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        if (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
            return super.canSurvive(state, level, pos);
        }
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return this.mayPlaceOn(blockState, level, blockPos);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SmallDripleafBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DoublePlantBlock.HALF, SmallDripleafBlock.WATERLOGGED, SmallDripleafBlock.FACING);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        if (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
            final BlockPos blockPos = pos.above();
            level.setBlock(blockPos, level.getFluidState(blockPos).createLegacyBlock(), 18);
            BigDripleafBlock.placeWithRandomHeight(level, random, pos, state.getValue(SmallDripleafBlock.FACING));
        }
        else {
            final BlockPos blockPos = pos.below();
            this.performBonemeal(level, random, blockPos, level.getBlockState(blockPos));
        }
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(SmallDripleafBlock.FACING, rotation.rotate(state.getValue(SmallDripleafBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(SmallDripleafBlock.FACING)));
    }
    
    @Override
    protected float getMaxVerticalOffset() {
        return 0.1f;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SmallDripleafBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        SHAPE = Block.column(12.0, 0.0, 13.0);
    }
}
