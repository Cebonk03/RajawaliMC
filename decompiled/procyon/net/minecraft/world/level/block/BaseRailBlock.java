// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class BaseRailBlock extends Block implements SimpleWaterloggedBlock
{
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE_FLAT;
    private static final VoxelShape SHAPE_SLOPE;
    private final boolean isStraight;
    
    public static boolean isRail(final Level level, final BlockPos pos) {
        return isRail(level.getBlockState(pos));
    }
    
    public static boolean isRail(final BlockState state) {
        return state.is(BlockTags.RAILS) && state.getBlock() instanceof BaseRailBlock;
    }
    
    protected BaseRailBlock(final boolean isStraight, final Properties properties) {
        super(properties);
        this.isStraight = isStraight;
    }
    
    @Override
    protected abstract MapCodec<? extends BaseRailBlock> codec();
    
    public boolean isStraight() {
        return this.isStraight;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue(this.getShapeProperty()).isSlope() ? BaseRailBlock.SHAPE_SLOPE : BaseRailBlock.SHAPE_FLAT;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return Block.canSupportRigidBlock(level, pos.below());
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock())) {
            this.updateState(state, level, pos, movedByPiston);
        }
    }
    
    protected BlockState updateState(BlockState state, final Level level, final BlockPos pos, final boolean movedByPiston) {
        state = this.updateDir(level, pos, state, true);
        if (this.isStraight) {
            level.neighborChanged(state, pos, this, null, movedByPiston);
            state = level.getBlockState(pos);
        }
        return state;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide() && level.getBlockState(pos).is(this)) {
            final RailShape railShape = state.getValue(this.getShapeProperty());
            if (shouldBeRemoved(pos, level, railShape)) {
                Block.dropResources(state, level, pos);
                level.removeBlock(pos, movedByPiston);
            }
            else {
                this.updateState(state, level, pos, neighborBlock);
            }
        }
    }
    
    private static boolean shouldBeRemoved(final BlockPos pos, final Level level, final RailShape shape) {
        if (!Block.canSupportRigidBlock(level, pos.below())) {
            return true;
        }
        switch (shape) {
            case ASCENDING_EAST: {
                return !Block.canSupportRigidBlock(level, pos.east());
            }
            case ASCENDING_WEST: {
                return !Block.canSupportRigidBlock(level, pos.west());
            }
            case ASCENDING_NORTH: {
                return !Block.canSupportRigidBlock(level, pos.north());
            }
            case ASCENDING_SOUTH: {
                return !Block.canSupportRigidBlock(level, pos.south());
            }
            default: {
                return false;
            }
        }
    }
    
    protected void updateState(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock) {
    }
    
    protected BlockState updateDir(final Level level, final BlockPos pos, final BlockState state, final boolean alwaysPlace) {
        if (level.isClientSide()) {
            return state;
        }
        final RailShape railShape = state.getValue(this.getShapeProperty());
        return new RailState(level, pos, state).place(level.hasNeighborSignal(pos), alwaysPlace, railShape).getState();
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            if (state.getValue(this.getShapeProperty()).isSlope()) {
                level.updateNeighborsAt(pos.above(), this);
            }
            if (this.isStraight) {
                level.updateNeighborsAt(pos, this);
                level.updateNeighborsAt(pos.below(), this);
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        final BlockState blockState = super.defaultBlockState();
        final Direction horizontalDirection = context.getHorizontalDirection();
        final boolean flag2 = horizontalDirection == Direction.EAST || horizontalDirection == Direction.WEST;
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState).setValue(this.getShapeProperty(), flag2 ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH)).setValue((Property<Comparable>)BaseRailBlock.WATERLOGGED, flag);
    }
    
    public abstract Property<RailShape> getShapeProperty();
    
    protected RailShape rotate(final RailShape railShape, final Rotation rotation) {
        RailShape railShape2 = null;
        Label_0435: {
            switch (rotation) {
                case CLOCKWISE_180: {
                    switch (railShape) {
                        case ASCENDING_EAST: {
                            railShape2 = RailShape.ASCENDING_WEST;
                            break Label_0435;
                        }
                        case ASCENDING_WEST: {
                            railShape2 = RailShape.ASCENDING_EAST;
                            break Label_0435;
                        }
                        case ASCENDING_NORTH: {
                            railShape2 = RailShape.ASCENDING_SOUTH;
                            break Label_0435;
                        }
                        case ASCENDING_SOUTH: {
                            railShape2 = RailShape.ASCENDING_NORTH;
                            break Label_0435;
                        }
                        case NORTH_SOUTH: {
                            railShape2 = RailShape.NORTH_SOUTH;
                            break Label_0435;
                        }
                        case EAST_WEST: {
                            railShape2 = RailShape.EAST_WEST;
                            break Label_0435;
                        }
                        case SOUTH_EAST: {
                            railShape2 = RailShape.NORTH_WEST;
                            break Label_0435;
                        }
                        case SOUTH_WEST: {
                            railShape2 = RailShape.NORTH_EAST;
                            break Label_0435;
                        }
                        case NORTH_WEST: {
                            railShape2 = RailShape.SOUTH_EAST;
                            break Label_0435;
                        }
                        case NORTH_EAST: {
                            railShape2 = RailShape.SOUTH_WEST;
                            break Label_0435;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                case COUNTERCLOCKWISE_90: {
                    switch (railShape) {
                        case ASCENDING_EAST: {
                            railShape2 = RailShape.ASCENDING_NORTH;
                            break Label_0435;
                        }
                        case ASCENDING_WEST: {
                            railShape2 = RailShape.ASCENDING_SOUTH;
                            break Label_0435;
                        }
                        case ASCENDING_NORTH: {
                            railShape2 = RailShape.ASCENDING_WEST;
                            break Label_0435;
                        }
                        case ASCENDING_SOUTH: {
                            railShape2 = RailShape.ASCENDING_EAST;
                            break Label_0435;
                        }
                        case NORTH_SOUTH: {
                            railShape2 = RailShape.EAST_WEST;
                            break Label_0435;
                        }
                        case EAST_WEST: {
                            railShape2 = RailShape.NORTH_SOUTH;
                            break Label_0435;
                        }
                        case SOUTH_EAST: {
                            railShape2 = RailShape.NORTH_EAST;
                            break Label_0435;
                        }
                        case SOUTH_WEST: {
                            railShape2 = RailShape.SOUTH_EAST;
                            break Label_0435;
                        }
                        case NORTH_WEST: {
                            railShape2 = RailShape.SOUTH_WEST;
                            break Label_0435;
                        }
                        case NORTH_EAST: {
                            railShape2 = RailShape.NORTH_WEST;
                            break Label_0435;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                case CLOCKWISE_90: {
                    switch (railShape) {
                        case ASCENDING_EAST: {
                            railShape2 = RailShape.ASCENDING_SOUTH;
                            break Label_0435;
                        }
                        case ASCENDING_WEST: {
                            railShape2 = RailShape.ASCENDING_NORTH;
                            break Label_0435;
                        }
                        case ASCENDING_NORTH: {
                            railShape2 = RailShape.ASCENDING_EAST;
                            break Label_0435;
                        }
                        case ASCENDING_SOUTH: {
                            railShape2 = RailShape.ASCENDING_WEST;
                            break Label_0435;
                        }
                        case NORTH_SOUTH: {
                            railShape2 = RailShape.EAST_WEST;
                            break Label_0435;
                        }
                        case EAST_WEST: {
                            railShape2 = RailShape.NORTH_SOUTH;
                            break Label_0435;
                        }
                        case SOUTH_EAST: {
                            railShape2 = RailShape.SOUTH_WEST;
                            break Label_0435;
                        }
                        case SOUTH_WEST: {
                            railShape2 = RailShape.NORTH_WEST;
                            break Label_0435;
                        }
                        case NORTH_WEST: {
                            railShape2 = RailShape.NORTH_EAST;
                            break Label_0435;
                        }
                        case NORTH_EAST: {
                            railShape2 = RailShape.SOUTH_EAST;
                            break Label_0435;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                default: {
                    railShape2 = railShape;
                    break;
                }
            }
        }
        return railShape2;
    }
    
    protected RailShape mirror(final RailShape railShape, final Mirror mirror) {
        RailShape railShape2 = null;
        Label_0237: {
            switch (mirror) {
                case LEFT_RIGHT: {
                    switch (railShape) {
                        case ASCENDING_NORTH: {
                            railShape2 = RailShape.ASCENDING_SOUTH;
                            break Label_0237;
                        }
                        case ASCENDING_SOUTH: {
                            railShape2 = RailShape.ASCENDING_NORTH;
                            break Label_0237;
                        }
                        default: {
                            railShape2 = railShape;
                            break Label_0237;
                        }
                        case SOUTH_EAST: {
                            railShape2 = RailShape.NORTH_EAST;
                            break Label_0237;
                        }
                        case SOUTH_WEST: {
                            railShape2 = RailShape.NORTH_WEST;
                            break Label_0237;
                        }
                        case NORTH_WEST: {
                            railShape2 = RailShape.SOUTH_WEST;
                            break Label_0237;
                        }
                        case NORTH_EAST: {
                            railShape2 = RailShape.SOUTH_EAST;
                            break Label_0237;
                        }
                    }
                    break;
                }
                case FRONT_BACK: {
                    switch (railShape) {
                        case ASCENDING_EAST: {
                            railShape2 = RailShape.ASCENDING_WEST;
                            break Label_0237;
                        }
                        case ASCENDING_WEST: {
                            railShape2 = RailShape.ASCENDING_EAST;
                            break Label_0237;
                        }
                        default: {
                            railShape2 = railShape;
                            break Label_0237;
                        }
                        case SOUTH_EAST: {
                            railShape2 = RailShape.SOUTH_WEST;
                            break Label_0237;
                        }
                        case SOUTH_WEST: {
                            railShape2 = RailShape.SOUTH_EAST;
                            break Label_0237;
                        }
                        case NORTH_WEST: {
                            railShape2 = RailShape.NORTH_EAST;
                            break Label_0237;
                        }
                        case NORTH_EAST: {
                            railShape2 = RailShape.NORTH_WEST;
                            break Label_0237;
                        }
                    }
                    break;
                }
                default: {
                    railShape2 = railShape;
                    break;
                }
            }
        }
        return railShape2;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)BaseRailBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)BaseRailBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    static {
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_FLAT = Block.column(16.0, 0.0, 2.0);
        SHAPE_SLOPE = Block.column(16.0, 0.0, 8.0);
    }
}
