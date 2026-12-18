package net.minecraft.world.level.material;

import ca.spottedleaf.moonrise.patches.collisions.util.FluidOcclusionCacheKey;
import com.google.common.collect.Maps;
import com.universeprojects.util.DirectionConstants;
import it.unimi.dsi.fastutil.bytes.Byte2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.bytes.Byte2ByteOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.FluidLevelChangeEvent;

public abstract class FlowingFluid extends Fluid {
   public static final BooleanProperty FALLING = BlockStateProperties.FALLING;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
   private static final int CACHE_SIZE = 200;
   private static final ThreadLocal<Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
      Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey> map = new Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>(200) {
         @Override
         protected void rehash(int newSize) {
         }
      };
      map.defaultReturnValue((byte)127);
      return map;
   });
   private final Map<FluidState, VoxelShape> shapes = Maps.newIdentityHashMap();
   private FluidState sourceFalling;
   private FluidState sourceNotFalling;
   private static final int TOTAL_FLOWING_STATES = FALLING.getPossibleValues().size() * LEVEL.getPossibleValues().size();
   private static final int MIN_LEVEL = LEVEL.getPossibleValues().stream().sorted().findFirst().get();
   private FluidState[] flowingLookUp;
   private volatile boolean init;
   private static final int COLLISION_OCCLUSION_CACHE_SIZE = 2048;
   private static final ThreadLocal<FluidOcclusionCacheKey[]> COLLISION_OCCLUSION_CACHE = ThreadLocal.withInitial(() -> new FluidOcclusionCacheKey[2048]);
   private static final int FORM_LIQUID_SOURCE = 255;

   private void init() {
      synchronized (this) {
         if (!this.init) {
            this.flowingLookUp = new FluidState[TOTAL_FLOWING_STATES];
            FluidState defaultFlowState = this.getFlowing().defaultFluidState();

            for (int i = 0; i < TOTAL_FLOWING_STATES; i++) {
               int falling = i & 1;
               int level = (i >>> 1) + MIN_LEVEL;
               this.flowingLookUp[i] = defaultFlowState.setValue(FALLING, falling == 1 ? Boolean.TRUE : Boolean.FALSE).setValue(LEVEL, level);
            }

            FluidState defaultFallState = this.getSource().defaultFluidState();
            this.sourceFalling = defaultFallState.setValue(FALLING, Boolean.TRUE);
            this.sourceNotFalling = defaultFallState.setValue(FALLING, Boolean.FALSE);
            this.init = true;
         }
      }
   }

   @Override
   protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
      builder.add(FALLING);
   }

   @Override
   public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluidState) {
      double d = 0.0;
      double d1 = 0.0;
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         mutableBlockPos.setWithOffset(pos, direction);
         BlockState blockState = level.getBlockState(mutableBlockPos);
         FluidState fluidState1 = blockState.getFluidState();
         if (this.affectsFlow(fluidState1)) {
            float ownHeight = fluidState1.getOwnHeight();
            float f = 0.0F;
            if (ownHeight == 0.0F) {
               if (!blockState.blocksMotion()) {
                  BlockPos blockPos = mutableBlockPos.below();
                  FluidState fluidState2 = level.getFluidState(blockPos);
                  if (this.affectsFlow(fluidState2)) {
                     ownHeight = fluidState2.getOwnHeight();
                     if (ownHeight > 0.0F) {
                        f = fluidState.getOwnHeight() - (ownHeight - 0.8888889F);
                     }
                  }
               }
            } else if (ownHeight > 0.0F) {
               f = fluidState.getOwnHeight() - ownHeight;
            }

            if (f != 0.0F) {
               d += direction.getStepX() * f;
               d1 += direction.getStepZ() * f;
            }
         }
      }

      Vec3 vec3 = new Vec3(d, 0.0, d1);
      if (fluidState.getValue(FALLING)) {
         for (Direction direction1 : Direction.Plane.HORIZONTAL) {
            mutableBlockPos.setWithOffset(pos, direction1);
            if (this.isSolidFace(level, mutableBlockPos, direction1) || this.isSolidFace(level, mutableBlockPos.above(), direction1)) {
               vec3 = vec3.normalize().add(0.0, -6.0, 0.0);
               break;
            }
         }
      }

      return vec3.normalize();
   }

   private boolean affectsFlow(FluidState state) {
      return state.isEmpty() || state.getType().isSame(this);
   }

   protected boolean isSolidFace(BlockGetter level, BlockPos neighborPos, Direction side) {
      BlockState blockState = level.getBlockState(neighborPos);
      FluidState fluidState = blockState.getFluidState();
      return !fluidState.getType().isSame(this)
         && (side == Direction.UP || !(blockState.getBlock() instanceof IceBlock) && blockState.isFaceSturdy(level, neighborPos, side));
   }

   protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
      if (!fluidState.isEmpty()) {
         BlockPos blockPos = pos.below();
         BlockState blockState = level.getBlockState(blockPos);
         FluidState fluidState1 = blockState.getFluidState();
         if (this.canMaybePassThrough(level, pos, state, Direction.DOWN, blockPos, blockState, fluidState1)) {
            FluidState newLiquid = this.getLiquidFromSurroundings(level, blockPos, blockState, Direction.DOWN);
            Fluid type = newLiquid.getType();
            if (fluidState1.canBeReplacedWith(level, blockPos, type, Direction.DOWN) && canHoldSpecificFluid(level, blockPos, blockState, type)) {
               Block source = CraftBlock.at(level, pos);
               BlockFromToEvent event = new BlockFromToEvent(source, BlockFace.DOWN);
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

   private void spreadToSides(ServerLevel level, BlockPos pos, FluidState fluidState, BlockState state) {
      int i = fluidState.getAmount() - this.getDropOff(level);
      if (fluidState.getValue(FALLING)) {
         i = 7;
      }

      if (i > 0) {
         Map<Direction, FluidState> spread = this.getSpread(level, pos, state);

         for (Entry<Direction, FluidState> entry : spread.entrySet()) {
            Direction direction = entry.getKey();
            FluidState fluidState1 = entry.getValue();
            BlockPos blockPos = pos.relative(direction);
            BlockState blockStateIfLoaded = level.getBlockStateIfLoaded(blockPos);
            if (blockStateIfLoaded != null) {
               Block source = CraftBlock.at(level, pos);
               BlockFromToEvent event = new BlockFromToEvent(source, CraftBlock.notchToBlockFace(direction));
               level.getCraftServer().getPluginManager().callEvent(event);
               if (!event.isCancelled()) {
                  this.spreadTo(level, blockPos, blockStateIfLoaded, direction, fluidState1);
               }
            }
         }
      }
   }

   private boolean canLiquidFlowDown(ServerLevel level, BlockPos pos, BlockState state, BlockPos.MutableBlockPos mutableBlockPos) {
      BlockPos abovePos = mutableBlockPos.setWithOffset(pos, Direction.UP);
      BlockState stateAbove = level.getBlockState(abovePos);
      FluidState fluidStateAbove = stateAbove.getFluidState();
      return !fluidStateAbove.isEmpty() && fluidStateAbove.getType().isSame(this) && canPassThroughWall(Direction.UP, level, pos, state, abovePos, stateAbove);
   }

   private boolean canFormLiquidSource(ServerLevel level, BlockPos pos, BlockPos.MutableBlockPos mutableBlockPos) {
      if (!this.canConvertToSource(level)) {
         return false;
      }

      BlockState stateBelow = level.getBlockState(mutableBlockPos.setWithOffset(pos, Direction.DOWN));
      return stateBelow.isSolid() || this.isSourceBlockOfThisType(stateBelow.getFluidState());
   }

   protected FluidState getNewLiquid(ServerLevel level, BlockPos pos, BlockState state) {
      return this.getLiquidFromSurroundings(level, pos, state, null);
   }

   private FluidState getLiquidFromSurroundings(ServerLevel level, BlockPos pos, BlockState state, Direction flowing) {
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
      boolean flowingDown = flowing == Direction.DOWN || this.canLiquidFlowDown(level, pos, state, mutableBlockPos);
      if (flowingDown && !this.canFormLiquidSource(level, pos, mutableBlockPos)) {
         return this.getFlowing(8, true);
      }

      Direction incoming = flowing != null ? flowing.getOpposite() : null;
      int liquidLevel = this.getLiquidLevelFromSurroundings(level, pos, state, mutableBlockPos, incoming);
      if (liquidLevel == 255) {
         return this.getSource(false);
      }

      if (flowingDown) {
         return this.getFlowing(8, true);
      }

      int newLiquidLevel = liquidLevel - this.getDropOff(level);
      return newLiquidLevel <= 0 ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(newLiquidLevel, false);
   }

   private int getLiquidLevelFromSurroundings(ServerLevel level, BlockPos pos, BlockState state, BlockPos.MutableBlockPos mutableBlockPos, Direction incoming) {
      int i = 0;
      int i1 = 0;

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         BlockPos blockPos = mutableBlockPos.setWithOffset(pos, direction);
         BlockState blockState = level.getBlockStateIfLoaded(blockPos);
         if (blockState != null) {
            FluidState fluidState = blockState.getFluidState();
            if (fluidState.getType().isSame(this) && (incoming == direction || canPassThroughWall(direction, level, pos, state, blockPos, blockState))) {
               if (fluidState.isSource()) {
                  i1++;
               }

               i = Math.max(i, fluidState.getAmount());
            }
         }
      }

      if (i1 >= 2 && this.canConvertToSource(level)) {
         BlockState blockState1 = level.getBlockState(mutableBlockPos.setWithOffset(pos, Direction.DOWN));
         if (blockState1.isSolid() || this.isSourceBlockOfThisType(blockState1.getFluidState())) {
            return 255;
         }
      }

      return i;
   }

   private static boolean canPassThroughWall(Direction direction, BlockGetter level, BlockPos fromPos, BlockState fromState, BlockPos toPos, BlockState toState) {
      if (fromState.moonrise$emptyCollisionShape() & toState.moonrise$emptyCollisionShape()) {
         return true;
      }

      if (fromState.moonrise$occludesFullBlock() | toState.moonrise$occludesFullBlock()) {
         return false;
      }

      FluidOcclusionCacheKey[] cache = fromState.moonrise$hasCache() & toState.moonrise$hasCache() ? COLLISION_OCCLUSION_CACHE.get() : null;
      int keyIndex = (fromState.moonrise$uniqueId1() ^ toState.moonrise$uniqueId2() ^ direction.moonrise$uniqueId()) & 2047;
      if (cache != null) {
         FluidOcclusionCacheKey cached = cache[keyIndex];
         if (cached != null && cached.first() == fromState && cached.second() == toState && cached.direction() == direction) {
            return cached.result();
         }
      }

      VoxelShape shape1 = fromState.getCollisionShape(level, fromPos);
      VoxelShape shape2 = toState.getCollisionShape(level, toPos);
      boolean result = !Shapes.mergedFaceOccludes(shape1, shape2, direction);
      if (cache != null) {
         cache[keyIndex] = new FluidOcclusionCacheKey(fromState, toState, direction, result);
      }

      return result;
   }

   public abstract Fluid getFlowing();

   public FluidState getFlowing(int level, boolean falling) {
      int amount = level;
      if (!this.init) {
         this.init();
      }

      int index = (falling ? 1 : 0) | amount - MIN_LEVEL << 1;
      return this.flowingLookUp[index];
   }

   public abstract Fluid getSource();

   public FluidState getSource(boolean falling) {
      if (!this.init) {
         this.init();
      }

      return falling ? this.sourceFalling : this.sourceNotFalling;
   }

   protected abstract boolean canConvertToSource(ServerLevel var1);

   protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState fluidState) {
      if (state.getBlock() instanceof LiquidBlockContainer liquidBlockContainer) {
         liquidBlockContainer.placeLiquid(level, pos, state, fluidState);
      } else {
         if (!state.isAir()) {
            this.beforeDestroyingBlock(level, pos, state, pos.relative(direction.getOpposite()));
         }

         level.setBlock(pos, fluidState.createLegacyBlock(), 3);
      }
   }

   protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state, BlockPos source) {
      this.beforeDestroyingBlock(level, pos, state);
   }

   protected abstract void beforeDestroyingBlock(LevelAccessor var1, BlockPos var2, BlockState var3);

   protected int getSlopeDistance(LevelReader level, BlockPos pos, int depth, Direction direction, BlockState state, FlowingFluid.SpreadContext spreadContext) {
      int i = 1000;
      int slopeFindDistance = this.getSlopeFindDistance(level);

      for (Direction direction1 : Direction.Plane.HORIZONTAL) {
         if (direction1 != direction) {
            BlockPos blockPos = pos.relative(direction1);
            BlockState blockState = spreadContext.getBlockStateIfLoaded(blockPos);
            if (blockState != null) {
               FluidState fluidState = blockState.getFluidState();
               if (this.canPassThrough(level, this.getFlowing(), pos, state, direction1, blockPos, blockState, fluidState)) {
                  if (spreadContext.isHole(blockPos)) {
                     return depth;
                  }

                  if (depth < slopeFindDistance) {
                     int slopeDistance = this.getSlopeDistance(level, blockPos, depth + 1, direction1.getOpposite(), blockState, spreadContext);
                     if (slopeDistance < i) {
                        i = slopeDistance;
                     }
                  }
               }
            }
         }
      }

      return i;
   }

   boolean isWaterHole(BlockGetter level, BlockPos pos, BlockState state, BlockPos belowPos, BlockState belowState) {
      return (belowState.getFluidState().getType().isSame(this) || canHoldFluid(level, belowPos, belowState, this.getFlowing()))
         && canPassThroughWall(Direction.DOWN, level, pos, state, belowPos, belowState);
   }

   private boolean canPassThrough(
      BlockGetter level, Fluid fluid, BlockPos pos, BlockState state, Direction direction, BlockPos spreadPos, BlockState spreadState, FluidState fluidState
   ) {
      return canHoldSpecificFluid(level, spreadPos, spreadState, fluid)
         && this.canMaybePassThrough(level, pos, state, direction, spreadPos, spreadState, fluidState);
   }

   private boolean canMaybePassThrough(
      BlockGetter level, BlockPos pos, BlockState state, Direction direction, BlockPos spreadPos, BlockState spreadState, FluidState fluidState
   ) {
      return !this.isSourceBlockOfThisType(fluidState)
         && canHoldAnyFluid(spreadState)
         && canPassThroughWall(direction, level, pos, state, spreadPos, spreadState);
   }

   private boolean isSourceBlockOfThisType(FluidState state) {
      return state.isSource() && state.getType().isSame(this);
   }

   private void getSpread(
      ServerLevel world, BlockPos startPos, BlockState startState, BlockState[] blockStateCache, Map<Direction, FluidState> flowResultByDirection
   ) {
      Byte2ByteOpenHashMap prevPositions = new Byte2ByteOpenHashMap();
      Byte2ByteOpenHashMap currentPositions = new Byte2ByteOpenHashMap();
      Byte2BooleanOpenHashMap holeCache = new Byte2BooleanOpenHashMap();
      byte holeAccess = 0;
      int searchRadius = this.getSlopeFindDistance(world) + 1;

      for (int i = 0; i < DirectionConstants.HORIZONTAL.length; i++) {
         Direction flowDirection = DirectionConstants.HORIZONTAL[i];
         BlockPos flowTargetPos = startPos.relative(flowDirection);
         byte blockIndex = indexFromDiamondXZOffset(startPos, flowTargetPos, searchRadius);
         BlockState targetBlockState = this.getBlock(world, flowTargetPos, blockStateCache, blockIndex);
         if (this.canMaybePassThrough(world, startPos, startState, flowDirection, flowTargetPos, targetBlockState, targetBlockState.getFluidState())) {
            FluidState targetNewFluidState = this.getLiquidFromSurroundings(world, flowTargetPos, targetBlockState, flowDirection);
            if (canHoldSpecificFluid(world, flowTargetPos, targetBlockState, targetNewFluidState.getType())) {
               if (targetBlockState.getFluidState().canBeReplacedWith(world, flowTargetPos, targetNewFluidState.getType(), flowDirection)) {
                  flowResultByDirection.put(flowDirection, targetNewFluidState);
               }

               if (this.canPassThrough(
                  world, targetNewFluidState.getType(), startPos, startState, flowDirection, flowTargetPos, targetBlockState, targetBlockState.getFluidState()
               )) {
                  prevPositions.put(blockIndex, (byte)(17 << i));
                  if (this.isHoleBelow(world, holeCache, blockIndex, flowTargetPos, targetBlockState)) {
                     holeAccess |= (byte)(1 << i);
                  }
               }
            }
         }
      }

      for (int i = 0; holeAccess == 0 && i < this.getSlopeFindDistance(world); i++) {
         Fluid targetFluid = this.getFlowing();
         ObjectIterator<it.unimi.dsi.fastutil.bytes.Byte2ByteMap.Entry> iterator = prevPositions.byte2ByteEntrySet().fastIterator();

         while (iterator.hasNext()) {
            it.unimi.dsi.fastutil.bytes.Byte2ByteMap.Entry entry = iterator.next();
            byte blockIndex = entry.getByteKey();
            byte currentInfo = entry.getByteValue();
            int rowLength = 2 * searchRadius + 1;
            int row = blockIndex / rowLength;
            int column = blockIndex % rowLength;
            int unevenColumn = column % 2;
            int xOffset = (row * 2 + column + unevenColumn - searchRadius * 2) / 2;
            int zOffset = xOffset - column + searchRadius;
            BlockPos currentPos = startPos.offset(xOffset, 0, zOffset);
            BlockState currentState = blockStateCache[blockIndex];

            for (int j = 0; j < Direction.Plane.HORIZONTAL.length(); j++) {
               Direction flowDirection = DirectionConstants.HORIZONTAL[j];
               int oppositeDirection = DirectionConstants.HORIZONTAL_OPPOSITE_INDICES[j];
               if ((currentInfo >> 4 & 1 << oppositeDirection) == 0) {
                  BlockPos flowTargetPos = currentPos.relative(flowDirection);
                  byte targetPosBlockIndex = indexFromDiamondXZOffset(startPos, flowTargetPos, searchRadius);
                  if (!prevPositions.containsKey(targetPosBlockIndex)) {
                     byte oldInfo = currentPositions.getOrDefault(targetPosBlockIndex, (byte)0);
                     byte newInfo = oldInfo;
                     newInfo = (byte)(newInfo | (byte)(16 << j));
                     newInfo = (byte)(newInfo | (byte)(currentInfo & 15));
                     if ((newInfo & 15) == (oldInfo & 15)) {
                        currentPositions.put(targetPosBlockIndex, newInfo);
                     } else {
                        BlockState targetBlockState = this.getBlock(world, flowTargetPos, blockStateCache, targetPosBlockIndex);
                        if (this.canPassThrough(
                           world, targetFluid, currentPos, currentState, flowDirection, flowTargetPos, targetBlockState, targetBlockState.getFluidState()
                        )) {
                           currentPositions.put(targetPosBlockIndex, newInfo);
                           if (this.isHoleBelow(world, holeCache, targetPosBlockIndex, flowTargetPos, targetBlockState)) {
                              holeAccess |= (byte)(currentInfo & 15);
                           }
                        }
                     }
                  }
               }
            }
         }

         Byte2ByteOpenHashMap tmp = prevPositions;
         prevPositions = currentPositions;
         currentPositions = tmp;
         currentPositions.clear();
      }

      if (holeAccess != 0) {
         this.removeDirectionsWithoutHoleAccess(holeAccess, flowResultByDirection);
      }
   }

   private static int getNumIndicesFromRadius(int radius) {
      return (radius + 1) * (2 * radius + 1);
   }

   private static byte indexFromDiamondXZOffset(BlockPos originPos, BlockPos offsetPos, int radius) {
      int xOffset = offsetPos.getX() - originPos.getX();
      int zOffset = offsetPos.getZ() - originPos.getZ();
      int row = (xOffset + zOffset + radius) / 2;
      int column = xOffset - zOffset + radius;
      int rowLength = 2 * radius + 1;
      return (byte)(row * rowLength + column);
   }

   private BlockState getBlock(Level world, BlockPos pos, BlockState[] blockStateCache, int key) {
      BlockState blockState = blockStateCache[key];
      if (blockState == null) {
         blockState = world.getBlockState(pos);
         blockStateCache[key] = blockState;
      }

      return blockState;
   }

   private void removeDirectionsWithoutHoleAccess(byte holeAccess, Map<Direction, FluidState> flowResultByDirection) {
      for (int i = 0; i < DirectionConstants.HORIZONTAL.length; i++) {
         if ((holeAccess & 1 << i) == 0) {
            flowResultByDirection.remove(DirectionConstants.HORIZONTAL[i]);
         }
      }
   }

   private boolean canMaybeFlowIntoBlock(Level world, BlockState blockState, BlockPos flowTargetPos) {
      return canHoldFluid(world, flowTargetPos, blockState, this.getSource());
   }

   private boolean isHoleBelow(LevelReader world, Byte2BooleanOpenHashMap holeCache, byte key, BlockPos flowTargetPos, BlockState targetBlockState) {
      if (holeCache.get(key)) {
         return true;
      }

      BlockPos downPos = flowTargetPos.below();
      BlockState downBlock = world.getBlockState(downPos);
      boolean holeFound = this.isWaterHole(world, flowTargetPos, targetBlockState, downPos, downBlock);
      holeCache.put(key, holeFound);
      return holeFound;
   }

   protected abstract int getSlopeFindDistance(LevelReader var1);

   private int sourceNeighborCount(LevelReader level, BlockPos pos) {
      int i = 0;

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         if (this.isSourceBlockOfThisType(level.getFluidState(pos.relative(direction)))) {
            i++;
         }
      }

      return i;
   }

   protected Map<Direction, FluidState> getSpread(ServerLevel level, BlockPos pos, BlockState state) {
      int searchRadius = this.getSlopeFindDistance(level) + 1;
      int numIndicesFromRadius = getNumIndicesFromRadius(searchRadius);
      Map<Direction, FluidState> map = Maps.newEnumMap(Direction.class);
      if (numIndicesFromRadius > 256) {
         int i = 1000;
         FlowingFluid.SpreadContext spreadContext = null;

         for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction);
            BlockState blockState = level.getBlockStateIfLoaded(blockPos);
            if (blockState != null) {
               FluidState fluidState = blockState.getFluidState();
               if (this.canMaybePassThrough(level, pos, state, direction, blockPos, blockState, fluidState)) {
                  FluidState newLiquid = this.getLiquidFromSurroundings(level, blockPos, blockState, direction);
                  if (canHoldSpecificFluid(level, blockPos, blockState, newLiquid.getType())) {
                     if (spreadContext == null) {
                        spreadContext = new FlowingFluid.SpreadContext(level, pos);
                     }

                     int i1;
                     if (spreadContext.isHole(blockPos)) {
                        i1 = 0;
                     } else {
                        i1 = this.getSlopeDistance(level, blockPos, 1, direction.getOpposite(), blockState, spreadContext);
                     }

                     if (i1 < i) {
                        map.clear();
                     }

                     if (i1 <= i) {
                        if (fluidState.canBeReplacedWith(level, blockPos, newLiquid.getType(), direction)) {
                           map.put(direction, newLiquid);
                        }

                        i = i1;
                     }
                  }
               }
            }
         }
      }

      BlockState[] blockStateCache = new BlockState[numIndicesFromRadius];
      Direction onlyPossibleFlowDirection = null;
      BlockPos onlyBlockPos = null;
      BlockState onlyBlockState = null;

      for (Direction flowDirection : DirectionConstants.HORIZONTAL) {
         BlockPos flowTargetPos = pos.relative(flowDirection);
         BlockState flowTargetBlock = level.getBlockStateIfLoaded(flowTargetPos);
         if (flowTargetBlock != null) {
            byte blockIndex = indexFromDiamondXZOffset(pos, flowTargetPos, searchRadius);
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
         FluidState onlyFluidState = onlyBlockState.getFluidState();
         if (this.canMaybePassThrough(level, pos, state, onlyPossibleFlowDirection, onlyBlockPos, onlyBlockState, onlyFluidState)) {
            FluidState targetNewFluidState = this.getNewLiquid(level, onlyBlockPos, onlyBlockState);
            if (canHoldSpecificFluid(level, onlyBlockPos, onlyBlockState, targetNewFluidState.getType())
               && onlyFluidState.canBeReplacedWith(level, onlyBlockPos, targetNewFluidState.getType(), onlyPossibleFlowDirection)) {
               map.put(onlyPossibleFlowDirection, targetNewFluidState);
            }
         }
      }

      return map;
   }

   private static boolean canHoldAnyFluid(BlockState state) {
      return state.canHoldFluid;
   }

   private static boolean canHoldFluid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return canHoldAnyFluid(state) && canHoldSpecificFluid(level, pos, state, fluid);
   }

   private static boolean canHoldSpecificFluid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return !(state.getBlock() instanceof LiquidBlockContainer liquidBlockContainer && !liquidBlockContainer.canPlaceLiquid(null, level, pos, state, fluid));
   }

   protected abstract int getDropOff(LevelReader var1);

   protected int getSpreadDelay(Level level, BlockPos pos, FluidState currentState, FluidState newState) {
      return this.getTickDelay(level);
   }

   @Override
   public void tick(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
      if (!fluidState.isSource()) {
         FluidState newLiquid = this.getNewLiquid(level, pos, state);
         if (newLiquid.isEmpty()) {
            fluidState = newLiquid;
            state = Blocks.AIR.defaultBlockState();
            FluidLevelChangeEvent event = CraftEventFactory.callFluidLevelChangeEvent(level, pos, state);
            if (event.isCancelled()) {
               return;
            }

            state = ((CraftBlockData)event.getNewData()).getState();
            level.setBlock(pos, state, 3);
         } else if (newLiquid != fluidState) {
            int spreadDelay = this.getSpreadDelay(level, pos, fluidState, newLiquid);
            fluidState = newLiquid;
            state = newLiquid.createLegacyBlock();
            FluidLevelChangeEvent event = CraftEventFactory.callFluidLevelChangeEvent(level, pos, state);
            if (event.isCancelled()) {
               return;
            }

            state = ((CraftBlockData)event.getNewData()).getState();
            level.setBlock(pos, state, 3);
            level.scheduleTick(pos, newLiquid.getType(), spreadDelay);
         }
      }

      this.spread(level, pos, state, fluidState);
   }

   protected static int getLegacyLevel(FluidState state) {
      return state.isSource() ? 0 : 8 - Math.min(state.getAmount(), 8) + (state.getValue(FALLING) ? 8 : 0);
   }

   private static boolean hasSameAbove(FluidState fluidState, BlockGetter level, BlockPos pos) {
      return fluidState.getType().isSame(level.getFluidState(pos.above()).getType());
   }

   @Override
   public float getHeight(FluidState state, BlockGetter level, BlockPos pos) {
      return hasSameAbove(state, level, pos) ? 1.0F : state.getOwnHeight();
   }

   @Override
   public float getOwnHeight(FluidState state) {
      return state.getAmount() / 9.0F;
   }

   @Override
   public abstract int getAmount(FluidState var1);

   @Override
   public VoxelShape getShape(FluidState state, BlockGetter level, BlockPos pos) {
      return state.getAmount() == 9 && hasSameAbove(state, level, pos)
         ? Shapes.block()
         : this.shapes.computeIfAbsent(state, fluidState -> Shapes.box(0.0, 0.0, 0.0, 1.0, fluidState.getHeight(level, pos), 1.0));
   }

   record BlockStatePairKey(BlockState first, BlockState second, Direction direction) {
      @Override
      public boolean equals(Object object) {
         return object instanceof FlowingFluid.BlockStatePairKey blockStatePairKey
            && this.first == blockStatePairKey.first
            && this.second == blockStatePairKey.second
            && this.direction == blockStatePairKey.direction;
      }

      @Override
      public int hashCode() {
         int i = System.identityHashCode(this.first);
         i = 31 * i + System.identityHashCode(this.second);
         return 31 * i + this.direction.hashCode();
      }
   }

   protected class SpreadContext {
      private final BlockGetter level;
      private final BlockPos origin;
      private final Short2ObjectMap<BlockState> stateCache = new Short2ObjectOpenHashMap<>();
      private final Short2BooleanMap holeCache = new Short2BooleanOpenHashMap();

      SpreadContext(final BlockGetter level, final BlockPos origin) {
         this.level = level;
         this.origin = origin;
      }

      public BlockState getBlockState(BlockPos pos) {
         return this.getBlockState(pos, this.getCacheKey(pos));
      }

      @Nullable
      public BlockState getBlockStateIfLoaded(BlockPos pos) {
         return this.getBlockState(pos, this.getCacheKey(pos), false);
      }

      private BlockState getBlockState(BlockPos pos, short cacheKey) {
         return this.getBlockState(pos, cacheKey, true);
      }

      @Nullable
      private BlockState getBlockState(BlockPos pos, short packed, boolean load) {
         BlockState blockState = this.stateCache.get(packed);
         if (blockState == null) {
            blockState = load ? this.level.getBlockState(pos) : this.level.getBlockStateIfLoaded(pos);
            if (blockState != null) {
               this.stateCache.put(packed, blockState);
            }
         }

         return blockState;
      }

      public boolean isHole(BlockPos pos) {
         short key = this.getCacheKey(pos);
         if (this.holeCache.containsKey(key)) {
            return this.holeCache.get(key);
         }

         BlockState blockState = this.stateCache.get(key);
         if (blockState == null) {
            blockState = this.level.getBlockState(pos);
            this.stateCache.put(key, blockState);
         }

         BlockPos belowPos = pos.below();
         short belowKey = this.getCacheKey(belowPos);
         BlockState belowState = this.stateCache.get(belowKey);
         if (belowState == null) {
            belowState = this.level.getBlockState(belowPos);
            this.stateCache.put(belowKey, belowState);
         }

         boolean result = FlowingFluid.this.isWaterHole(this.level, pos, blockState, belowPos, belowState);
         this.holeCache.put(key, result);
         return result;
      }

      private short getCacheKey(BlockPos pos) {
         int i = pos.getX() - this.origin.getX();
         int i1 = pos.getZ() - this.origin.getZ();
         return (short)((i + 128 & 0xFF) << 8 | i1 + 128 & 0xFF);
      }
   }
}
