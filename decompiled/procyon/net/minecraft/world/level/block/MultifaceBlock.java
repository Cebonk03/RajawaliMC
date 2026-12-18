// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.Level;
import java.util.Objects;
import java.util.Arrays;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import java.util.Iterator;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class MultifaceBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<MultifaceBlock> CODEC;
    public static final BooleanProperty WATERLOGGED;
    private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    protected static final Direction[] DIRECTIONS;
    private final Function<BlockState, VoxelShape> shapes;
    private final boolean canRotate;
    private final boolean canMirrorX;
    private final boolean canMirrorZ;
    
    @Override
    protected MapCodec<? extends MultifaceBlock> codec() {
        return MultifaceBlock.CODEC;
    }
    
    public MultifaceBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(getDefaultMultifaceState(super.stateDefinition));
        this.shapes = this.makeShapes();
        this.canRotate = Direction.Plane.HORIZONTAL.stream().allMatch(this::isFaceSupported);
        this.canMirrorX = (Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.X).filter(this::isFaceSupported).count() % 2L == 0L);
        this.canMirrorZ = (Direction.Plane.HORIZONTAL.stream().filter(Direction.Axis.Z).filter(this::isFaceSupported).count() % 2L == 0L);
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final Map<Direction, VoxelShape> map = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape = Shapes.empty();
            final Direction[] directions = MultifaceBlock.DIRECTIONS;
            int i = 0;
            for (int length = directions.length; i < length; ++i) {
                final Direction direction = directions[i];
                if (hasFace(blockState, direction)) {
                    voxelShape = Shapes.or(voxelShape, map.get(direction));
                }
            }
            return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
        }, (Property<?>[])new Property[] { MultifaceBlock.WATERLOGGED });
    }
    
    public static Set<Direction> availableFaces(final BlockState state) {
        if (!(state.getBlock() instanceof MultifaceBlock)) {
            return Set.of();
        }
        final Set<Direction> set = EnumSet.noneOf(Direction.class);
        for (final Direction direction : Direction.VALUES) {
            if (hasFace(state, direction)) {
                set.add(direction);
            }
        }
        return set;
    }
    
    public static Set<Direction> unpack(final byte packedDirections) {
        final Set<Direction> set = EnumSet.noneOf(Direction.class);
        for (final Direction direction : Direction.VALUES) {
            if ((packedDirections & (byte)(1 << direction.ordinal())) > 0) {
                set.add(direction);
            }
        }
        return set;
    }
    
    public static byte pack(final Collection<Direction> directions) {
        byte b = 0;
        for (final Direction direction : directions) {
            b |= (byte)(1 << direction.ordinal());
        }
        return b;
    }
    
    protected boolean isFaceSupported(final Direction face) {
        return true;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (this.isFaceSupported(direction)) {
                builder.add(getFaceProperty(direction));
            }
        }
        builder.add(MultifaceBlock.WATERLOGGED);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)MultifaceBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!hasAnyFace(state)) {
            return Blocks.AIR.defaultBlockState();
        }
        return (hasFace(state, direction) && !canAttachTo(level, direction, neighborPos, neighborState)) ? removeFace(state, getFaceProperty(direction)) : state;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)MultifaceBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        boolean flag = false;
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (hasFace(state, direction)) {
                if (!canAttachTo(level, pos, direction)) {
                    return false;
                }
                flag = true;
            }
        }
        return flag;
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return !useContext.getItemInHand().is(this.asItem()) || hasAnyVacantFace(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        return Arrays.stream(context.getNearestLookingDirections()).map(lookingDirection -> this.getStateForPlacement(blockState, level, clickedPos, lookingDirection)).filter(Objects::nonNull).findFirst().orElse(null);
    }
    
    public boolean isValidStateForPlacement(final BlockGetter level, final BlockState state, final BlockPos pos, final Direction direction) {
        if (this.isFaceSupported(direction) && (!state.is(this) || !hasFace(state, direction))) {
            final BlockPos blockPos = pos.relative(direction);
            return canAttachTo(level, direction, blockPos, level.getBlockState(blockPos));
        }
        return false;
    }
    
    public BlockState getStateForPlacement(final BlockState currentState, final BlockGetter level, final BlockPos pos, final Direction lookingDirection) {
        if (!this.isValidStateForPlacement(level, currentState, pos, lookingDirection)) {
            return null;
        }
        BlockState blockState;
        if (currentState.is(this)) {
            blockState = currentState;
        }
        else if (currentState.getFluidState().isSourceOfType(Fluids.WATER)) {
            blockState = ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true);
        }
        else {
            blockState = this.defaultBlockState();
        }
        return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)getFaceProperty(lookingDirection), true);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        BlockState mapDirections;
        if (!this.canRotate) {
            mapDirections = state;
        }
        else {
            Objects.requireNonNull(rotation);
            mapDirections = this.mapDirections(state, rotation::rotate);
        }
        return mapDirections;
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        if (mirror == Mirror.FRONT_BACK && !this.canMirrorX) {
            return state;
        }
        BlockState mapDirections;
        if (mirror == Mirror.LEFT_RIGHT && !this.canMirrorZ) {
            mapDirections = state;
        }
        else {
            Objects.requireNonNull(mirror);
            mapDirections = this.mapDirections(state, mirror::mirror);
        }
        return mapDirections;
    }
    
    private BlockState mapDirections(final BlockState state, final Function<Direction, Direction> directionalFunction) {
        BlockState blockState = state;
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (this.isFaceSupported(direction)) {
                blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)getFaceProperty(directionalFunction.apply(direction)), (Boolean)state.getValue((Property<V>)getFaceProperty(direction)));
            }
        }
        return blockState;
    }
    
    public static boolean hasFace(final BlockState state, final Direction direction) {
        final BooleanProperty faceProperty = getFaceProperty(direction);
        return state.getValueOrElse(faceProperty, false);
    }
    
    public static boolean canAttachTo(final BlockGetter level, final BlockPos pos, final Direction direction) {
        final BlockPos blockPos = pos.relative(direction);
        final BlockState blockState = level.getBlockState(blockPos);
        return canAttachTo(level, direction, blockPos, blockState);
    }
    
    public static boolean canAttachTo(final BlockGetter level, final Direction direction, final BlockPos pos, final BlockState state) {
        return Block.isFaceFull(state.getBlockSupportShape(level, pos), direction.getOpposite()) || Block.isFaceFull(state.getCollisionShape(level, pos), direction.getOpposite());
    }
    
    private static BlockState removeFace(final BlockState state, final BooleanProperty faceProp) {
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)faceProp, false);
        return hasAnyFace(blockState) ? blockState : Blocks.AIR.defaultBlockState();
    }
    
    public static BooleanProperty getFaceProperty(final Direction direction) {
        return MultifaceBlock.PROPERTY_BY_DIRECTION.get(direction);
    }
    
    private static BlockState getDefaultMultifaceState(final StateDefinition<Block, BlockState> stateDefinition) {
        BlockState blockState = ((StateHolder<O, BlockState>)stateDefinition.any()).setValue((Property<Comparable>)MultifaceBlock.WATERLOGGED, false);
        for (final BooleanProperty booleanProperty : MultifaceBlock.PROPERTY_BY_DIRECTION.values()) {
            blockState = ((StateHolder<O, BlockState>)blockState).trySetValue((Property<Comparable>)booleanProperty, false);
        }
        return blockState;
    }
    
    protected static boolean hasAnyFace(final BlockState state) {
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (hasFace(state, direction)) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean hasAnyVacantFace(final BlockState state) {
        for (final Direction direction : MultifaceBlock.DIRECTIONS) {
            if (!hasFace(state, direction)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(MultifaceBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION;
        DIRECTIONS = Direction.VALUES;
    }
}
