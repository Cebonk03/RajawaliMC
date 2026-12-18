// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.math.OctahedralGroup;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class StairBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<StairBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<Half> HALF;
    public static final EnumProperty<StairsShape> SHAPE;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE_OUTER;
    private static final VoxelShape SHAPE_STRAIGHT;
    private static final VoxelShape SHAPE_INNER;
    private static final Map<Direction, VoxelShape> SHAPE_BOTTOM_OUTER;
    private static final Map<Direction, VoxelShape> SHAPE_BOTTOM_STRAIGHT;
    private static final Map<Direction, VoxelShape> SHAPE_BOTTOM_INNER;
    private static final Map<Direction, VoxelShape> SHAPE_TOP_OUTER;
    private static final Map<Direction, VoxelShape> SHAPE_TOP_STRAIGHT;
    private static final Map<Direction, VoxelShape> SHAPE_TOP_INNER;
    private final Block base;
    protected final BlockState baseState;
    
    public MapCodec<? extends StairBlock> codec() {
        return StairBlock.CODEC;
    }
    
    protected StairBlock(final BlockState baseState, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(StairBlock.FACING, Direction.NORTH)).setValue(StairBlock.HALF, Half.BOTTOM)).setValue(StairBlock.SHAPE, StairsShape.STRAIGHT)).setValue((Property<Comparable>)StairBlock.WATERLOGGED, false));
        this.base = baseState.getBlock();
        this.baseState = baseState;
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final boolean flag = state.getValue(StairBlock.HALF) == Half.BOTTOM;
        final Direction direction = state.getValue(StairBlock.FACING);
        final Map<Direction, VoxelShape> map2;
        final Map var10000 = map2 = switch (state.getValue(StairBlock.SHAPE)) {
            default -> throw new MatchException(null, null);
            case STRAIGHT -> flag ? StairBlock.SHAPE_BOTTOM_STRAIGHT : StairBlock.SHAPE_TOP_STRAIGHT;
            case OUTER_LEFT,  OUTER_RIGHT -> flag ? StairBlock.SHAPE_BOTTOM_OUTER : StairBlock.SHAPE_TOP_OUTER;
            case INNER_RIGHT,  INNER_LEFT -> flag ? StairBlock.SHAPE_BOTTOM_INNER : StairBlock.SHAPE_TOP_INNER;
        };
        return map2.get(switch (state.getValue(StairBlock.SHAPE)) {
            default -> throw new MatchException(null, null);
            case STRAIGHT,  OUTER_LEFT,  INNER_RIGHT -> direction;
            case INNER_LEFT -> direction.getCounterClockWise();
            case OUTER_RIGHT -> direction.getClockWise();
        });
    }
    
    @Override
    public float getExplosionResistance() {
        return this.base.getExplosionResistance();
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction clickedFace = context.getClickedFace();
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(clickedPos);
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(StairBlock.FACING, context.getHorizontalDirection())).setValue(StairBlock.HALF, (clickedFace != Direction.DOWN && (clickedFace == Direction.UP || context.getClickLocation().y - clickedPos.getY() <= 0.5)) ? Half.BOTTOM : Half.TOP)).setValue((Property<Comparable>)StairBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
        return ((StateHolder<O, BlockState>)blockState).setValue(StairBlock.SHAPE, getStairsShape(blockState, context.getLevel(), clickedPos));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)StairBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getAxis().isHorizontal() ? ((StateHolder<O, BlockState>)state).setValue(StairBlock.SHAPE, getStairsShape(state, level, pos)) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    private static StairsShape getStairsShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final Direction direction = state.getValue(StairBlock.FACING);
        final BlockState blockState = level.getBlockState(pos.relative(direction));
        if (isStairs(blockState) && state.getValue(StairBlock.HALF) == blockState.getValue(StairBlock.HALF)) {
            final Direction direction2 = blockState.getValue(StairBlock.FACING);
            if (direction2.getAxis() != state.getValue(StairBlock.FACING).getAxis() && canTakeShape(state, level, pos, direction2.getOpposite())) {
                if (direction2 == direction.getCounterClockWise()) {
                    return StairsShape.OUTER_LEFT;
                }
                return StairsShape.OUTER_RIGHT;
            }
        }
        final BlockState blockState2 = level.getBlockState(pos.relative(direction.getOpposite()));
        if (isStairs(blockState2) && state.getValue(StairBlock.HALF) == blockState2.getValue(StairBlock.HALF)) {
            final Direction direction3 = blockState2.getValue(StairBlock.FACING);
            if (direction3.getAxis() != state.getValue(StairBlock.FACING).getAxis() && canTakeShape(state, level, pos, direction3)) {
                if (direction3 == direction.getCounterClockWise()) {
                    return StairsShape.INNER_LEFT;
                }
                return StairsShape.INNER_RIGHT;
            }
        }
        return StairsShape.STRAIGHT;
    }
    
    private static boolean canTakeShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction face) {
        final BlockState blockState = level.getBlockState(pos.relative(face));
        return !isStairs(blockState) || blockState.getValue(StairBlock.FACING) != state.getValue(StairBlock.FACING) || blockState.getValue(StairBlock.HALF) != state.getValue(StairBlock.HALF);
    }
    
    public static boolean isStairs(final BlockState state) {
        return state.getBlock() instanceof StairBlock;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(StairBlock.FACING, rotation.rotate(state.getValue(StairBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        final Direction direction = state.getValue(StairBlock.FACING);
        final StairsShape stairsShape = state.getValue(StairBlock.SHAPE);
        Label_0332: {
            switch (mirror) {
                case LEFT_RIGHT: {
                    if (direction.getAxis() != Direction.Axis.Z) {
                        break;
                    }
                    switch (stairsShape) {
                        case OUTER_LEFT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT);
                        }
                        case INNER_RIGHT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.INNER_LEFT);
                        }
                        case INNER_LEFT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.INNER_RIGHT);
                        }
                        case OUTER_RIGHT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT);
                        }
                        default: {
                            return state.rotate(Rotation.CLOCKWISE_180);
                        }
                    }
                    break;
                }
                case FRONT_BACK: {
                    if (direction.getAxis() != Direction.Axis.X) {
                        break;
                    }
                    switch (stairsShape) {
                        case STRAIGHT: {
                            return state.rotate(Rotation.CLOCKWISE_180);
                        }
                        case OUTER_LEFT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT);
                        }
                        case INNER_RIGHT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.INNER_RIGHT);
                        }
                        case INNER_LEFT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.INNER_LEFT);
                        }
                        case OUTER_RIGHT: {
                            return ((StateHolder<O, BlockState>)state.rotate(Rotation.CLOCKWISE_180)).setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT);
                        }
                        default: {
                            break Label_0332;
                        }
                    }
                    break;
                }
            }
        }
        return super.mirror(state, mirror);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(StairBlock.FACING, StairBlock.HALF, StairBlock.SHAPE, StairBlock.WATERLOGGED);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)StairBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockState.CODEC.fieldOf("base_state").forGetter(stairBlock -> stairBlock.baseState), BlockBehaviour.propertiesCodec()).apply(instance, StairBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        HALF = BlockStateProperties.HALF;
        SHAPE = BlockStateProperties.STAIRS_SHAPE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_OUTER = Shapes.or(Block.column(16.0, 0.0, 8.0), Block.box(0.0, 8.0, 0.0, 8.0, 16.0, 8.0));
        SHAPE_STRAIGHT = Shapes.or(StairBlock.SHAPE_OUTER, Shapes.rotate(StairBlock.SHAPE_OUTER, OctahedralGroup.BLOCK_ROT_Y_90));
        SHAPE_INNER = Shapes.or(StairBlock.SHAPE_STRAIGHT, Shapes.rotate(StairBlock.SHAPE_STRAIGHT, OctahedralGroup.BLOCK_ROT_Y_90));
        SHAPE_BOTTOM_OUTER = Shapes.rotateHorizontal(StairBlock.SHAPE_OUTER);
        SHAPE_BOTTOM_STRAIGHT = Shapes.rotateHorizontal(StairBlock.SHAPE_STRAIGHT);
        SHAPE_BOTTOM_INNER = Shapes.rotateHorizontal(StairBlock.SHAPE_INNER);
        SHAPE_TOP_OUTER = Shapes.rotateHorizontal(StairBlock.SHAPE_OUTER, OctahedralGroup.INVERT_Y);
        SHAPE_TOP_STRAIGHT = Shapes.rotateHorizontal(StairBlock.SHAPE_STRAIGHT, OctahedralGroup.INVERT_Y);
        SHAPE_TOP_INNER = Shapes.rotateHorizontal(StairBlock.SHAPE_INNER, OctahedralGroup.INVERT_Y);
    }
}
