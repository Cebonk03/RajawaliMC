// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateHolder;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.bukkit.event.block.FluidLevelChangeEvent;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.LivingEntity;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.bytes.Byte2ByteMap;
import net.minecraft.world.level.Level;
import com.universeprojects.util.DirectionConstants;
import it.unimi.dsi.fastutil.bytes.Byte2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.bytes.Byte2ByteOpenHashMap;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.phys.shapes.Shapes;
import ca.spottedleaf.moonrise.patches.collisions.util.CollisionDirection;
import org.bukkit.block.Block;
import net.minecraft.world.level.LevelReader;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import com.google.common.collect.Maps;
import ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class FlowingFluid extends Fluid
{
    public static final BooleanProperty FALLING;
    public static final IntegerProperty LEVEL;
    private static final int CACHE_SIZE = 200;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<BlockStatePairKey>> OCCLUSION_CACHE;
    private final Map<FluidState, VoxelShape> shapes;
    private FluidState sourceFalling;
    private FluidState sourceNotFalling;
    private static final int TOTAL_FLOWING_STATES;
    private static final int MIN_LEVEL;
    private FluidState[] flowingLookUp;
    private volatile boolean init;
    private static final int COLLISION_OCCLUSION_CACHE_SIZE = 2048;
    private static final ThreadLocal<FluidOcclusionCacheKey[]> COLLISION_OCCLUSION_CACHE;
    private static final int FORM_LIQUID_SOURCE = 255;
    
    public FlowingFluid() {
        this.shapes = (Map<FluidState, VoxelShape>)Maps.newIdentityHashMap();
    }
    
    private void init() {
        synchronized (this) {
            if (this.init) {
                return;
            }
            this.flowingLookUp = new FluidState[FlowingFluid.TOTAL_FLOWING_STATES];
            final FluidState defaultFlowState = this.getFlowing().defaultFluidState();
            for (int i = 0; i < FlowingFluid.TOTAL_FLOWING_STATES; ++i) {
                final int falling = i & 0x1;
                final int level = (i >>> 1) + FlowingFluid.MIN_LEVEL;
                this.flowingLookUp[i] = ((StateHolder<O, FluidState>)((StateHolder<O, FluidState>)defaultFlowState).setValue((Property<Comparable>)FlowingFluid.FALLING, (falling == 1) ? Boolean.TRUE : Boolean.FALSE)).setValue((Property<Comparable>)FlowingFluid.LEVEL, level);
            }
            final FluidState defaultFallState = this.getSource().defaultFluidState();
            this.sourceFalling = ((StateHolder<O, FluidState>)defaultFallState).setValue((Property<Comparable>)FlowingFluid.FALLING, Boolean.TRUE);
            this.sourceNotFalling = ((StateHolder<O, FluidState>)defaultFallState).setValue((Property<Comparable>)FlowingFluid.FALLING, Boolean.FALSE);
            this.init = true;
        }
    }
    
    @Override
    protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
        builder.add(FlowingFluid.FALLING);
    }
    
    public Vec3 getFlow(final BlockGetter level, final BlockPos pos, final FluidState fluidState) {
        double d = 0.0;
        double d2 = 0.0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            mutableBlockPos.setWithOffset(pos, direction);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            final FluidState fluidState2 = blockState.getFluidState();
            if (this.affectsFlow(fluidState2)) {
                float ownHeight = fluidState2.getOwnHeight();
                float f = 0.0f;
                if (ownHeight == 0.0f) {
                    if (!blockState.blocksMotion()) {
                        final BlockPos blockPos = mutableBlockPos.below();
                        final FluidState fluidState3 = level.getFluidState(blockPos);
                        if (this.affectsFlow(fluidState3)) {
                            ownHeight = fluidState3.getOwnHeight();
                            if (ownHeight > 0.0f) {
                                f = fluidState.getOwnHeight() - (ownHeight - 0.8888889f);
                            }
                        }
                    }
                }
                else if (ownHeight > 0.0f) {
                    f = fluidState.getOwnHeight() - ownHeight;
                }
                if (f == 0.0f) {
                    continue;
                }
                d += direction.getStepX() * f;
                d2 += direction.getStepZ() * f;
            }
        }
        Vec3 vec3 = new Vec3(d, 0.0, d2);
        if (fluidState.getValue((Property<Boolean>)FlowingFluid.FALLING)) {
            for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
                mutableBlockPos.setWithOffset(pos, direction2);
                if (this.isSolidFace(level, mutableBlockPos, direction2) || this.isSolidFace(level, mutableBlockPos.above(), direction2)) {
                    vec3 = vec3.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }
        return vec3.normalize();
    }
    
    private boolean affectsFlow(final FluidState state) {
        return state.isEmpty() || state.getType().isSame(this);
    }
    
    protected boolean isSolidFace(final BlockGetter level, final BlockPos neighborPos, final Direction side) {
        final BlockState blockState = level.getBlockState(neighborPos);
        final FluidState fluidState = blockState.getFluidState();
        return !fluidState.getType().isSame(this) && (side == Direction.UP || (!(blockState.getBlock() instanceof IceBlock) && blockState.isFaceSturdy(level, neighborPos, side)));
    }
    
    protected void spread(final ServerLevel level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (!fluidState.isEmpty()) {
            final BlockPos blockPos = pos.below();
            final BlockState blockState = level.getBlockState(blockPos);
            final FluidState fluidState2 = blockState.getFluidState();
            if (this.canMaybePassThrough(level, pos, state, Direction.DOWN, blockPos, blockState, fluidState2)) {
                final FluidState newLiquid = this.getLiquidFromSurroundings(level, blockPos, blockState, Direction.DOWN);
                final Fluid type = newLiquid.getType();
                if (fluidState2.canBeReplacedWith(level, blockPos, type, Direction.DOWN) && canHoldSpecificFluid(level, blockPos, blockState, type)) {
                    final Block source = CraftBlock.at(level, pos);
                    final BlockFromToEvent event = new BlockFromToEvent(source, BlockFace.DOWN);
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    this.spreadTo(level, blockPos, blockState, Direction.DOWN, newLiquid);
                    if (this.sourceNeighborCount(level, pos) >= 3) {
                        this.spreadToSides(level, pos, fluidState, state);
                    }
                    return;
                }
            }
            if (fluidState.isSource() || !this.isWaterHole(level, pos, state, blockPos, blockState)) {
                this.spreadToSides(level, pos, fluidState, state);
            }
        }
    }
    
    private void spreadToSides(final ServerLevel level, final BlockPos pos, final FluidState fluidState, final BlockState state) {
        int i = fluidState.getAmount() - this.getDropOff(level);
        if (fluidState.getValue((Property<Boolean>)FlowingFluid.FALLING)) {
            i = 7;
        }
        if (i > 0) {
            final Map<Direction, FluidState> spread = this.getSpread(level, pos, state);
            for (final Map.Entry<Direction, FluidState> entry : spread.entrySet()) {
                final Direction direction = entry.getKey();
                final FluidState fluidState2 = entry.getValue();
                final BlockPos blockPos = pos.relative(direction);
                final BlockState blockStateIfLoaded = level.getBlockStateIfLoaded(blockPos);
                if (blockStateIfLoaded == null) {
                    continue;
                }
                final Block source = CraftBlock.at(level, pos);
                final BlockFromToEvent event = new BlockFromToEvent(source, CraftBlock.notchToBlockFace(direction));
                level.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    continue;
                }
                this.spreadTo(level, blockPos, blockStateIfLoaded, direction, fluidState2);
            }
        }
    }
    
    private boolean canLiquidFlowDown(final ServerLevel level, final BlockPos pos, final BlockState state, final BlockPos.MutableBlockPos mutableBlockPos) {
        final BlockPos abovePos = mutableBlockPos.setWithOffset(pos, Direction.UP);
        final BlockState stateAbove = level.getBlockState(abovePos);
        final FluidState fluidStateAbove = stateAbove.getFluidState();
        return !fluidStateAbove.isEmpty() && fluidStateAbove.getType().isSame(this) && canPassThroughWall(Direction.UP, level, pos, state, abovePos, stateAbove);
    }
    
    private boolean canFormLiquidSource(final ServerLevel level, final BlockPos pos, final BlockPos.MutableBlockPos mutableBlockPos) {
        if (!this.canConvertToSource(level)) {
            return false;
        }
        final BlockState stateBelow = level.getBlockState(mutableBlockPos.setWithOffset(pos, Direction.DOWN));
        return stateBelow.isSolid() || this.isSourceBlockOfThisType(stateBelow.getFluidState());
    }
    
    protected FluidState getNewLiquid(final ServerLevel level, final BlockPos pos, final BlockState state) {
        return this.getLiquidFromSurroundings(level, pos, state, null);
    }
    
    private FluidState getLiquidFromSurroundings(final ServerLevel level, final BlockPos pos, final BlockState state, final Direction flowing) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final boolean flowingDown = flowing == Direction.DOWN || this.canLiquidFlowDown(level, pos, state, mutableBlockPos);
        if (flowingDown && !this.canFormLiquidSource(level, pos, mutableBlockPos)) {
            return this.getFlowing(8, true);
        }
        final Direction incoming = (flowing != null) ? flowing.getOpposite() : null;
        final int liquidLevel = this.getLiquidLevelFromSurroundings(level, pos, state, mutableBlockPos, incoming);
        if (liquidLevel == 255) {
            return this.getSource(false);
        }
        if (flowingDown) {
            return this.getFlowing(8, true);
        }
        final int newLiquidLevel = liquidLevel - this.getDropOff(level);
        return (newLiquidLevel <= 0) ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(newLiquidLevel, false);
    }
    
    private int getLiquidLevelFromSurroundings(final ServerLevel level, final BlockPos pos, final BlockState state, final BlockPos.MutableBlockPos mutableBlockPos, final Direction incoming) {
        int i = 0;
        int i2 = 0;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = mutableBlockPos.setWithOffset(pos, direction);
            final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
            if (blockState == null) {
                continue;
            }
            final FluidState fluidState = blockState.getFluidState();
            if (!fluidState.getType().isSame(this) || (incoming != direction && !canPassThroughWall(direction, level, pos, state, blockPos, blockState))) {
                continue;
            }
            if (fluidState.isSource()) {
                ++i2;
            }
            i = Math.max(i, fluidState.getAmount());
        }
        if (i2 >= 2 && this.canConvertToSource(level)) {
            final BlockState blockState2 = level.getBlockState(mutableBlockPos.setWithOffset(pos, Direction.DOWN));
            if (blockState2.isSolid() || this.isSourceBlockOfThisType(blockState2.getFluidState())) {
                return 255;
            }
        }
        return i;
    }
    
    private static boolean canPassThroughWall(final Direction direction, final BlockGetter level, final BlockPos fromPos, final BlockState fromState, final BlockPos toPos, final BlockState toState) {
        if (fromState.moonrise$emptyCollisionShape() & toState.moonrise$emptyCollisionShape()) {
            return true;
        }
        if (fromState.moonrise$occludesFullBlock() | toState.moonrise$occludesFullBlock()) {
            return false;
        }
        final FluidOcclusionCacheKey[] cache = (FluidOcclusionCacheKey[])((fromState.moonrise$hasCache() & toState.moonrise$hasCache()) ? ((FluidOcclusionCacheKey[])FlowingFluid.COLLISION_OCCLUSION_CACHE.get()) : null);
        final int keyIndex = (fromState.moonrise$uniqueId1() ^ toState.moonrise$uniqueId2() ^ direction.moonrise$uniqueId()) & 0x7FF;
        if (cache != null) {
            final FluidOcclusionCacheKey cached = cache[keyIndex];
            if (cached != null && cached.first() == fromState && cached.second() == toState && cached.direction() == direction) {
                return cached.result();
            }
        }
        final VoxelShape shape1 = fromState.getCollisionShape(level, fromPos);
        final VoxelShape shape2 = toState.getCollisionShape(level, toPos);
        final boolean result = !Shapes.mergedFaceOccludes(shape1, shape2, direction);
        if (cache != null) {
            cache[keyIndex] = new FluidOcclusionCacheKey(fromState, toState, direction, result);
        }
        return result;
    }
    
    public abstract Fluid getFlowing();
    
    public FluidState getFlowing(final int level, final boolean falling) {
        final int amount = level;
        if (!this.init) {
            this.init();
        }
        final int index = (falling ? 1 : 0) | amount - FlowingFluid.MIN_LEVEL << 1;
        return this.flowingLookUp[index];
    }
    
    public abstract Fluid getSource();
    
    public FluidState getSource(final boolean falling) {
        if (!this.init) {
            this.init();
        }
        return falling ? this.sourceFalling : this.sourceNotFalling;
    }
    
    protected abstract boolean canConvertToSource(final ServerLevel p0);
    
    protected void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState fluidState) {
        final net.minecraft.world.level.block.Block block = state.getBlock();
        if (block instanceof final LiquidBlockContainer liquidBlockContainer) {
            liquidBlockContainer.placeLiquid(level, pos, state, fluidState);
        }
        else {
            if (!state.isAir()) {
                this.beforeDestroyingBlock(level, pos, state, pos.relative(direction.getOpposite()));
            }
            level.setBlock(pos, fluidState.createLegacyBlock(), 3);
        }
    }
    
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state, final BlockPos source) {
        this.beforeDestroyingBlock(level, pos, state);
    }
    
    protected abstract void beforeDestroyingBlock(final LevelAccessor p0, final BlockPos p1, final BlockState p2);
    
    protected int getSlopeDistance(final LevelReader level, final BlockPos pos, final int depth, final Direction direction, final BlockState state, final SpreadContext spreadContext) {
        int i = 1000;
        final int slopeFindDistance = this.getSlopeFindDistance(level);
        for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                final BlockPos blockPos = pos.relative(direction2);
                final BlockState blockState = spreadContext.getBlockStateIfLoaded(blockPos);
                if (blockState == null) {
                    continue;
                }
                final FluidState fluidState = blockState.getFluidState();
                if (!this.canPassThrough(level, this.getFlowing(), pos, state, direction2, blockPos, blockState, fluidState)) {
                    continue;
                }
                if (spreadContext.isHole(blockPos)) {
                    return depth;
                }
                if (depth >= slopeFindDistance) {
                    continue;
                }
                final int slopeDistance = this.getSlopeDistance(level, blockPos, depth + 1, direction2.getOpposite(), blockState, spreadContext);
                if (slopeDistance >= i) {
                    continue;
                }
                i = slopeDistance;
            }
        }
        return i;
    }
    
    boolean isWaterHole(final BlockGetter level, final BlockPos pos, final BlockState state, final BlockPos belowPos, final BlockState belowState) {
        return (belowState.getFluidState().getType().isSame(this) || canHoldFluid(level, belowPos, belowState, this.getFlowing())) && canPassThroughWall(Direction.DOWN, level, pos, state, belowPos, belowState);
    }
    
    private boolean canPassThrough(final BlockGetter level, final Fluid fluid, final BlockPos pos, final BlockState state, final Direction direction, final BlockPos spreadPos, final BlockState spreadState, final FluidState fluidState) {
        return canHoldSpecificFluid(level, spreadPos, spreadState, fluid) && this.canMaybePassThrough(level, pos, state, direction, spreadPos, spreadState, fluidState);
    }
    
    private boolean canMaybePassThrough(final BlockGetter level, final BlockPos pos, final BlockState state, final Direction direction, final BlockPos spreadPos, final BlockState spreadState, final FluidState fluidState) {
        return !this.isSourceBlockOfThisType(fluidState) && canHoldAnyFluid(spreadState) && canPassThroughWall(direction, level, pos, state, spreadPos, spreadState);
    }
    
    private boolean isSourceBlockOfThisType(final FluidState state) {
        return state.isSource() && state.getType().isSame(this);
    }
    
    private void getSpread(final ServerLevel world, final BlockPos startPos, final BlockState startState, final BlockState[] blockStateCache, final Map<Direction, FluidState> flowResultByDirection) {
        Byte2ByteOpenHashMap prevPositions = new Byte2ByteOpenHashMap();
        Byte2ByteOpenHashMap currentPositions = new Byte2ByteOpenHashMap();
        final Byte2BooleanOpenHashMap holeCache = new Byte2BooleanOpenHashMap();
        byte holeAccess = 0;
        final int searchRadius = this.getSlopeFindDistance(world) + 1;
        for (int i = 0; i < DirectionConstants.HORIZONTAL.length; ++i) {
            final Direction flowDirection = DirectionConstants.HORIZONTAL[i];
            final BlockPos flowTargetPos = startPos.relative(flowDirection);
            final byte blockIndex = indexFromDiamondXZOffset(startPos, flowTargetPos, searchRadius);
            final BlockState targetBlockState = this.getBlock(world, flowTargetPos, blockStateCache, blockIndex);
            if (this.canMaybePassThrough(world, startPos, startState, flowDirection, flowTargetPos, targetBlockState, targetBlockState.getFluidState())) {
                final FluidState targetNewFluidState = this.getLiquidFromSurroundings(world, flowTargetPos, targetBlockState, flowDirection);
                if (canHoldSpecificFluid(world, flowTargetPos, targetBlockState, targetNewFluidState.getType())) {
                    if (targetBlockState.getFluidState().canBeReplacedWith(world, flowTargetPos, targetNewFluidState.getType(), flowDirection)) {
                        flowResultByDirection.put(flowDirection, targetNewFluidState);
                    }
                    if (this.canPassThrough(world, targetNewFluidState.getType(), startPos, startState, flowDirection, flowTargetPos, targetBlockState, targetBlockState.getFluidState())) {
                        prevPositions.put(blockIndex, (byte)(17 << i));
                        if (this.isHoleBelow(world, holeCache, blockIndex, flowTargetPos, targetBlockState)) {
                            holeAccess |= (byte)(1 << i);
                        }
                    }
                }
            }
        }
        for (int i = 0; holeAccess == 0 && i < this.getSlopeFindDistance(world); ++i) {
            final Fluid targetFluid = this.getFlowing();
            final ObjectIterator<Byte2ByteMap.Entry> iterator = prevPositions.byte2ByteEntrySet().fastIterator();
            while (iterator.hasNext()) {
                final Byte2ByteMap.Entry entry = iterator.next();
                final byte blockIndex2 = entry.getByteKey();
                final byte currentInfo = entry.getByteValue();
                final int rowLength = 2 * searchRadius + 1;
                final int row = blockIndex2 / rowLength;
                final int column = blockIndex2 % rowLength;
                final int unevenColumn = column % 2;
                final int xOffset = (row * 2 + column + unevenColumn - searchRadius * 2) / 2;
                final int zOffset = xOffset - column + searchRadius;
                final BlockPos currentPos = startPos.offset(xOffset, 0, zOffset);
                final BlockState currentState = blockStateCache[blockIndex2];
                for (int j = 0; j < Direction.Plane.HORIZONTAL.length(); ++j) {
                    final Direction flowDirection2 = DirectionConstants.HORIZONTAL[j];
                    final int oppositeDirection = DirectionConstants.HORIZONTAL_OPPOSITE_INDICES[j];
                    if ((currentInfo >> 4 & 1 << oppositeDirection) == 0x0) {
                        final BlockPos flowTargetPos2 = currentPos.relative(flowDirection2);
                        final byte targetPosBlockIndex = indexFromDiamondXZOffset(startPos, flowTargetPos2, searchRadius);
                        if (!prevPositions.containsKey(targetPosBlockIndex)) {
                            byte newInfo;
                            final byte oldInfo = newInfo = currentPositions.getOrDefault(targetPosBlockIndex, (byte)0);
                            newInfo |= (byte)(16 << j);
                            newInfo |= (byte)(currentInfo & 0xF);
                            if ((newInfo & 0xF) == (oldInfo & 0xF)) {
                                currentPositions.put(targetPosBlockIndex, newInfo);
                            }
                            else {
                                final BlockState targetBlockState2 = this.getBlock(world, flowTargetPos2, blockStateCache, targetPosBlockIndex);
                                if (this.canPassThrough(world, targetFluid, currentPos, currentState, flowDirection2, flowTargetPos2, targetBlockState2, targetBlockState2.getFluidState())) {
                                    currentPositions.put(targetPosBlockIndex, newInfo);
                                    if (this.isHoleBelow(world, holeCache, targetPosBlockIndex, flowTargetPos2, targetBlockState2)) {
                                        holeAccess |= (byte)(currentInfo & 0xF);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            final Byte2ByteOpenHashMap tmp = prevPositions;
            prevPositions = currentPositions;
            currentPositions = tmp;
            currentPositions.clear();
        }
        if (holeAccess != 0) {
            this.removeDirectionsWithoutHoleAccess(holeAccess, flowResultByDirection);
        }
    }
    
    private static int getNumIndicesFromRadius(final int radius) {
        return (radius + 1) * (2 * radius + 1);
    }
    
    private static byte indexFromDiamondXZOffset(final BlockPos originPos, final BlockPos offsetPos, final int radius) {
        final int xOffset = offsetPos.getX() - originPos.getX();
        final int zOffset = offsetPos.getZ() - originPos.getZ();
        final int row = (xOffset + zOffset + radius) / 2;
        final int column = xOffset - zOffset + radius;
        final int rowLength = 2 * radius + 1;
        return (byte)(row * rowLength + column);
    }
    
    private BlockState getBlock(final Level world, final BlockPos pos, final BlockState[] blockStateCache, final int key) {
        BlockState blockState = blockStateCache[key];
        if (blockState == null) {
            blockState = world.getBlockState(pos);
            blockStateCache[key] = blockState;
        }
        return blockState;
    }
    
    private void removeDirectionsWithoutHoleAccess(final byte holeAccess, final Map<Direction, FluidState> flowResultByDirection) {
        for (int i = 0; i < DirectionConstants.HORIZONTAL.length; ++i) {
            if ((holeAccess & 1 << i) == 0x0) {
                flowResultByDirection.remove(DirectionConstants.HORIZONTAL[i]);
            }
        }
    }
    
    private boolean canMaybeFlowIntoBlock(final Level world, final BlockState blockState, final BlockPos flowTargetPos) {
        return canHoldFluid(world, flowTargetPos, blockState, this.getSource());
    }
    
    private boolean isHoleBelow(final LevelReader world, final Byte2BooleanOpenHashMap holeCache, final byte key, final BlockPos flowTargetPos, final BlockState targetBlockState) {
        if (holeCache.get(key)) {
            return true;
        }
        final BlockPos downPos = flowTargetPos.below();
        final BlockState downBlock = world.getBlockState(downPos);
        final boolean holeFound = this.isWaterHole(world, flowTargetPos, targetBlockState, downPos, downBlock);
        holeCache.put(key, holeFound);
        return holeFound;
    }
    
    protected abstract int getSlopeFindDistance(final LevelReader p0);
    
    private int sourceNeighborCount(final LevelReader level, final BlockPos pos) {
        int i = 0;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (this.isSourceBlockOfThisType(level.getFluidState(pos.relative(direction)))) {
                ++i;
            }
        }
        return i;
    }
    
    protected Map<Direction, FluidState> getSpread(final ServerLevel level, final BlockPos pos, final BlockState state) {
        final int searchRadius = this.getSlopeFindDistance(level) + 1;
        final int numIndicesFromRadius = getNumIndicesFromRadius(searchRadius);
        final Map<Direction, FluidState> map = (Map<Direction, FluidState>)Maps.newEnumMap(Direction.class);
        if (numIndicesFromRadius > 256) {
            int i = 1000;
            SpreadContext spreadContext = null;
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final BlockPos blockPos = pos.relative(direction);
                final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
                if (blockState == null) {
                    continue;
                }
                final FluidState fluidState = blockState.getFluidState();
                if (!this.canMaybePassThrough(level, pos, state, direction, blockPos, blockState, fluidState)) {
                    continue;
                }
                final FluidState newLiquid = this.getLiquidFromSurroundings(level, blockPos, blockState, direction);
                if (!canHoldSpecificFluid(level, blockPos, blockState, newLiquid.getType())) {
                    continue;
                }
                if (spreadContext == null) {
                    spreadContext = new SpreadContext(level, pos);
                }
                int i2;
                if (spreadContext.isHole(blockPos)) {
                    i2 = 0;
                }
                else {
                    i2 = this.getSlopeDistance(level, blockPos, 1, direction.getOpposite(), blockState, spreadContext);
                }
                if (i2 < i) {
                    map.clear();
                }
                if (i2 > i) {
                    continue;
                }
                if (fluidState.canBeReplacedWith(level, blockPos, newLiquid.getType(), direction)) {
                    map.put(direction, newLiquid);
                }
                i = i2;
            }
        }
        final BlockState[] blockStateCache = new BlockState[numIndicesFromRadius];
        Direction onlyPossibleFlowDirection = null;
        BlockPos onlyBlockPos = null;
        BlockState onlyBlockState = null;
        for (final Direction flowDirection : DirectionConstants.HORIZONTAL) {
            final BlockPos flowTargetPos = pos.relative(flowDirection);
            final BlockState flowTargetBlock = level.getBlockStateIfLoaded(flowTargetPos);
            if (flowTargetBlock != null) {
                final byte blockIndex = indexFromDiamondXZOffset(pos, flowTargetPos, searchRadius);
                blockStateCache[blockIndex] = flowTargetBlock;
                if (this.canMaybeFlowIntoBlock(level, flowTargetBlock, flowTargetPos)) {
                    if (onlyPossibleFlowDirection != null) {
                        this.getSpread(level, pos, state, blockStateCache, map);
                        return map;
                    }
                    onlyPossibleFlowDirection = flowDirection;
                    onlyBlockPos = flowTargetPos;
                    onlyBlockState = flowTargetBlock;
                }
            }
        }
        if (onlyPossibleFlowDirection != null) {
            final FluidState onlyFluidState = onlyBlockState.getFluidState();
            if (this.canMaybePassThrough(level, pos, state, onlyPossibleFlowDirection, onlyBlockPos, onlyBlockState, onlyFluidState)) {
                final FluidState targetNewFluidState = this.getNewLiquid(level, onlyBlockPos, onlyBlockState);
                if (canHoldSpecificFluid(level, onlyBlockPos, onlyBlockState, targetNewFluidState.getType()) && onlyFluidState.canBeReplacedWith(level, onlyBlockPos, targetNewFluidState.getType(), onlyPossibleFlowDirection)) {
                    map.put(onlyPossibleFlowDirection, targetNewFluidState);
                }
            }
        }
        return map;
    }
    
    private static boolean canHoldAnyFluid(final BlockState state) {
        return ((BlockBehaviour.BlockStateBase)state).canHoldFluid;
    }
    
    private static boolean canHoldFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        return canHoldAnyFluid(state) && canHoldSpecificFluid(level, pos, state, fluid);
    }
    
    private static boolean canHoldSpecificFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        final net.minecraft.world.level.block.Block block = state.getBlock();
        if (block instanceof final LiquidBlockContainer liquidBlockContainer) {
            if (!liquidBlockContainer.canPlaceLiquid(null, level, pos, state, fluid)) {
                return false;
            }
        }
        return true;
    }
    
    protected abstract int getDropOff(final LevelReader p0);
    
    protected int getSpreadDelay(final Level level, final BlockPos pos, final FluidState currentState, final FluidState newState) {
        return this.getTickDelay(level);
    }
    
    public void tick(final ServerLevel level, final BlockPos pos, BlockState state, FluidState fluidState) {
        if (!fluidState.isSource()) {
            final FluidState newLiquid = this.getNewLiquid(level, pos, state);
            if (newLiquid.isEmpty()) {
                fluidState = newLiquid;
                state = Blocks.AIR.defaultBlockState();
                final FluidLevelChangeEvent event = CraftEventFactory.callFluidLevelChangeEvent(level, pos, state);
                if (event.isCancelled()) {
                    return;
                }
                state = ((CraftBlockData)event.getNewData()).getState();
                level.setBlock(pos, state, 3);
            }
            else if (newLiquid != fluidState) {
                final int spreadDelay = this.getSpreadDelay(level, pos, fluidState, newLiquid);
                fluidState = newLiquid;
                state = newLiquid.createLegacyBlock();
                final FluidLevelChangeEvent event2 = CraftEventFactory.callFluidLevelChangeEvent(level, pos, state);
                if (event2.isCancelled()) {
                    return;
                }
                state = ((CraftBlockData)event2.getNewData()).getState();
                level.setBlock(pos, state, 3);
                level.scheduleTick(pos, newLiquid.getType(), spreadDelay);
            }
        }
        this.spread(level, pos, state, fluidState);
    }
    
    protected static int getLegacyLevel(final FluidState state) {
        return state.isSource() ? 0 : (8 - Math.min(state.getAmount(), 8) + (state.getValue((Property<Boolean>)FlowingFluid.FALLING) ? 8 : 0));
    }
    
    private static boolean hasSameAbove(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
        return fluidState.getType().isSame(level.getFluidState(pos.above()).getType());
    }
    
    @Override
    public float getHeight(final FluidState state, final BlockGetter level, final BlockPos pos) {
        return hasSameAbove(state, level, pos) ? 1.0f : state.getOwnHeight();
    }
    
    @Override
    public float getOwnHeight(final FluidState state) {
        return state.getAmount() / 9.0f;
    }
    
    @Override
    public abstract int getAmount(final FluidState p0);
    
    @Override
    public VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
        return (state.getAmount() == 9 && hasSameAbove(state, level, pos)) ? Shapes.block() : this.shapes.computeIfAbsent(state, fluidState -> Shapes.box(0.0, 0.0, 0.0, 1.0, fluidState.getHeight(level, pos), 1.0));
    }
    
    static {
        FALLING = BlockStateProperties.FALLING;
        LEVEL = BlockStateProperties.LEVEL_FLOWING;
        OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
            final Object2ByteLinkedOpenHashMap<BlockStatePairKey> map = new Object2ByteLinkedOpenHashMap<BlockStatePairKey>(200) {
                @Override
                protected void rehash(final int newSize) {
                }
            };
            map.defaultReturnValue((byte)127);
            return map;
        });
        TOTAL_FLOWING_STATES = FlowingFluid.FALLING.getPossibleValues().size() * FlowingFluid.LEVEL.getPossibleValues().size();
        MIN_LEVEL = FlowingFluid.LEVEL.getPossibleValues().stream().sorted().findFirst().get();
        COLLISION_OCCLUSION_CACHE = ThreadLocal.withInitial(() -> new FluidOcclusionCacheKey[2048]);
    }
    
    record BlockStatePairKey(BlockState first, BlockState second, Direction direction) {
        @Override
        public boolean equals(final Object object) {
            if (object instanceof final BlockStatePairKey blockStatePairKey) {
                if (this.first == blockStatePairKey.first && this.second == blockStatePairKey.second && this.direction == blockStatePairKey.direction) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            int i = System.identityHashCode(this.first);
            i = 31 * i + System.identityHashCode(this.second);
            return 31 * i + this.direction.hashCode();
        }
    }
    
    protected class SpreadContext
    {
        private final BlockGetter level;
        private final BlockPos origin;
        private final Short2ObjectMap<BlockState> stateCache;
        private final Short2BooleanMap holeCache;
        
        SpreadContext(final BlockGetter level, final BlockPos origin) {
            this.stateCache = (Short2ObjectMap<BlockState>)new Short2ObjectOpenHashMap();
            this.holeCache = (Short2BooleanMap)new Short2BooleanOpenHashMap();
            this.level = level;
            this.origin = origin;
        }
        
        public BlockState getBlockState(final BlockPos pos) {
            return this.getBlockState(pos, this.getCacheKey(pos));
        }
        
        @Nullable
        public BlockState getBlockStateIfLoaded(final BlockPos pos) {
            return this.getBlockState(pos, this.getCacheKey(pos), false);
        }
        
        private BlockState getBlockState(final BlockPos pos, final short cacheKey) {
            return this.getBlockState(pos, cacheKey, true);
        }
        
        @Nullable
        private BlockState getBlockState(final BlockPos pos, final short packed, final boolean load) {
            BlockState blockState = this.stateCache.get(packed);
            if (blockState == null) {
                blockState = (load ? this.level.getBlockState(pos) : this.level.getBlockStateIfLoaded(pos));
                if (blockState != null) {
                    this.stateCache.put(packed, blockState);
                }
            }
            return blockState;
        }
        
        public boolean isHole(final BlockPos pos) {
            final short key = this.getCacheKey(pos);
            if (this.holeCache.containsKey(key)) {
                return this.holeCache.get(key);
            }
            BlockState blockState = this.stateCache.get(key);
            if (blockState == null) {
                blockState = this.level.getBlockState(pos);
                this.stateCache.put(key, blockState);
            }
            final BlockPos belowPos = pos.below();
            final short belowKey = this.getCacheKey(belowPos);
            BlockState belowState = this.stateCache.get(belowKey);
            if (belowState == null) {
                belowState = this.level.getBlockState(belowPos);
                this.stateCache.put(belowKey, belowState);
            }
            final boolean result = FlowingFluid.this.isWaterHole(this.level, pos, blockState, belowPos, belowState);
            this.holeCache.put(key, result);
            return result;
        }
        
        private short getCacheKey(final BlockPos pos) {
            final int i = pos.getX() - this.origin.getX();
            final int i2 = pos.getZ() - this.origin.getZ();
            return (short)((i + 128 & 0xFF) << 8 | (i2 + 128 & 0xFF));
        }
    }
}
