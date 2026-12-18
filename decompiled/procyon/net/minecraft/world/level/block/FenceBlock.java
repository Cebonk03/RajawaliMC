// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;

public class FenceBlock extends CrossCollisionBlock
{
    public static final MapCodec<FenceBlock> CODEC;
    private final Function<BlockState, VoxelShape> occlusionShapes;
    
    public MapCodec<FenceBlock> codec() {
        return FenceBlock.CODEC;
    }
    
    public FenceBlock(final Properties properties) {
        super(4.0f, 16.0f, 4.0f, 16.0f, 24.0f, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, false)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, false)).setValue((Property<Comparable>)CrossCollisionBlock.WATERLOGGED, false));
        this.occlusionShapes = this.makeShapes(4.0f, 16.0f, 2.0f, 6.0f, 15.0f);
    }
    
    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return this.occlusionShapes.apply(state);
    }
    
    @Override
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    public boolean connectsTo(final BlockState state, final boolean isSideSolid, final Direction direction) {
        final Block block = state.getBlock();
        final boolean isSameFence = this.isSameFence(state);
        final boolean flag = block instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(state, direction);
        return (!Block.isExceptionForConnection(state) && isSideSolid) || isSameFence || flag;
    }
    
    private boolean isSameFence(final BlockState state) {
        return state.is(BlockTags.FENCES) && state.is(BlockTags.WOODEN_FENCES) == this.defaultBlockState().is(BlockTags.WOODEN_FENCES);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return level.isClientSide() ? InteractionResult.PASS : LeadItem.bindPlayerMobs(player, level, pos);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockGetter level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final BlockPos blockPos = clickedPos.north();
        final BlockPos blockPos2 = clickedPos.east();
        final BlockPos blockPos3 = clickedPos.south();
        final BlockPos blockPos4 = clickedPos.west();
        final BlockState blockState = level.getBlockState(blockPos);
        final BlockState blockState2 = level.getBlockState(blockPos2);
        final BlockState blockState3 = level.getBlockState(blockPos3);
        final BlockState blockState4 = level.getBlockState(blockPos4);
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, this.connectsTo(blockState, blockState.isFaceSturdy(level, blockPos, Direction.SOUTH), Direction.SOUTH))).setValue((Property<Comparable>)CrossCollisionBlock.EAST, this.connectsTo(blockState2, blockState2.isFaceSturdy(level, blockPos2, Direction.WEST), Direction.WEST))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, this.connectsTo(blockState3, blockState3.isFaceSturdy(level, blockPos3, Direction.NORTH), Direction.NORTH))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, this.connectsTo(blockState4, blockState4.isFaceSturdy(level, blockPos4, Direction.EAST), Direction.EAST))).setValue((Property<Comparable>)CrossCollisionBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)CrossCollisionBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getAxis().isHorizontal() ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(direction), this.connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, direction.getOpposite()), direction.getOpposite())) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CrossCollisionBlock.NORTH, CrossCollisionBlock.EAST, CrossCollisionBlock.WEST, CrossCollisionBlock.SOUTH, CrossCollisionBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FenceBlock::new);
    }
}
