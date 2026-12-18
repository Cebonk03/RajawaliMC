// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class IronBarsBlock extends CrossCollisionBlock
{
    public static final MapCodec<IronBarsBlock> CODEC;
    
    public MapCodec<? extends IronBarsBlock> codec() {
        return IronBarsBlock.CODEC;
    }
    
    protected IronBarsBlock(final Properties properties) {
        super(2.0f, 16.0f, 2.0f, 16.0f, 16.0f, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, false)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, false)).setValue((Property<Comparable>)CrossCollisionBlock.WATERLOGGED, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockGetter level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final BlockPos blockPos = clickedPos.north();
        final BlockPos blockPos2 = clickedPos.south();
        final BlockPos blockPos3 = clickedPos.west();
        final BlockPos blockPos4 = clickedPos.east();
        final BlockState blockState = level.getBlockState(blockPos);
        final BlockState blockState2 = level.getBlockState(blockPos2);
        final BlockState blockState3 = level.getBlockState(blockPos3);
        final BlockState blockState4 = level.getBlockState(blockPos4);
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, this.attachsTo(blockState, blockState.isFaceSturdy(level, blockPos, Direction.SOUTH)))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, this.attachsTo(blockState2, blockState2.isFaceSturdy(level, blockPos2, Direction.NORTH)))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, this.attachsTo(blockState3, blockState3.isFaceSturdy(level, blockPos3, Direction.EAST)))).setValue((Property<Comparable>)CrossCollisionBlock.EAST, this.attachsTo(blockState4, blockState4.isFaceSturdy(level, blockPos4, Direction.WEST)))).setValue((Property<Comparable>)CrossCollisionBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)CrossCollisionBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getAxis().isHorizontal() ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(direction), this.attachsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, direction.getOpposite()))) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }
    
    @Override
    protected boolean skipRendering(final BlockState state, final BlockState adjacentBlockState, final Direction side) {
        if (adjacentBlockState.is(this) || (adjacentBlockState.is(BlockTags.BARS) && state.is(BlockTags.BARS) && adjacentBlockState.hasProperty(CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite())))) {
            if (!side.getAxis().isHorizontal()) {
                return true;
            }
            if (state.getValue((Property<Boolean>)CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(side)) && adjacentBlockState.getValue((Property<Boolean>)CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite()))) {
                return true;
            }
        }
        return super.skipRendering(state, adjacentBlockState, side);
    }
    
    public final boolean attachsTo(final BlockState state, final boolean solidSide) {
        return (!Block.isExceptionForConnection(state) && solidSide) || state.getBlock() instanceof IronBarsBlock || state.is(BlockTags.WALLS);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CrossCollisionBlock.NORTH, CrossCollisionBlock.EAST, CrossCollisionBlock.WEST, CrossCollisionBlock.SOUTH, CrossCollisionBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(IronBarsBlock::new);
    }
}
