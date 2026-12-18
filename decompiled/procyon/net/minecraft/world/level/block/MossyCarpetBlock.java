// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.ScheduledTickAccess;
import java.util.function.BooleanSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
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

public class MossyCarpetBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<MossyCarpetBlock> CODEC;
    public static final BooleanProperty BASE;
    public static final EnumProperty<WallSide> NORTH;
    public static final EnumProperty<WallSide> EAST;
    public static final EnumProperty<WallSide> SOUTH;
    public static final EnumProperty<WallSide> WEST;
    public static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<MossyCarpetBlock> codec() {
        return MossyCarpetBlock.CODEC;
    }
    
    public MossyCarpetBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)MossyCarpetBlock.BASE, true)).setValue(MossyCarpetBlock.NORTH, WallSide.NONE)).setValue(MossyCarpetBlock.EAST, WallSide.NONE)).setValue(MossyCarpetBlock.SOUTH, WallSide.NONE)).setValue(MossyCarpetBlock.WEST, WallSide.NONE));
        this.shapes = this.makeShapes();
    }
    
    public Function<BlockState, VoxelShape> makeShapes() {
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.boxZ(16.0, 0.0, 10.0, 0.0, 1.0));
        final Map<Direction, VoxelShape> map2 = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape = blockState.getValue((Property<Boolean>)MossyCarpetBlock.BASE) ? map1.get(Direction.DOWN) : Shapes.empty();
            MossyCarpetBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, EnumProperty<WallSide>> entry = iterator.next();
                switch (blockState.getValue(entry.getValue())) {
                    default: {
                        continue;
                    }
                    case LOW: {
                        voxelShape = Shapes.or(voxelShape, map.get(entry.getKey()));
                        continue;
                    }
                    case TALL: {
                        voxelShape = Shapes.or(voxelShape, map1.get(entry.getKey()));
                        continue;
                    }
                }
            }
            return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
        });
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)MossyCarpetBlock.BASE) ? this.shapes.apply(this.defaultBlockState()) : Shapes.empty();
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.below());
        return state.getValue((Property<Boolean>)MossyCarpetBlock.BASE) ? (!blockState.isAir()) : (blockState.is(this) && blockState.getValue((Property<Boolean>)MossyCarpetBlock.BASE));
    }
    
    private static boolean hasFaces(final BlockState state) {
        if (state.getValue((Property<Boolean>)MossyCarpetBlock.BASE)) {
            return true;
        }
        for (final EnumProperty<WallSide> enumProperty : MossyCarpetBlock.PROPERTY_BY_DIRECTION.values()) {
            if (state.getValue(enumProperty) != WallSide.NONE) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
        return direction != Direction.UP && MultifaceBlock.canAttachTo(level, pos, direction);
    }
    
    private static BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos, boolean tip) {
        BlockState blockState = null;
        BlockState blockState2 = null;
        tip |= state.getValue((Property<Boolean>)MossyCarpetBlock.BASE);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final EnumProperty<WallSide> propertyForFace = getPropertyForFace(direction);
            WallSide wallSide = canSupportAtFace(level, pos, direction) ? (tip ? WallSide.LOW : state.getValue(propertyForFace)) : WallSide.NONE;
            if (wallSide == WallSide.LOW) {
                if (blockState == null) {
                    blockState = level.getBlockState(pos.above());
                }
                if (blockState.is(Blocks.PALE_MOSS_CARPET) && blockState.getValue(propertyForFace) != WallSide.NONE && !blockState.getValue((Property<Boolean>)MossyCarpetBlock.BASE)) {
                    wallSide = WallSide.TALL;
                }
                if (!state.getValue((Property<Boolean>)MossyCarpetBlock.BASE)) {
                    if (blockState2 == null) {
                        blockState2 = level.getBlockState(pos.below());
                    }
                    if (blockState2.is(Blocks.PALE_MOSS_CARPET) && blockState2.getValue(propertyForFace) == WallSide.NONE) {
                        wallSide = WallSide.NONE;
                    }
                }
            }
            state = ((StateHolder<O, BlockState>)state).setValue(propertyForFace, wallSide);
        }
        return state;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getUpdatedState(this.defaultBlockState(), context.getLevel(), context.getClickedPos(), true);
    }
    
    public static void placeAt(final LevelAccessor level, final BlockPos pos, final RandomSource random, @UpdateFlags final int flags) {
        final BlockState blockState = Blocks.PALE_MOSS_CARPET.defaultBlockState();
        final BlockState updatedState = getUpdatedState(blockState, level, pos, true);
        level.setBlock(pos, updatedState, flags);
        Objects.requireNonNull(random);
        final BlockState blockState2 = createTopperWithSideChance(level, pos, random::nextBoolean);
        if (!blockState2.isAir()) {
            level.setBlock(pos.above(), blockState2, flags);
            final BlockState updatedState2 = getUpdatedState(updatedState, level, pos, true);
            level.setBlock(pos, updatedState2, flags);
        }
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (!level.isClientSide()) {
            final RandomSource random2;
            final RandomSource random = random2 = level.getRandom();
            Objects.requireNonNull(random2);
            final BlockState blockState = createTopperWithSideChance(level, pos, random2::nextBoolean);
            if (!blockState.isAir()) {
                level.setBlock(pos.above(), blockState, 3);
            }
        }
    }
    
    private static BlockState createTopperWithSideChance(final BlockGetter level, final BlockPos pos, final BooleanSupplier placeSide) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        final boolean isPaleMossCarpet = blockState.is(Blocks.PALE_MOSS_CARPET);
        if ((!isPaleMossCarpet || !blockState.getValue((Property<Boolean>)MossyCarpetBlock.BASE)) && (isPaleMossCarpet || blockState.canBeReplaced())) {
            final BlockState blockState2 = ((StateHolder<O, BlockState>)Blocks.PALE_MOSS_CARPET.defaultBlockState()).setValue((Property<Comparable>)MossyCarpetBlock.BASE, false);
            BlockState updatedState = getUpdatedState(blockState2, level, pos.above(), true);
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final EnumProperty<WallSide> propertyForFace = getPropertyForFace(direction);
                if (updatedState.getValue(propertyForFace) != WallSide.NONE && !placeSide.getAsBoolean()) {
                    updatedState = ((StateHolder<O, BlockState>)updatedState).setValue(propertyForFace, WallSide.NONE);
                }
            }
            return (hasFaces(updatedState) && updatedState != blockState) ? updatedState : Blocks.AIR.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        final BlockState updatedState = getUpdatedState(state, level, pos, false);
        return hasFaces(updatedState) ? updatedState : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MossyCarpetBlock.BASE, MossyCarpetBlock.NORTH, MossyCarpetBlock.EAST, MossyCarpetBlock.SOUTH, MossyCarpetBlock.WEST);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_180 -> ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(MossyCarpetBlock.NORTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.SOUTH))).setValue(MossyCarpetBlock.EAST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.WEST))).setValue(MossyCarpetBlock.SOUTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.NORTH))).setValue(MossyCarpetBlock.WEST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.EAST));
            case COUNTERCLOCKWISE_90 -> ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(MossyCarpetBlock.NORTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.EAST))).setValue(MossyCarpetBlock.EAST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.SOUTH))).setValue(MossyCarpetBlock.SOUTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.WEST))).setValue(MossyCarpetBlock.WEST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.NORTH));
            case CLOCKWISE_90 -> ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(MossyCarpetBlock.NORTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.WEST))).setValue(MossyCarpetBlock.EAST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.NORTH))).setValue(MossyCarpetBlock.SOUTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.EAST))).setValue(MossyCarpetBlock.WEST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.SOUTH));
            default -> state;
        };
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(MossyCarpetBlock.NORTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.SOUTH))).setValue(MossyCarpetBlock.SOUTH, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.NORTH));
            case FRONT_BACK -> ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(MossyCarpetBlock.EAST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.WEST))).setValue(MossyCarpetBlock.WEST, (WallSide)state.getValue((Property<V>)MossyCarpetBlock.EAST));
            default -> super.mirror(state, mirror);
        };
    }
    
    public static EnumProperty<WallSide> getPropertyForFace(final Direction direction) {
        return MossyCarpetBlock.PROPERTY_BY_DIRECTION.get(direction);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.getValue((Property<Boolean>)MossyCarpetBlock.BASE) && !createTopperWithSideChance(level, pos, () -> true).isAir();
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockState blockState = createTopperWithSideChance(level, pos, () -> true);
        if (!blockState.isAir()) {
            level.setBlock(pos.above(), blockState, 3);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(MossyCarpetBlock::new);
        BASE = BlockStateProperties.BOTTOM;
        NORTH = BlockStateProperties.NORTH_WALL;
        EAST = BlockStateProperties.EAST_WALL;
        SOUTH = BlockStateProperties.SOUTH_WALL;
        WEST = BlockStateProperties.WEST_WALL;
        PROPERTY_BY_DIRECTION = ImmutableMap.copyOf((Map<?, ?>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, MossyCarpetBlock.NORTH, Direction.EAST, MossyCarpetBlock.EAST, Direction.SOUTH, MossyCarpetBlock.SOUTH, (K)Direction.WEST, MossyCarpetBlock.WEST)));
    }
}
