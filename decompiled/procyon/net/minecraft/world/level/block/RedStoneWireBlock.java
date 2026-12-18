// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Util;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.ExperimentalRedstoneWireEvaluator;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.redstone.DefaultRedstoneWireEvaluator;
import net.minecraft.world.level.block.state.BlockBehaviour;
import io.papermc.paper.redstone.RedstoneWireTurbo;
import net.minecraft.world.level.redstone.RedstoneWireEvaluator;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class RedStoneWireBlock extends Block
{
    public static final MapCodec<RedStoneWireBlock> CODEC;
    public static final EnumProperty<RedstoneSide> NORTH;
    public static final EnumProperty<RedstoneSide> EAST;
    public static final EnumProperty<RedstoneSide> SOUTH;
    public static final EnumProperty<RedstoneSide> WEST;
    public static final IntegerProperty POWER;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION;
    private static final int[] COLORS;
    private static final float PARTICLE_DENSITY = 0.2f;
    private final Function<BlockState, VoxelShape> shapes;
    private final BlockState crossState;
    private final RedstoneWireEvaluator evaluator;
    public boolean shouldSignal;
    public final ThreadLocal<Boolean> shouldSignalTL;
    RedstoneWireTurbo turbo;
    
    public MapCodec<RedStoneWireBlock> codec() {
        return RedStoneWireBlock.CODEC;
    }
    
    public RedStoneWireBlock(final Properties properties) {
        super(properties);
        this.evaluator = new DefaultRedstoneWireEvaluator(this);
        this.shouldSignal = true;
        this.shouldSignalTL = ThreadLocal.withInitial(() -> true);
        this.turbo = new RedstoneWireTurbo(this);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(RedStoneWireBlock.NORTH, RedstoneSide.NONE)).setValue(RedStoneWireBlock.EAST, RedstoneSide.NONE)).setValue(RedStoneWireBlock.SOUTH, RedstoneSide.NONE)).setValue(RedStoneWireBlock.WEST, RedstoneSide.NONE)).setValue((Property<Comparable>)RedStoneWireBlock.POWER, 0));
        this.shapes = this.makeShapes();
        this.crossState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE)).setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE)).setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE)).setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE);
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final int i = 1;
        final int i2 = 10;
        final VoxelShape voxelShape = Block.column(10.0, 0.0, 1.0);
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.boxZ(10.0, 0.0, 1.0, 0.0, 8.0));
        final Map<Direction, VoxelShape> map2 = Shapes.rotateHorizontal(Block.boxZ(10.0, 16.0, 0.0, 1.0));
        return this.getShapeForEachState(blockState -> {
            VoxelShape voxelShape2 = voxelShape;
            RedStoneWireBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, EnumProperty<RedstoneSide>> entry = iterator.next();
                switch (blockState.getValue(entry.getValue())) {
                    default: {
                        throw new MatchException(null, null);
                    }
                    case UP: {
                        Shapes.or(voxelShape2, map.get(entry.getKey()), map1.get(entry.getKey()));
                        break;
                    }
                    case SIDE: {
                        Shapes.or(voxelShape2, map.get(entry.getKey()));
                        break;
                    }
                    case NONE: {
                        break;
                    }
                }
                final VoxelShape voxelShape3;
                voxelShape2 = voxelShape3;
            }
            return voxelShape2;
        }, (Property<?>[])new Property[] { RedStoneWireBlock.POWER });
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.getConnectionState(context.getLevel(), this.crossState, context.getClickedPos());
    }
    
    private BlockState getConnectionState(final BlockGetter level, BlockState state, final BlockPos pos) {
        final boolean isDot = isDot(state);
        state = this.getMissingConnections(level, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)RedStoneWireBlock.POWER, (Integer)state.getValue((Property<V>)RedStoneWireBlock.POWER)), pos);
        if (isDot && isDot(state)) {
            return state;
        }
        final boolean isConnected = state.getValue(RedStoneWireBlock.NORTH).isConnected();
        final boolean isConnected2 = state.getValue(RedStoneWireBlock.SOUTH).isConnected();
        final boolean isConnected3 = state.getValue(RedStoneWireBlock.EAST).isConnected();
        final boolean isConnected4 = state.getValue(RedStoneWireBlock.WEST).isConnected();
        final boolean flag = !isConnected && !isConnected2;
        final boolean flag2 = !isConnected3 && !isConnected4;
        if (!isConnected4 && flag) {
            state = ((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE);
        }
        if (!isConnected3 && flag) {
            state = ((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE);
        }
        if (!isConnected && flag2) {
            state = ((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE);
        }
        if (!isConnected2 && flag2) {
            state = ((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE);
        }
        return state;
    }
    
    private BlockState getMissingConnections(final BlockGetter level, BlockState state, final BlockPos pos) {
        final boolean flag = !level.getBlockState(pos.above()).isRedstoneConductor(level, pos);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (!state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction)).isConnected()) {
                final RedstoneSide connectingSide = this.getConnectingSide(level, pos, direction, flag);
                state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction), connectingSide);
            }
        }
        return state;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.DOWN) {
            return this.canSurviveOn(level, neighborPos, neighborState) ? state : Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.UP) {
            return this.getConnectionState(level, state, pos);
        }
        final RedstoneSide connectingSide = this.getConnectingSide(level, pos, direction);
        return (connectingSide.isConnected() == state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction)).isConnected() && !isCross(state)) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction), connectingSide) : this.getConnectionState(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.crossState).setValue((Property<Comparable>)RedStoneWireBlock.POWER, (Integer)state.getValue((Property<V>)RedStoneWireBlock.POWER))).setValue((Property<Comparable>)RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction), connectingSide), pos);
    }
    
    private static boolean isCross(final BlockState state) {
        return state.getValue(RedStoneWireBlock.NORTH).isConnected() && state.getValue(RedStoneWireBlock.SOUTH).isConnected() && state.getValue(RedStoneWireBlock.EAST).isConnected() && state.getValue(RedStoneWireBlock.WEST).isConnected();
    }
    
    private static boolean isDot(final BlockState state) {
        return !state.getValue(RedStoneWireBlock.NORTH).isConnected() && !state.getValue(RedStoneWireBlock.SOUTH).isConnected() && !state.getValue(RedStoneWireBlock.EAST).isConnected() && !state.getValue(RedStoneWireBlock.WEST).isConnected();
    }
    
    @Override
    protected void updateIndirectNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos, @UpdateFlags final int flags, final int recursionLeft) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final RedstoneSide redstoneSide = state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneSide != RedstoneSide.NONE && !level.getBlockState(mutableBlockPos.setWithOffset(pos, direction)).is(this)) {
                mutableBlockPos.move(Direction.DOWN);
                final BlockState blockState = level.getBlockState(mutableBlockPos);
                if (blockState.is(this)) {
                    final BlockPos blockPos = mutableBlockPos.relative(direction.getOpposite());
                    level.neighborShapeChanged(direction.getOpposite(), mutableBlockPos, blockPos, level.getBlockState(blockPos), flags, recursionLeft);
                }
                mutableBlockPos.setWithOffset(pos, direction).move(Direction.UP);
                final BlockState blockState2 = level.getBlockState(mutableBlockPos);
                if (!blockState2.is(this)) {
                    continue;
                }
                final BlockPos blockPos2 = mutableBlockPos.relative(direction.getOpposite());
                level.neighborShapeChanged(direction.getOpposite(), mutableBlockPos, blockPos2, level.getBlockState(blockPos2), flags, recursionLeft);
            }
        }
    }
    
    private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction face) {
        return this.getConnectingSide(level, pos, face, !level.getBlockState(pos.above()).isRedstoneConductor(level, pos));
    }
    
    private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction direction, final boolean nonNormalCubeAbove) {
        final BlockPos blockPos = pos.relative(direction);
        final BlockState blockState = level.getBlockState(blockPos);
        if (nonNormalCubeAbove) {
            final boolean flag = blockState.getBlock() instanceof TrapDoorBlock || this.canSurviveOn(level, blockPos, blockState);
            if (flag && shouldConnectTo(level.getBlockState(blockPos.above()))) {
                if (blockState.isFaceSturdy(level, blockPos, direction.getOpposite())) {
                    return RedstoneSide.UP;
                }
                return RedstoneSide.SIDE;
            }
        }
        return (!shouldConnectTo(blockState, direction) && (blockState.isRedstoneConductor(level, blockPos) || !shouldConnectTo(level.getBlockState(blockPos.below())))) ? RedstoneSide.NONE : RedstoneSide.SIDE;
    }
    
    public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return this.canSurviveOn(level, blockPos, blockState);
    }
    
    private boolean canSurviveOn(final BlockGetter level, final BlockPos pos, final BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP) || state.is(Blocks.HOPPER);
    }
    
    private void updateSurroundingRedstone(final Level worldIn, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean blockAdded) {
        if (worldIn.paperConfig().misc.redstoneImplementation == WorldConfiguration.Misc.RedstoneImplementation.EIGENCRAFT) {
            BlockPos source = null;
            if (orientation != null) {
                source = pos.relative(orientation.getFront().getOpposite());
            }
            if (UniverseConfig.enableParallelWorldTicking) {
                worldIn.turbo.updateSurroundingRedstone(worldIn, pos, state, source);
            }
            else {
                this.turbo.updateSurroundingRedstone(worldIn, pos, state, source);
            }
            return;
        }
        this.updatePowerStrength(worldIn, pos, state, orientation, blockAdded);
    }
    
    public BlockState calculateCurrentChanges(final Level level, final BlockPos pos, BlockState state) {
        final int oldPower = state.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        int newPower = ((DefaultRedstoneWireEvaluator)this.evaluator).calculateTargetStrength(level, pos);
        if (oldPower != newPower) {
            final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, pos), oldPower, newPower);
            level.getCraftServer().getPluginManager().callEvent(event);
            newPower = event.getNewCurrent();
            if (level.getBlockState(pos) == state) {
                state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneWireBlock.POWER, newPower);
                if (level.setBlock(pos, state, 18)) {
                    if (UniverseConfig.enableParallelWorldTicking) {
                        level.turbo.updateNeighborShapes(level, pos, state);
                    }
                    else {
                        this.turbo.updateNeighborShapes(level, pos, state);
                    }
                }
            }
        }
        return state;
    }
    
    private void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean updateShape) {
        if (useExperimentalEvaluator(level)) {
            new ExperimentalRedstoneWireEvaluator(this).updatePowerStrength(level, pos, state, orientation, updateShape);
        }
        else {
            this.evaluator.updatePowerStrength(level, pos, state, orientation, updateShape);
        }
    }
    
    public int getBlockSignal(final Level level, final BlockPos pos) {
        if (UniverseConfig.enableParallelWorldTicking) {
            this.shouldSignalTL.set(false);
        }
        else {
            this.shouldSignal = false;
        }
        final int bestNeighborSignal = level.getBestNeighborSignal(pos);
        if (UniverseConfig.enableParallelWorldTicking) {
            this.shouldSignalTL.set(true);
        }
        else {
            this.shouldSignal = true;
        }
        return bestNeighborSignal;
    }
    
    private void checkCornerChangeAt(final Level level, final BlockPos pos) {
        if (level.getBlockState(pos).is(this)) {
            level.updateNeighborsAt(pos, this);
            for (final Direction direction : Direction.VALUES) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock()) && !level.isClientSide()) {
            if (level.paperConfig().misc.redstoneImplementation == WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                level.getWireHandler().onWireAdded(pos, state);
            }
            else {
                this.updateSurroundingRedstone(level, pos, state, null, true);
            }
            for (final Direction direction : Direction.Plane.VERTICAL) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
            this.updateNeighborsOfNeighboringWires(level, pos);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            for (final Direction direction : Direction.VALUES) {
                level.updateNeighborsAt(pos.relative(direction), this);
            }
            if (level.paperConfig().misc.redstoneImplementation == WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                level.getWireHandler().onWireRemoved(pos, state);
            }
            else {
                this.updateSurroundingRedstone(level, pos, state, null, false);
            }
            this.updateNeighborsOfNeighboringWires(level, pos);
        }
    }
    
    private void updateNeighborsOfNeighboringWires(final Level level, final BlockPos pos) {
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            this.checkCornerChangeAt(level, pos.relative(direction));
        }
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = pos.relative(direction);
            if (level.getBlockState(blockPos).isRedstoneConductor(level, blockPos)) {
                this.checkCornerChangeAt(level, blockPos.above());
            }
            else {
                this.checkCornerChangeAt(level, blockPos.below());
            }
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            if (level.paperConfig().misc.redstoneImplementation == WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                level.getWireHandler().onWireUpdated(pos, state, orientation);
            }
            else if (neighborBlock != this || !useExperimentalEvaluator(level)) {
                if (state.canSurvive(level, pos)) {
                    this.updateSurroundingRedstone(level, pos, state, orientation, false);
                }
                else {
                    Block.dropResources(state, level, pos);
                    level.removeBlock(pos, false);
                }
            }
        }
    }
    
    private static boolean useExperimentalEvaluator(final Level level) {
        return level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS);
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (UniverseConfig.enableParallelWorldTicking ? (!this.shouldSignalTL.get()) : (!this.shouldSignal)) ? 0 : state.getSignal(level, pos, side);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        if (UniverseConfig.enableParallelWorldTicking) {
            if (!this.shouldSignalTL.get()) {
                return 0;
            }
        }
        else if (!this.shouldSignal) {
            return 0;
        }
        if (side != Direction.DOWN) {
            final int powerValue = state.getValue((Property<Integer>)RedStoneWireBlock.POWER);
            if (powerValue == 0) {
                return 0;
            }
            return (side != Direction.UP && !this.getConnectionState(level, state, pos).getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite())).isConnected()) ? 0 : powerValue;
        }
        return 0;
    }
    
    protected static boolean shouldConnectTo(final BlockState state) {
        return shouldConnectTo(state, null);
    }
    
    protected static boolean shouldConnectTo(final BlockState state, final Direction direction) {
        if (state.is(Blocks.REDSTONE_WIRE)) {
            return true;
        }
        if (state.is(Blocks.REPEATER)) {
            final Direction direction2 = state.getValue(HorizontalDirectionalBlock.FACING);
            return direction2 == direction || direction2.getOpposite() == direction;
        }
        return state.is(Blocks.OBSERVER) ? (direction == state.getValue(DirectionalBlock.FACING)) : (state.isSignalSource() && direction != null);
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return UniverseConfig.enableParallelWorldTicking ? this.shouldSignalTL.get() : this.shouldSignal;
    }
    
    public static int getColorForPower(final int power) {
        return RedStoneWireBlock.COLORS[power];
    }
    
    private static void spawnParticlesAlongLine(final Level level, final RandomSource random, final BlockPos pos, final int color, final Direction direction, final Direction perpendicularDirection, final float start, final float end) {
        final float f = end - start;
        if (random.nextFloat() < 0.2f * f) {
            final float f2 = 0.4375f;
            final float f3 = start + f * random.nextFloat();
            final double d = 0.5 + 0.4375f * direction.getStepX() + f3 * perpendicularDirection.getStepX();
            final double d2 = 0.5 + 0.4375f * direction.getStepY() + f3 * perpendicularDirection.getStepY();
            final double d3 = 0.5 + 0.4375f * direction.getStepZ() + f3 * perpendicularDirection.getStepZ();
            level.addParticle(new DustParticleOptions(color, 1.0f), pos.getX() + d, pos.getY() + d2, pos.getZ() + d3, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final int powerValue = state.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        if (powerValue != 0) {
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final RedstoneSide redstoneSide = state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction));
                switch (redstoneSide) {
                    case UP: {
                        spawnParticlesAlongLine(level, random, pos, RedStoneWireBlock.COLORS[powerValue], direction, Direction.UP, -0.5f, 0.5f);
                    }
                    case SIDE: {
                        spawnParticlesAlongLine(level, random, pos, RedStoneWireBlock.COLORS[powerValue], Direction.DOWN, direction, 0.0f, 0.5f);
                        continue;
                    }
                    default: {
                        spawnParticlesAlongLine(level, random, pos, RedStoneWireBlock.COLORS[powerValue], Direction.DOWN, direction, 0.0f, 0.3f);
                        continue;
                    }
                }
            }
        }
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.NORTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.SOUTH))).setValue(RedStoneWireBlock.EAST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.WEST))).setValue(RedStoneWireBlock.SOUTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.NORTH))).setValue(RedStoneWireBlock.WEST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.NORTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.EAST))).setValue(RedStoneWireBlock.EAST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.SOUTH))).setValue(RedStoneWireBlock.SOUTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.WEST))).setValue(RedStoneWireBlock.WEST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.NORTH));
            }
            case CLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.NORTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.WEST))).setValue(RedStoneWireBlock.EAST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.NORTH))).setValue(RedStoneWireBlock.SOUTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.EAST))).setValue(RedStoneWireBlock.WEST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.SOUTH));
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
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.NORTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.SOUTH))).setValue(RedStoneWireBlock.SOUTH, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.NORTH));
            }
            case FRONT_BACK: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(RedStoneWireBlock.EAST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.WEST))).setValue(RedStoneWireBlock.WEST, (RedstoneSide)state.getValue((Property<V>)RedStoneWireBlock.EAST));
            }
            default: {
                return super.mirror(state, mirror);
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RedStoneWireBlock.NORTH, RedStoneWireBlock.EAST, RedStoneWireBlock.SOUTH, RedStoneWireBlock.WEST, RedStoneWireBlock.POWER);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        if (isCross(state) || isDot(state)) {
            BlockState blockState = isCross(state) ? this.defaultBlockState() : this.crossState;
            blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)RedStoneWireBlock.POWER, (Integer)state.getValue((Property<V>)RedStoneWireBlock.POWER));
            blockState = this.getConnectionState(level, blockState, pos);
            if (blockState != state) {
                level.setBlock(pos, blockState, 3);
                this.updatesOnShapeChange(level, pos, state, blockState);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
    
    private void updatesOnShapeChange(final Level level, final BlockPos pos, final BlockState oldState, final BlockState newState) {
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = pos.relative(direction);
            if (oldState.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction)).isConnected() != newState.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction)).isConnected() && level.getBlockState(blockPos).isRedstoneConductor(level, blockPos)) {
                level.updateNeighborsAtExceptFromFacing(blockPos, newState.getBlock(), direction.getOpposite(), ExperimentalRedstoneUtils.withFront(orientation, direction));
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RedStoneWireBlock::new);
        NORTH = BlockStateProperties.NORTH_REDSTONE;
        EAST = BlockStateProperties.EAST_REDSTONE;
        SOUTH = BlockStateProperties.SOUTH_REDSTONE;
        WEST = BlockStateProperties.WEST_REDSTONE;
        POWER = BlockStateProperties.POWER;
        PROPERTY_BY_DIRECTION = ImmutableMap.copyOf((Map<?, ?>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, RedStoneWireBlock.NORTH, Direction.EAST, RedStoneWireBlock.EAST, Direction.SOUTH, RedStoneWireBlock.SOUTH, (K)Direction.WEST, RedStoneWireBlock.WEST)));
        COLORS = Util.make(new int[16], ints -> {
            for (int i = 0; i <= 15; ++i) {
                final float f = i / 15.0f;
                final float f2 = f * 0.6f + ((f > 0.0f) ? 0.4f : 0.3f);
                final float f3 = Mth.clamp(f * f * 0.7f - 0.5f, 0.0f, 1.0f);
                final float f4 = Mth.clamp(f * f * 0.6f - 0.7f, 0.0f, 1.0f);
                ints[i] = ARGB.colorFromFloat(1.0f, f2, f3, f4);
            }
        });
    }
}
