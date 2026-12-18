// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.Collector;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class VineBlock extends Block
{
    public static final MapCodec<VineBlock> CODEC;
    public static final BooleanProperty UP;
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<VineBlock> codec() {
        return VineBlock.CODEC;
    }
    
    public VineBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)VineBlock.UP, false)).setValue((Property<Comparable>)VineBlock.NORTH, false)).setValue((Property<Comparable>)VineBlock.EAST, false)).setValue((Property<Comparable>)VineBlock.SOUTH, false)).setValue((Property<Comparable>)VineBlock.WEST, false));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final Map<Direction, VoxelShape> map = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape = Shapes.empty();
            VineBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, BooleanProperty> entry = iterator.next();
                if (blockState.getValue((Property<Boolean>)entry.getValue())) {
                    voxelShape = Shapes.or(voxelShape, map.get(entry.getKey()));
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
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return this.hasFaces(this.getUpdatedState(state, level, pos));
    }
    
    private boolean hasFaces(final BlockState state) {
        return this.countFaces(state) > 0;
    }
    
    private int countFaces(final BlockState state) {
        int i = 0;
        for (final BooleanProperty booleanProperty : VineBlock.PROPERTY_BY_DIRECTION.values()) {
            if (state.getValue((Property<Boolean>)booleanProperty)) {
                ++i;
            }
        }
        return i;
    }
    
    private boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        }
        final BlockPos blockPos = pos.relative(direction);
        if (isAcceptableNeighbour(level, blockPos, direction)) {
            return true;
        }
        if (direction.getAxis() == Direction.Axis.Y) {
            return false;
        }
        final BlockState blockState = level.getBlockState(pos.above());
        return blockState.is(this) && blockState.getValue((Property<Boolean>)VineBlock.PROPERTY_BY_DIRECTION.get(direction));
    }
    
    public static boolean isAcceptableNeighbour(final BlockGetter level, final BlockPos neighborPos, final Direction attachedFace) {
        return MultifaceBlock.canAttachTo(level, attachedFace, neighborPos, level.getBlockState(neighborPos));
    }
    
    private BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        if (state.getValue((Property<Boolean>)VineBlock.UP)) {
            state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.UP, isAcceptableNeighbour(level, blockPos, Direction.DOWN));
        }
        BlockState blockState = null;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BooleanProperty propertyForFace = getPropertyForFace(direction);
            if (state.getValue((Property<Boolean>)propertyForFace)) {
                boolean canSupportAtFace = this.canSupportAtFace(level, pos, direction);
                if (!canSupportAtFace) {
                    if (blockState == null) {
                        blockState = level.getBlockState(blockPos);
                    }
                    canSupportAtFace = (blockState.is(this) && blockState.getValue((Property<Boolean>)propertyForFace));
                }
                state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)propertyForFace, canSupportAtFace);
            }
        }
        return state;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.DOWN) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        final BlockState updatedState = this.getUpdatedState(state, level, pos);
        return this.hasFaces(updatedState) ? updatedState : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getGameRules().get(GameRules.SPREAD_VINES) && random.nextFloat() < level.spigotConfig.vineModifier / 400.0f) {
            final Direction random2 = Direction.getRandom(random);
            final BlockPos blockPos = pos.above();
            if (random2.getAxis().isHorizontal() && !state.getValue((Property<Boolean>)getPropertyForFace(random2))) {
                if (this.canSpread(level, pos)) {
                    final BlockPos blockPos2 = pos.relative(random2);
                    final BlockState blockState = level.getBlockState(blockPos2);
                    if (blockState.isAir()) {
                        final Direction clockWise = random2.getClockWise();
                        final Direction counterClockWise = random2.getCounterClockWise();
                        final boolean value = state.getValue((Property<Boolean>)getPropertyForFace(clockWise));
                        final boolean value2 = state.getValue((Property<Boolean>)getPropertyForFace(counterClockWise));
                        final BlockPos blockPos3 = blockPos2.relative(clockWise);
                        final BlockPos blockPos4 = blockPos2.relative(counterClockWise);
                        final BlockPos source = pos;
                        if (value && isAcceptableNeighbour(level, blockPos3, clockWise)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos2, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)getPropertyForFace(clockWise), true), 2);
                        }
                        else if (value2 && isAcceptableNeighbour(level, blockPos4, counterClockWise)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos2, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)getPropertyForFace(counterClockWise), true), 2);
                        }
                        else {
                            final Direction opposite = random2.getOpposite();
                            if (value && level.isEmptyBlock(blockPos3) && isAcceptableNeighbour(level, pos.relative(clockWise), opposite)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos3, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)getPropertyForFace(opposite), true), 2);
                            }
                            else if (value2 && level.isEmptyBlock(blockPos4) && isAcceptableNeighbour(level, pos.relative(counterClockWise), opposite)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos4, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)getPropertyForFace(opposite), true), 2);
                            }
                            else if (random.nextFloat() < 0.05 && isAcceptableNeighbour(level, blockPos2.above(), Direction.UP)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos2, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)VineBlock.UP, true), 2);
                            }
                        }
                    }
                    else if (isAcceptableNeighbour(level, blockPos2, random2)) {
                        CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)getPropertyForFace(random2), true), 2);
                    }
                }
            }
            else {
                if (random2 == Direction.UP && pos.getY() < level.getMaxY()) {
                    if (this.canSupportAtFace(level, pos, random2)) {
                        CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.UP, true), 2);
                        return;
                    }
                    if (level.isEmptyBlock(blockPos)) {
                        if (!this.canSpread(level, pos)) {
                            return;
                        }
                        BlockState blockState2 = state;
                        for (final Direction clockWise : Direction.Plane.HORIZONTAL) {
                            if (random.nextBoolean() || !isAcceptableNeighbour(level, blockPos.relative(clockWise), clockWise)) {
                                blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)getPropertyForFace(clockWise), false);
                            }
                        }
                        if (this.hasHorizontalConnection(blockState2)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, blockState2, 2);
                        }
                        return;
                    }
                }
                if (pos.getY() > level.getMinY()) {
                    final BlockPos blockPos2 = pos.below();
                    final BlockState blockState = level.getBlockState(blockPos2);
                    if (blockState.isAir() || blockState.is(this)) {
                        final BlockState blockState3 = blockState.isAir() ? this.defaultBlockState() : blockState;
                        final BlockState blockState4 = this.copyRandomFaces(state, blockState3, random);
                        if (blockState3 != blockState4 && this.hasHorizontalConnection(blockState4)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos2, blockState4, 2);
                        }
                    }
                }
            }
        }
    }
    
    private BlockState copyRandomFaces(final BlockState sourceState, BlockState spreadState, final RandomSource random) {
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                final BooleanProperty propertyForFace = getPropertyForFace(direction);
                if (!sourceState.getValue((Property<Boolean>)propertyForFace)) {
                    continue;
                }
                spreadState = ((StateHolder<O, BlockState>)spreadState).setValue((Property<Comparable>)propertyForFace, true);
            }
        }
        return spreadState;
    }
    
    private boolean hasHorizontalConnection(final BlockState state) {
        return state.getValue((Property<Boolean>)VineBlock.NORTH) || state.getValue((Property<Boolean>)VineBlock.EAST) || state.getValue((Property<Boolean>)VineBlock.SOUTH) || state.getValue((Property<Boolean>)VineBlock.WEST);
    }
    
    private boolean canSpread(final BlockGetter level, final BlockPos pos) {
        final ChunkSource chunkCache = ((Level)level).getChunkSource();
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final int chunkX = x >> 4;
        final int chunkZ = z >> 4;
        final int startX = x - 4;
        final int startY = y - 1;
        final int startZ = z - 4;
        final int endX = x + 4;
        final int endY = y + 1;
        final int endZ = z + 4;
        int i = 5;
        for (int offsetZ = 0; offsetZ <= endZ - startZ; ++offsetZ) {
            final int zPos = startZ + offsetZ;
            for (int offsetX = 0; offsetX <= endX - startX; ++offsetX) {
                final int xPos = startX + offsetX;
                final LevelChunk chunk = (LevelChunk)chunkCache.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
                for (int offsetY = 0; offsetY <= endY - startY; ++offsetY) {
                    if (chunk.getBlockStateFinal(xPos, startY + offsetY, zPos).is(this) && --i <= 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        final BlockState blockState = useContext.getLevel().getBlockState(useContext.getClickedPos());
        return blockState.is(this) ? (this.countFaces(blockState) < VineBlock.PROPERTY_BY_DIRECTION.size()) : super.canBeReplaced(state, useContext);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        final boolean isBlock = blockState.is(this);
        final BlockState blockState2 = isBlock ? blockState : this.defaultBlockState();
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction != Direction.DOWN) {
                final BooleanProperty propertyForFace = getPropertyForFace(direction);
                final boolean flag = isBlock && blockState.getValue((Property<Boolean>)propertyForFace);
                if (!flag && this.canSupportAtFace(context.getLevel(), context.getClickedPos(), direction)) {
                    return ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)propertyForFace, true);
                }
            }
        }
        return isBlock ? blockState2 : null;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VineBlock.UP, VineBlock.NORTH, VineBlock.EAST, VineBlock.SOUTH, VineBlock.WEST);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotate) {
        switch (rotate) {
            case CLOCKWISE_180: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.NORTH, (Boolean)state.getValue((Property<V>)VineBlock.SOUTH))).setValue((Property<Comparable>)VineBlock.EAST, (Boolean)state.getValue((Property<V>)VineBlock.WEST))).setValue((Property<Comparable>)VineBlock.SOUTH, (Boolean)state.getValue((Property<V>)VineBlock.NORTH))).setValue((Property<Comparable>)VineBlock.WEST, (Boolean)state.getValue((Property<V>)VineBlock.EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.NORTH, (Boolean)state.getValue((Property<V>)VineBlock.EAST))).setValue((Property<Comparable>)VineBlock.EAST, (Boolean)state.getValue((Property<V>)VineBlock.SOUTH))).setValue((Property<Comparable>)VineBlock.SOUTH, (Boolean)state.getValue((Property<V>)VineBlock.WEST))).setValue((Property<Comparable>)VineBlock.WEST, (Boolean)state.getValue((Property<V>)VineBlock.NORTH));
            }
            case CLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.NORTH, (Boolean)state.getValue((Property<V>)VineBlock.WEST))).setValue((Property<Comparable>)VineBlock.EAST, (Boolean)state.getValue((Property<V>)VineBlock.NORTH))).setValue((Property<Comparable>)VineBlock.SOUTH, (Boolean)state.getValue((Property<V>)VineBlock.EAST))).setValue((Property<Comparable>)VineBlock.WEST, (Boolean)state.getValue((Property<V>)VineBlock.SOUTH));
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
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.NORTH, (Boolean)state.getValue((Property<V>)VineBlock.SOUTH))).setValue((Property<Comparable>)VineBlock.SOUTH, (Boolean)state.getValue((Property<V>)VineBlock.NORTH));
            }
            case FRONT_BACK: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)VineBlock.EAST, (Boolean)state.getValue((Property<V>)VineBlock.WEST))).setValue((Property<Comparable>)VineBlock.WEST, (Boolean)state.getValue((Property<V>)VineBlock.EAST));
            }
            default: {
                return super.mirror(state, mirror);
            }
        }
    }
    
    public static BooleanProperty getPropertyForFace(final Direction face) {
        return VineBlock.PROPERTY_BY_DIRECTION.get(face);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(VineBlock::new);
        UP = PipeBlock.UP;
        NORTH = PipeBlock.NORTH;
        EAST = PipeBlock.EAST;
        SOUTH = PipeBlock.SOUTH;
        WEST = PipeBlock.WEST;
        PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(entry -> entry.getKey() != Direction.DOWN).collect((Collector<? super Object, ?, Map<Direction, BooleanProperty>>)Util.toMap());
    }
}
