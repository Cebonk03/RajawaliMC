/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.jspecify.annotations.Nullable;

public class VineBlock
extends Block {
    public static final MapCodec<VineBlock> CODEC = VineBlock.simpleCodec(VineBlock::new);
    public static final BooleanProperty UP = PipeBlock.UP;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(entry -> entry.getKey() != Direction.DOWN).collect(Util.toMap());
    private final Function<BlockState, VoxelShape> shapes;
    private static transient /* synthetic */ String PmArMaKihy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MapCodec<VineBlock> codec() {
        return CODEC;
    }

    public VineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any().setValue(UP, false)).setValue(NORTH, false)).setValue(EAST, false)).setValue(SOUTH, false)).setValue(WEST, false));
        this.shapes = this.makeShapes();
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        Map<Direction, VoxelShape> map = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape = Shapes.empty();
            for (Map.Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                if (!((Boolean)blockState.getValue(entry.getValue())).booleanValue()) continue;
                voxelShape = Shapes.or(voxelShape, (VoxelShape)map.get(entry.getKey()));
            }
            return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
        });
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return this.hasFaces(this.getUpdatedState(state, level, pos));
    }

    private boolean hasFaces(BlockState state) {
        return this.countFaces(state) > 0;
    }

    private int countFaces(BlockState state) {
        int i = 0;
        for (BooleanProperty booleanProperty : PROPERTY_BY_DIRECTION.values()) {
            if (!state.getValue(booleanProperty).booleanValue()) continue;
            ++i;
        }
        return i;
    }

    private boolean canSupportAtFace(BlockGetter level, BlockPos pos, Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        }
        BlockPos blockPos = pos.relative(direction);
        if (VineBlock.isAcceptableNeighbour(level, blockPos, direction)) {
            return true;
        }
        if (direction.getAxis() == Direction.Axis.Y) {
            return false;
        }
        BlockState blockState = level.getBlockState(pos.above());
        return blockState.is(this) && (Boolean)blockState.getValue(PROPERTY_BY_DIRECTION.get(direction)) != false;
    }

    public static boolean isAcceptableNeighbour(BlockGetter level, BlockPos neighborPos, Direction attachedFace) {
        return MultifaceBlock.canAttachTo(level, attachedFace, neighborPos, level.getBlockState(neighborPos));
    }

    private BlockState getUpdatedState(BlockState state, BlockGetter level, BlockPos pos) {
        BlockPos blockPos = pos.above();
        if (state.getValue(UP).booleanValue()) {
            state = (BlockState)state.setValue(UP, VineBlock.isAcceptableNeighbour(level, blockPos, Direction.DOWN));
        }
        BlockBehaviour.BlockStateBase blockState = null;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty propertyForFace = VineBlock.getPropertyForFace(direction);
            if (!state.getValue(propertyForFace).booleanValue()) continue;
            boolean canSupportAtFace = this.canSupportAtFace(level, pos, direction);
            if (!canSupportAtFace) {
                if (blockState == null) {
                    blockState = level.getBlockState(blockPos);
                }
                canSupportAtFace = blockState.is(this) && blockState.getValue(propertyForFace) != false;
            }
            state = (BlockState)state.setValue(propertyForFace, canSupportAtFace);
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        BlockState updatedState = this.getUpdatedState(state, level, pos);
        return !this.hasFaces(updatedState) ? Blocks.AIR.defaultBlockState() : updatedState;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getGameRules().get(GameRules.SPREAD_VINES).booleanValue() && random.nextFloat() < (float)level.spigotConfig.vineModifier / 400.0f) {
            Direction random1 = Direction.getRandom(random);
            BlockPos blockPos = pos.above();
            if (random1.getAxis().isHorizontal() && !state.getValue(VineBlock.getPropertyForFace(random1)).booleanValue()) {
                if (this.canSpread(level, pos)) {
                    BlockPos blockPos1 = pos.relative(random1);
                    BlockState blockState = level.getBlockState(blockPos1);
                    if (blockState.isAir()) {
                        Direction clockWise = random1.getClockWise();
                        Direction counterClockWise = random1.getCounterClockWise();
                        boolean value = state.getValue(VineBlock.getPropertyForFace(clockWise));
                        boolean value1 = state.getValue(VineBlock.getPropertyForFace(counterClockWise));
                        BlockPos blockPos2 = blockPos1.relative(clockWise);
                        BlockPos blockPos3 = blockPos1.relative(counterClockWise);
                        BlockPos source = pos;
                        if (value && VineBlock.isAcceptableNeighbour(level, blockPos2, clockWise)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, (BlockState)this.defaultBlockState().setValue(VineBlock.getPropertyForFace(clockWise), true), 2);
                        } else if (value1 && VineBlock.isAcceptableNeighbour(level, blockPos3, counterClockWise)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, (BlockState)this.defaultBlockState().setValue(VineBlock.getPropertyForFace(counterClockWise), true), 2);
                        } else {
                            Direction opposite = random1.getOpposite();
                            if (value && level.isEmptyBlock(blockPos2) && VineBlock.isAcceptableNeighbour(level, pos.relative(clockWise), opposite)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos2, (BlockState)this.defaultBlockState().setValue(VineBlock.getPropertyForFace(opposite), true), 2);
                            } else if (value1 && level.isEmptyBlock(blockPos3) && VineBlock.isAcceptableNeighbour(level, pos.relative(counterClockWise), opposite)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos3, (BlockState)this.defaultBlockState().setValue(VineBlock.getPropertyForFace(opposite), true), 2);
                            } else if ((double)random.nextFloat() < 0.05 && VineBlock.isAcceptableNeighbour(level, blockPos1.above(), Direction.UP)) {
                                CraftEventFactory.handleBlockSpreadEvent(level, source, blockPos1, (BlockState)this.defaultBlockState().setValue(UP, true), 2);
                            }
                        }
                    } else if (VineBlock.isAcceptableNeighbour(level, blockPos1, random1)) {
                        CraftEventFactory.handleBlockGrowEvent(level, pos, (BlockState)state.setValue(VineBlock.getPropertyForFace(random1), true), 2);
                    }
                }
            } else {
                BlockState blockState3;
                BlockState blockState2;
                BlockPos blockPos1;
                BlockState blockState;
                if (random1 == Direction.UP && pos.getY() < level.getMaxY()) {
                    if (this.canSupportAtFace(level, pos, random1)) {
                        CraftEventFactory.handleBlockGrowEvent(level, pos, (BlockState)state.setValue(UP, true), 2);
                        return;
                    }
                    if (level.isEmptyBlock(blockPos)) {
                        if (!this.canSpread(level, pos)) {
                            return;
                        }
                        BlockState blockState1 = state;
                        for (Direction clockWise : Direction.Plane.HORIZONTAL) {
                            if (!random.nextBoolean() && VineBlock.isAcceptableNeighbour(level, blockPos.relative(clockWise), clockWise)) continue;
                            blockState1 = (BlockState)blockState1.setValue(VineBlock.getPropertyForFace(clockWise), false);
                        }
                        if (this.hasHorizontalConnection(blockState1)) {
                            CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, blockState1, 2);
                        }
                        return;
                    }
                }
                if (pos.getY() > level.getMinY() && ((blockState = level.getBlockState(blockPos1 = pos.below())).isAir() || blockState.is(this)) && (blockState2 = blockState.isAir() ? this.defaultBlockState() : blockState) != (blockState3 = this.copyRandomFaces(state, blockState2, random)) && this.hasHorizontalConnection(blockState3)) {
                    CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos1, blockState3, 2);
                }
            }
        }
    }

    private BlockState copyRandomFaces(BlockState sourceState, BlockState spreadState, RandomSource random) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty propertyForFace;
            if (!random.nextBoolean() || !sourceState.getValue(propertyForFace = VineBlock.getPropertyForFace(direction)).booleanValue()) continue;
            spreadState = (BlockState)spreadState.setValue(propertyForFace, true);
        }
        return spreadState;
    }

    private boolean hasHorizontalConnection(BlockState state) {
        return state.getValue(NORTH) != false || state.getValue(EAST) != false || state.getValue(SOUTH) != false || state.getValue(WEST) != false;
    }

    private boolean canSpread(BlockGetter level, BlockPos pos) {
        ChunkSource chunkCache = ((Level)level).getChunkSource();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        int startX = x - 4;
        int startY = y - 1;
        int startZ = z - 4;
        int endX = x + 4;
        int endY = y + 1;
        int endZ = z + 4;
        int i = 5;
        for (int offsetZ = 0; offsetZ <= endZ - startZ; ++offsetZ) {
            int zPos = startZ + offsetZ;
            for (int offsetX = 0; offsetX <= endX - startX; ++offsetX) {
                int xPos = startX + offsetX;
                LevelChunk chunk = (LevelChunk)chunkCache.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
                for (int offsetY = 0; offsetY <= endY - startY; ++offsetY) {
                    if (!chunk.getBlockStateFinal(xPos, startY + offsetY, zPos).is(this) || --i > 0) continue;
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        BlockState blockState = useContext.getLevel().getBlockState(useContext.getClickedPos());
        return blockState.is(this) ? this.countFaces(blockState) < PROPERTY_BY_DIRECTION.size() : super.canBeReplaced(state, useContext);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        boolean isBlock = blockState.is(this);
        BlockState blockState1 = isBlock ? blockState : this.defaultBlockState();
        for (Direction direction : context.getNearestLookingDirections()) {
            boolean flag;
            if (direction == Direction.DOWN) continue;
            BooleanProperty propertyForFace = VineBlock.getPropertyForFace(direction);
            boolean bl = flag = isBlock && blockState.getValue(propertyForFace) != false;
            if (flag || !this.canSupportAtFace(context.getLevel(), context.getClickedPos(), direction)) continue;
            return (BlockState)blockState1.setValue(propertyForFace, true);
        }
        return isBlock ? blockState1 : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotate) {
        switch (rotate) {
            case CLOCKWISE_180: {
                return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, state.getValue(SOUTH))).setValue(EAST, state.getValue(WEST))).setValue(SOUTH, state.getValue(NORTH))).setValue(WEST, state.getValue(EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, state.getValue(EAST))).setValue(EAST, state.getValue(SOUTH))).setValue(SOUTH, state.getValue(WEST))).setValue(WEST, state.getValue(NORTH));
            }
            case CLOCKWISE_90: {
                return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, state.getValue(WEST))).setValue(EAST, state.getValue(NORTH))).setValue(SOUTH, state.getValue(EAST))).setValue(WEST, state.getValue(SOUTH));
            }
        }
        return state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT: {
                return (BlockState)((BlockState)state.setValue(NORTH, state.getValue(SOUTH))).setValue(SOUTH, state.getValue(NORTH));
            }
            case FRONT_BACK: {
                return (BlockState)((BlockState)state.setValue(EAST, state.getValue(WEST))).setValue(WEST, state.getValue(EAST));
            }
        }
        return super.mirror(state, mirror);
    }

    public static BooleanProperty getPropertyForFace(Direction face) {
        return PROPERTY_BY_DIRECTION.get(face);
    }
}

