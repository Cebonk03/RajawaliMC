// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SeaPickleBlock extends VegetationBlock implements BonemealableBlock, SimpleWaterloggedBlock
{
    public static final MapCodec<SeaPickleBlock> CODEC;
    public static final int MAX_PICKLES = 4;
    public static final IntegerProperty PICKLES;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE_ONE;
    private static final VoxelShape SHAPE_TWO;
    private static final VoxelShape SHAPE_THREE;
    private static final VoxelShape SHAPE_FOUR;
    
    public MapCodec<SeaPickleBlock> codec() {
        return SeaPickleBlock.CODEC;
    }
    
    protected SeaPickleBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, 1)).setValue((Property<Comparable>)SeaPickleBlock.WATERLOGGED, true));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        if (blockState.is(this)) {
            return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, Math.min(4, blockState.getValue((Property<Integer>)SeaPickleBlock.PICKLES) + 1));
        }
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)SeaPickleBlock.WATERLOGGED, flag);
    }
    
    public static boolean isDead(final BlockState state) {
        return !state.getValue((Property<Boolean>)SeaPickleBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return !state.getCollisionShape(level, pos).getFaceShape(Direction.UP).isEmpty() || state.isFaceSturdy(level, pos, Direction.UP);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return this.mayPlaceOn(level.getBlockState(blockPos), level, blockPos);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue((Property<Boolean>)SeaPickleBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return (!useContext.isSecondaryUseActive() && useContext.getItemInHand().is(this.asItem()) && state.getValue((Property<Integer>)SeaPickleBlock.PICKLES) < 4) || super.canBeReplaced(state, useContext);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return switch (state.getValue((Property<Integer>)SeaPickleBlock.PICKLES)) {
            case 2 -> SeaPickleBlock.SHAPE_TWO;
            case 3 -> SeaPickleBlock.SHAPE_THREE;
            case 4 -> SeaPickleBlock.SHAPE_FOUR;
            default -> SeaPickleBlock.SHAPE_ONE;
        };
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SeaPickleBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SeaPickleBlock.PICKLES, SeaPickleBlock.WATERLOGGED);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return !isDead(state) && level.getBlockState(pos.below()).is(BlockTags.CORAL_BLOCKS);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final int i = 5;
        int i2 = 1;
        final int i3 = 2;
        int i4 = 0;
        final int i5 = pos.getX() - 2;
        int i6 = 0;
        for (int i7 = 0; i7 < 5; ++i7) {
            for (int i8 = 0; i8 < i2; ++i8) {
                for (int i9 = 2 + pos.getY() - 1, i10 = i9 - 2; i10 < i9; ++i10) {
                    final BlockPos blockPos = new BlockPos(i5 + i7, i10, pos.getZ() - i6 + i8);
                    if (!blockPos.equals(pos) && random.nextInt(6) == 0 && level.getBlockState(blockPos).is(Blocks.WATER)) {
                        final BlockState blockState = level.getBlockState(blockPos.below());
                        if (blockState.is(BlockTags.CORAL_BLOCKS)) {
                            level.setBlock(blockPos, ((StateHolder<O, BlockState>)Blocks.SEA_PICKLE.defaultBlockState()).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, random.nextInt(4) + 1), 3);
                        }
                    }
                }
            }
            if (i4 < 2) {
                i2 += 2;
                ++i6;
            }
            else {
                i2 -= 2;
                --i6;
            }
            ++i4;
        }
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, 4), 2);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SeaPickleBlock::new);
        PICKLES = BlockStateProperties.PICKLES;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_ONE = Block.column(4.0, 0.0, 6.0);
        SHAPE_TWO = Block.column(10.0, 0.0, 6.0);
        SHAPE_THREE = Block.column(12.0, 0.0, 6.0);
        SHAPE_FOUR = Block.column(12.0, 0.0, 7.0);
    }
}
