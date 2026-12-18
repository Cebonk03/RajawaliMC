// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class WallBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<WallBlock> CODEC;
    public static final BooleanProperty UP;
    public static final EnumProperty<WallSide> EAST;
    public static final EnumProperty<WallSide> NORTH;
    public static final EnumProperty<WallSide> SOUTH;
    public static final EnumProperty<WallSide> WEST;
    public static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION;
    public static final BooleanProperty WATERLOGGED;
    private final Function<BlockState, VoxelShape> shapes;
    private final Function<BlockState, VoxelShape> collisionShapes;
    private static final VoxelShape TEST_SHAPE_POST;
    private static final Map<Direction, VoxelShape> TEST_SHAPES_WALL;
    
    public MapCodec<WallBlock> codec() {
        return WallBlock.CODEC;
    }
    
    public WallBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)WallBlock.UP, true)).setValue(WallBlock.NORTH, WallSide.NONE)).setValue(WallBlock.EAST, WallSide.NONE)).setValue(WallBlock.SOUTH, WallSide.NONE)).setValue(WallBlock.WEST, WallSide.NONE)).setValue((Property<Comparable>)WallBlock.WATERLOGGED, false));
        this.shapes = this.makeShapes(16.0f, 14.0f);
        this.collisionShapes = this.makeShapes(24.0f, 24.0f);
    }
    
    private Function<BlockState, VoxelShape> makeShapes(final float height, final float width) {
        final VoxelShape voxelShape = Block.column(8.0, 0.0, height);
        final int i = 6;
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.boxZ(6.0, 0.0, width, 0.0, 11.0));
        final Map<Direction, VoxelShape> map2 = Shapes.rotateHorizontal(Block.boxZ(6.0, 0.0, height, 0.0, 11.0));
        return this.getShapeForEachState(state -> {
            VoxelShape voxelShape2 = state.getValue((Property<Boolean>)WallBlock.UP) ? voxelShape : Shapes.empty();
            WallBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, EnumProperty<WallSide>> entry = iterator.next();
                VoxelShape shape2 = null;
                switch (state.getValue(entry.getValue())) {
                    default: {
                        throw new MatchException(null, null);
                    }
                    case NONE: {
                        Shapes.empty();
                        break;
                    }
                    case LOW: {
                        shape2 = map.get(entry.getKey());
                        break;
                    }
                    case TALL: {
                        shape2 = map1.get(entry.getKey());
                        break;
                    }
                }
                final VoxelShape shape3;
                voxelShape2 = Shapes.or(shape3, shape2);
            }
            return voxelShape2;
        }, (Property<?>[])new Property[] { WallBlock.WATERLOGGED });
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.collisionShapes.apply(state);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    private boolean connectsTo(final BlockState state, final boolean sideSolid, final Direction direction) {
        final Block block = state.getBlock();
        final boolean flag = block instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(state, direction);
        return state.is(BlockTags.WALLS) || (!Block.isExceptionForConnection(state) && sideSolid) || block instanceof IronBarsBlock || flag;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final BlockPos blockPos = clickedPos.north();
        final BlockPos blockPos2 = clickedPos.east();
        final BlockPos blockPos3 = clickedPos.south();
        final BlockPos blockPos4 = clickedPos.west();
        final BlockPos blockPos5 = clickedPos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        final BlockState blockState2 = level.getBlockState(blockPos2);
        final BlockState blockState3 = level.getBlockState(blockPos3);
        final BlockState blockState4 = level.getBlockState(blockPos4);
        final BlockState blockState5 = level.getBlockState(blockPos5);
        final boolean flag = this.connectsTo(blockState, blockState.isFaceSturdy(level, blockPos, Direction.SOUTH), Direction.SOUTH);
        final boolean flag2 = this.connectsTo(blockState2, blockState2.isFaceSturdy(level, blockPos2, Direction.WEST), Direction.WEST);
        final boolean flag3 = this.connectsTo(blockState3, blockState3.isFaceSturdy(level, blockPos3, Direction.NORTH), Direction.NORTH);
        final boolean flag4 = this.connectsTo(blockState4, blockState4.isFaceSturdy(level, blockPos4, Direction.EAST), Direction.EAST);
        final BlockState blockState6 = ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)WallBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
        return this.updateShape(level, blockState6, blockPos5, blockState5, flag, flag2, flag3, flag4);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)WallBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction == Direction.DOWN) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        return (direction == Direction.UP) ? this.topUpdate(level, state, neighborPos, neighborState) : this.sideUpdate(level, pos, state, neighborPos, neighborState, direction);
    }
    
    private static boolean isConnected(final BlockState state, final Property<WallSide> heightProperty) {
        return state.getValue(heightProperty) != WallSide.NONE;
    }
    
    private static boolean isCovered(final VoxelShape shape1, final VoxelShape shape2) {
        return !Shapes.joinIsNotEmpty(shape2, shape1, BooleanOp.ONLY_FIRST);
    }
    
    private BlockState topUpdate(final LevelReader level, final BlockState state, final BlockPos neighborPos, final BlockState neighborState) {
        final boolean isConnected = isConnected(state, WallBlock.NORTH);
        final boolean isConnected2 = isConnected(state, WallBlock.EAST);
        final boolean isConnected3 = isConnected(state, WallBlock.SOUTH);
        final boolean isConnected4 = isConnected(state, WallBlock.WEST);
        return this.updateShape(level, state, neighborPos, neighborState, isConnected, isConnected2, isConnected3, isConnected4);
    }
    
    private BlockState sideUpdate(final LevelReader level, final BlockPos currentPos, final BlockState state, final BlockPos neighborPos, final BlockState neighborState, final Direction direction) {
        final Direction opposite = direction.getOpposite();
        final boolean flag = (direction == Direction.NORTH) ? this.connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, opposite), opposite) : isConnected(state, WallBlock.NORTH);
        final boolean flag2 = (direction == Direction.EAST) ? this.connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, opposite), opposite) : isConnected(state, WallBlock.EAST);
        final boolean flag3 = (direction == Direction.SOUTH) ? this.connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, opposite), opposite) : isConnected(state, WallBlock.SOUTH);
        final boolean flag4 = (direction == Direction.WEST) ? this.connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, opposite), opposite) : isConnected(state, WallBlock.WEST);
        final BlockPos blockPos = currentPos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        return this.updateShape(level, state, blockPos, blockState, flag, flag2, flag3, flag4);
    }
    
    private BlockState updateShape(final LevelReader level, final BlockState state, final BlockPos pos, final BlockState neighborState, final boolean northConnection, final boolean eastConnection, final boolean southConnection, final boolean westConnection) {
        final VoxelShape faceShape = neighborState.getCollisionShape(level, pos).getFaceShape(Direction.DOWN);
        final BlockState blockState = this.updateSides(state, northConnection, eastConnection, southConnection, westConnection, faceShape);
        return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)WallBlock.UP, this.shouldRaisePost(blockState, neighborState, faceShape));
    }
    
    private boolean shouldRaisePost(final BlockState state, final BlockState neighborState, final VoxelShape shape) {
        final boolean flag = neighborState.getBlock() instanceof WallBlock && neighborState.getValue((Property<Boolean>)WallBlock.UP);
        if (flag) {
            return true;
        }
        final WallSide wallSide = state.getValue(WallBlock.NORTH);
        final WallSide wallSide2 = state.getValue(WallBlock.SOUTH);
        final WallSide wallSide3 = state.getValue(WallBlock.EAST);
        final WallSide wallSide4 = state.getValue(WallBlock.WEST);
        final boolean flag2 = wallSide2 == WallSide.NONE;
        final boolean flag3 = wallSide4 == WallSide.NONE;
        final boolean flag4 = wallSide3 == WallSide.NONE;
        final boolean flag5 = wallSide == WallSide.NONE;
        final boolean flag6 = (flag5 && flag2 && flag3 && flag4) || flag5 != flag2 || flag3 != flag4;
        if (flag6) {
            return true;
        }
        final boolean flag7 = (wallSide == WallSide.TALL && wallSide2 == WallSide.TALL) || (wallSide3 == WallSide.TALL && wallSide4 == WallSide.TALL);
        return !flag7 && (neighborState.is(BlockTags.WALL_POST_OVERRIDE) || isCovered(shape, WallBlock.TEST_SHAPE_POST));
    }
    
    private BlockState updateSides(final BlockState state, final boolean northConnection, final boolean eastConnection, final boolean southConnection, final boolean westConnection, final VoxelShape wallShape) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.NORTH, this.makeWallState(northConnection, wallShape, WallBlock.TEST_SHAPES_WALL.get(Direction.NORTH)))).setValue(WallBlock.EAST, this.makeWallState(eastConnection, wallShape, WallBlock.TEST_SHAPES_WALL.get(Direction.EAST)))).setValue(WallBlock.SOUTH, this.makeWallState(southConnection, wallShape, WallBlock.TEST_SHAPES_WALL.get(Direction.SOUTH)))).setValue(WallBlock.WEST, this.makeWallState(westConnection, wallShape, WallBlock.TEST_SHAPES_WALL.get(Direction.WEST)));
    }
    
    private WallSide makeWallState(final boolean allowConnection, final VoxelShape shape, final VoxelShape neighborShape) {
        if (allowConnection) {
            return isCovered(shape, neighborShape) ? WallSide.TALL : WallSide.LOW;
        }
        return WallSide.NONE;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)WallBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !state.getValue((Property<Boolean>)WallBlock.WATERLOGGED);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WallBlock.UP, WallBlock.NORTH, WallBlock.EAST, WallBlock.WEST, WallBlock.SOUTH, WallBlock.WATERLOGGED);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.NORTH, (WallSide)state.getValue((Property<V>)WallBlock.SOUTH))).setValue(WallBlock.EAST, (WallSide)state.getValue((Property<V>)WallBlock.WEST))).setValue(WallBlock.SOUTH, (WallSide)state.getValue((Property<V>)WallBlock.NORTH))).setValue(WallBlock.WEST, (WallSide)state.getValue((Property<V>)WallBlock.EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.NORTH, (WallSide)state.getValue((Property<V>)WallBlock.EAST))).setValue(WallBlock.EAST, (WallSide)state.getValue((Property<V>)WallBlock.SOUTH))).setValue(WallBlock.SOUTH, (WallSide)state.getValue((Property<V>)WallBlock.WEST))).setValue(WallBlock.WEST, (WallSide)state.getValue((Property<V>)WallBlock.NORTH));
            }
            case CLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.NORTH, (WallSide)state.getValue((Property<V>)WallBlock.WEST))).setValue(WallBlock.EAST, (WallSide)state.getValue((Property<V>)WallBlock.NORTH))).setValue(WallBlock.SOUTH, (WallSide)state.getValue((Property<V>)WallBlock.EAST))).setValue(WallBlock.WEST, (WallSide)state.getValue((Property<V>)WallBlock.SOUTH));
            }
            default: {
                return state;
            }
        }
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.NORTH, (WallSide)state.getValue((Property<V>)WallBlock.SOUTH))).setValue(WallBlock.SOUTH, (WallSide)state.getValue((Property<V>)WallBlock.NORTH));
            }
            case FRONT_BACK: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(WallBlock.EAST, (WallSide)state.getValue((Property<V>)WallBlock.WEST))).setValue(WallBlock.WEST, (WallSide)state.getValue((Property<V>)WallBlock.EAST));
            }
            default: {
                return super.mirror(state, mirror);
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WallBlock::new);
        UP = BlockStateProperties.UP;
        EAST = BlockStateProperties.EAST_WALL;
        NORTH = BlockStateProperties.NORTH_WALL;
        SOUTH = BlockStateProperties.SOUTH_WALL;
        WEST = BlockStateProperties.WEST_WALL;
        PROPERTY_BY_DIRECTION = ImmutableMap.copyOf((Map<?, ?>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, WallBlock.NORTH, Direction.EAST, WallBlock.EAST, Direction.SOUTH, WallBlock.SOUTH, (K)Direction.WEST, WallBlock.WEST)));
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        TEST_SHAPE_POST = Block.column(2.0, 0.0, 16.0);
        TEST_SHAPES_WALL = Shapes.rotateHorizontal(Block.boxZ(2.0, 16.0, 0.0, 9.0));
    }
}
