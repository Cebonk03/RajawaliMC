// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class ScaffoldingBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<ScaffoldingBlock> CODEC;
    private static final int TICK_DELAY = 1;
    private static final VoxelShape SHAPE_STABLE;
    private static final VoxelShape SHAPE_UNSTABLE_BOTTOM;
    private static final VoxelShape SHAPE_UNSTABLE;
    private static final VoxelShape SHAPE_BELOW_BLOCK;
    public static final int STABILITY_MAX_DISTANCE = 7;
    public static final IntegerProperty DISTANCE;
    public static final BooleanProperty WATERLOGGED;
    public static final BooleanProperty BOTTOM;
    
    public MapCodec<ScaffoldingBlock> codec() {
        return ScaffoldingBlock.CODEC;
    }
    
    protected ScaffoldingBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)ScaffoldingBlock.DISTANCE, 7)).setValue((Property<Comparable>)ScaffoldingBlock.WATERLOGGED, false)).setValue((Property<Comparable>)ScaffoldingBlock.BOTTOM, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ScaffoldingBlock.DISTANCE, ScaffoldingBlock.WATERLOGGED, ScaffoldingBlock.BOTTOM);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (!context.isHoldingItem(state.getBlock().asItem())) {
            return state.getValue((Property<Boolean>)ScaffoldingBlock.BOTTOM) ? ScaffoldingBlock.SHAPE_UNSTABLE : ScaffoldingBlock.SHAPE_STABLE;
        }
        return Shapes.block();
    }
    
    @Override
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.block();
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return useContext.getItemInHand().is(this.asItem());
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final Level level = context.getLevel();
        final int distance = getDistance(level, clickedPos);
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)ScaffoldingBlock.WATERLOGGED, level.getFluidState(clickedPos).getType() == Fluids.WATER)).setValue((Property<Comparable>)ScaffoldingBlock.DISTANCE, distance)).setValue((Property<Comparable>)ScaffoldingBlock.BOTTOM, this.isBottom(level, clickedPos, distance));
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 1);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)ScaffoldingBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!level.isClientSide()) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return state;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final int distance = getDistance(level, pos);
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ScaffoldingBlock.DISTANCE, distance)).setValue((Property<Comparable>)ScaffoldingBlock.BOTTOM, this.isBottom(level, pos, distance));
        if (blockState.getValue((Property<Integer>)ScaffoldingBlock.DISTANCE) == 7 && !CraftEventFactory.callBlockFadeEvent(level, pos, blockState.getFluidState().createLegacyBlock()).isCancelled()) {
            if (state.getValue((Property<Integer>)ScaffoldingBlock.DISTANCE) == 7) {
                FallingBlockEntity.fall(level, pos, blockState);
            }
            else {
                level.destroyBlock(pos, true);
            }
        }
        else if (state != blockState) {
            level.setBlock(pos, blockState, 3);
        }
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return getDistance(level, pos) < 7;
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (context.isPlacement()) {
            return Shapes.empty();
        }
        if (context.isAbove(Shapes.block(), pos, true) && !context.isDescending()) {
            return ScaffoldingBlock.SHAPE_STABLE;
        }
        return (state.getValue((Property<Integer>)ScaffoldingBlock.DISTANCE) != 0 && state.getValue((Property<Boolean>)ScaffoldingBlock.BOTTOM) && context.isAbove(ScaffoldingBlock.SHAPE_BELOW_BLOCK, pos, true)) ? ScaffoldingBlock.SHAPE_UNSTABLE_BOTTOM : Shapes.empty();
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)ScaffoldingBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    private boolean isBottom(final BlockGetter level, final BlockPos pos, final int distance) {
        return distance > 0 && !level.getBlockState(pos.below()).is(this);
    }
    
    public static int getDistance(final BlockGetter level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.DOWN);
        final BlockState blockState = level.getBlockState(mutableBlockPos);
        int i = 7;
        if (blockState.is(Blocks.SCAFFOLDING)) {
            i = blockState.getValue((Property<Integer>)ScaffoldingBlock.DISTANCE);
        }
        else if (blockState.isFaceSturdy(level, mutableBlockPos, Direction.UP)) {
            return 0;
        }
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockState blockState2 = level.getBlockState(mutableBlockPos.setWithOffset(pos, direction));
            if (blockState2.is(Blocks.SCAFFOLDING)) {
                i = Math.min(i, blockState2.getValue((Property<Integer>)ScaffoldingBlock.DISTANCE) + 1);
                if (i == 1) {
                    break;
                }
                continue;
            }
        }
        return i;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ScaffoldingBlock::new);
        SHAPE_STABLE = Shapes.or(Block.column(16.0, 14.0, 16.0), Shapes.rotateHorizontal(Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 2.0)).values().stream().reduce(Shapes.empty(), Shapes::or));
        SHAPE_UNSTABLE_BOTTOM = Block.column(16.0, 0.0, 2.0);
        SHAPE_UNSTABLE = Shapes.or(ScaffoldingBlock.SHAPE_STABLE, ScaffoldingBlock.SHAPE_UNSTABLE_BOTTOM, Shapes.rotateHorizontal(Block.boxZ(16.0, 0.0, 2.0, 0.0, 2.0)).values().stream().reduce(Shapes.empty(), Shapes::or));
        SHAPE_BELOW_BLOCK = Shapes.block().move(0.0, -1.0, 0.0).optimize();
        DISTANCE = BlockStateProperties.STABILITY_DISTANCE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        BOTTOM = BlockStateProperties.BOTTOM;
    }
}
