// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import org.apache.commons.lang3.function.TriConsumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import java.util.Collection;
import java.util.HashSet;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.ChestType;
import java.util.stream.Stream;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Position;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.Container;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.GlobalPos;
import java.util.Set;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;

public class TransportItemsBetweenContainers extends Behavior<PathfinderMob>
{
    public static final int TARGET_INTERACTION_TIME = 60;
    private static final int VISITED_POSITIONS_MEMORY_TIME = 6000;
    private static final int TRANSPORTED_ITEM_MAX_STACK_SIZE = 16;
    private static final int MAX_VISITED_POSITIONS = 10;
    private static final int MAX_UNREACHABLE_POSITIONS = 50;
    private static final int PASSENGER_MOB_TARGET_SEARCH_DISTANCE = 1;
    private static final int IDLE_COOLDOWN = 140;
    private static final double CLOSE_ENOUGH_TO_START_QUEUING_DISTANCE = 3.0;
    private static final double CLOSE_ENOUGH_TO_START_INTERACTING_WITH_TARGET_DISTANCE = 0.5;
    private static final double CLOSE_ENOUGH_TO_START_INTERACTING_WITH_TARGET_PATH_END_DISTANCE = 1.0;
    private static final double CLOSE_ENOUGH_TO_CONTINUE_INTERACTING_WITH_TARGET = 2.0;
    private final float speedModifier;
    private final int horizontalSearchDistance;
    private final int verticalSearchDistance;
    private final Predicate<BlockState> sourceBlockType;
    private final Predicate<BlockState> destinationBlockType;
    private final Predicate<TransportItemTarget> shouldQueueForTarget;
    private final Consumer<PathfinderMob> onStartTravelling;
    private final Map<ContainerInteractionState, OnTargetReachedInteraction> onTargetInteractionActions;
    private TransportItemTarget target;
    private TransportItemState state;
    private ContainerInteractionState interactionState;
    private int ticksSinceReachingTarget;
    
    public TransportItemsBetweenContainers(final float speedModifier, final Predicate<BlockState> sourceBlockType, final Predicate<BlockState> destinationBlockType, final int horizontalSearchDistance, final int verticalSearchDistance, final Map<ContainerInteractionState, OnTargetReachedInteraction> onTargetInteractionActions, final Consumer<PathfinderMob> onStartTravelling, final Predicate<TransportItemTarget> shouldQueueForTarget) {
        super(ImmutableMap.of(MemoryModuleType.VISITED_BLOCK_POSITIONS, MemoryStatus.REGISTERED, MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS, MemoryStatus.REGISTERED, (MemoryModuleType<Set<GlobalPos>>)MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Set<GlobalPos>>)MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT));
        this.target = null;
        this.speedModifier = speedModifier;
        this.sourceBlockType = sourceBlockType;
        this.destinationBlockType = destinationBlockType;
        this.horizontalSearchDistance = horizontalSearchDistance;
        this.verticalSearchDistance = verticalSearchDistance;
        this.onStartTravelling = onStartTravelling;
        this.shouldQueueForTarget = shouldQueueForTarget;
        this.onTargetInteractionActions = onTargetInteractionActions;
        this.state = TransportItemState.TRAVELLING;
    }
    
    @Override
    protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        final PathNavigation navigation = entity.getNavigation();
        if (navigation instanceof final GroundPathNavigation groundPathNavigation) {
            groundPathNavigation.setCanPathToTargetsBelowSurface(true);
        }
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob owner) {
        return !owner.isLeashed();
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        return entity.getBrain().getMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS).isEmpty() && !entity.isPanicking() && !entity.isLeashed();
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    @Override
    protected void tick(final ServerLevel level, final PathfinderMob owner, final long gameTime) {
        final boolean flag = this.updateInvalidTarget(level, owner);
        if (this.target == null) {
            this.stop(level, owner, gameTime);
        }
        else if (!flag) {
            if (this.state.equals(TransportItemState.QUEUING)) {
                this.onQueuingForTarget(this.target, level, owner);
            }
            if (this.state.equals(TransportItemState.TRAVELLING)) {
                this.onTravelToTarget(this.target, level, owner);
            }
            if (this.state.equals(TransportItemState.INTERACTING)) {
                this.onReachedTarget(this.target, level, owner);
            }
        }
    }
    
    private boolean updateInvalidTarget(final ServerLevel level, final PathfinderMob mob) {
        if (this.hasValidTarget(level, mob)) {
            return false;
        }
        this.stopTargetingCurrentTarget(mob);
        final Optional<TransportItemTarget> transportTarget = this.getTransportTarget(level, mob);
        if (transportTarget.isPresent()) {
            this.target = transportTarget.get();
            this.onStartTravelling(mob);
            this.setVisitedBlockPos(mob, level, this.target.pos);
            return true;
        }
        this.enterCooldownAfterNoMatchingTargetFound(mob);
        return true;
    }
    
    private void onQueuingForTarget(final TransportItemTarget target, final Level level, final PathfinderMob mob) {
        if (!this.isAnotherMobInteractingWithTarget(target, level)) {
            this.resumeTravelling(mob);
        }
    }
    
    protected void onTravelToTarget(final TransportItemTarget target, final Level level, final PathfinderMob mob) {
        if (this.isWithinTargetDistance(3.0, target, level, mob, this.getCenterPos(mob)) && this.isAnotherMobInteractingWithTarget(target, level)) {
            this.startQueuing(mob);
        }
        else if (this.isWithinTargetDistance(getInteractionRange(mob), target, level, mob, this.getCenterPos(mob))) {
            this.startOnReachedTargetInteraction(target, mob);
        }
        else {
            this.walkTowardsTarget(mob);
        }
    }
    
    private Vec3 getCenterPos(final PathfinderMob mob) {
        return this.setMiddleYPosition(mob, mob.position());
    }
    
    protected void onReachedTarget(final TransportItemTarget target, final Level level, final PathfinderMob mob) {
        if (!this.isWithinTargetDistance(2.0, target, level, mob, this.getCenterPos(mob))) {
            this.onStartTravelling(mob);
        }
        else {
            ++this.ticksSinceReachingTarget;
            this.onTargetInteraction(target, mob);
            if (this.ticksSinceReachingTarget >= 60) {
                this.doReachedTargetInteraction(mob, target.container, this::pickUpItems, (pathfinderMob, container) -> this.stopTargetingCurrentTarget(mob), this::putDownItem, (pathfinderMob, container) -> this.stopTargetingCurrentTarget(mob));
                this.onStartTravelling(mob);
            }
        }
    }
    
    private void startQueuing(final PathfinderMob mob) {
        this.stopInPlace(mob);
        this.setTransportingState(TransportItemState.QUEUING);
    }
    
    private void resumeTravelling(final PathfinderMob mob) {
        this.setTransportingState(TransportItemState.TRAVELLING);
        this.walkTowardsTarget(mob);
    }
    
    private void walkTowardsTarget(final PathfinderMob mob) {
        if (this.target != null) {
            BehaviorUtils.setWalkAndLookTargetMemories(mob, this.target.pos, this.speedModifier, 0);
        }
    }
    
    private void startOnReachedTargetInteraction(final TransportItemTarget target, final PathfinderMob mob) {
        this.doReachedTargetInteraction(mob, target.container, this.onReachedInteraction(ContainerInteractionState.PICKUP_ITEM), this.onReachedInteraction(ContainerInteractionState.PICKUP_NO_ITEM), this.onReachedInteraction(ContainerInteractionState.PLACE_ITEM), this.onReachedInteraction(ContainerInteractionState.PLACE_NO_ITEM));
        this.setTransportingState(TransportItemState.INTERACTING);
    }
    
    private void onStartTravelling(final PathfinderMob mob) {
        this.onStartTravelling.accept(mob);
        this.setTransportingState(TransportItemState.TRAVELLING);
        this.interactionState = null;
        this.ticksSinceReachingTarget = 0;
    }
    
    private BiConsumer<PathfinderMob, Container> onReachedInteraction(final ContainerInteractionState state) {
        return (pathfinderMob, container) -> this.setInteractionState(state);
    }
    
    private void setTransportingState(final TransportItemState state) {
        this.state = state;
    }
    
    private void setInteractionState(final ContainerInteractionState state) {
        this.interactionState = state;
    }
    
    private void onTargetInteraction(final TransportItemTarget target, final PathfinderMob mob) {
        mob.getBrain().setMemory((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(target.pos));
        this.stopInPlace(mob);
        if (this.interactionState != null) {
            Optional.ofNullable(this.onTargetInteractionActions.get(this.interactionState)).ifPresent(onTargetReachedInteraction -> onTargetReachedInteraction.accept(mob, target, this.ticksSinceReachingTarget));
        }
    }
    
    private void doReachedTargetInteraction(final PathfinderMob mob, final Container container, final BiConsumer<PathfinderMob, Container> pickupItem, final BiConsumer<PathfinderMob, Container> pickupNoItem, final BiConsumer<PathfinderMob, Container> placeItem, final BiConsumer<PathfinderMob, Container> placeNoItem) {
        if (isPickingUpItems(mob)) {
            if (matchesGettingItemsRequirement(container)) {
                pickupItem.accept(mob, container);
            }
            else {
                pickupNoItem.accept(mob, container);
            }
        }
        else if (matchesLeavingItemsRequirement(mob, container)) {
            placeItem.accept(mob, container);
        }
        else {
            placeNoItem.accept(mob, container);
        }
    }
    
    private Optional<TransportItemTarget> getTransportTarget(final ServerLevel level, final PathfinderMob mob) {
        final AABB targetSearchArea = this.getTargetSearchArea(mob);
        final Set<GlobalPos> visitedPositions = getVisitedPositions(mob);
        final Set<GlobalPos> unreachablePositions = getUnreachablePositions(mob);
        final List<ChunkPos> list = ChunkPos.rangeClosed(new ChunkPos(mob.blockPosition()), Math.floorDiv(this.getHorizontalSearchDistance(mob), 16) + 1).toList();
        TransportItemTarget transportItemTarget = null;
        double d = 3.4028234663852886E38;
        for (final ChunkPos chunkPos : list) {
            final LevelChunk chunkNow = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
            if (chunkNow != null) {
                for (final BlockEntity blockEntity : chunkNow.getBlockEntities().values()) {
                    if (blockEntity instanceof final ChestBlockEntity chestBlockEntity) {
                        final double d2 = chestBlockEntity.getBlockPos().distToCenterSqr(mob.position());
                        if (d2 >= d) {
                            continue;
                        }
                        final TransportItemTarget transportItemTarget2 = this.isTargetValidToPick(mob, level, chestBlockEntity, visitedPositions, unreachablePositions, targetSearchArea);
                        if (transportItemTarget2 == null) {
                            continue;
                        }
                        transportItemTarget = transportItemTarget2;
                        d = d2;
                    }
                }
            }
        }
        return (transportItemTarget == null) ? Optional.empty() : Optional.of(transportItemTarget);
    }
    
    private TransportItemTarget isTargetValidToPick(final PathfinderMob mob, final Level level, final BlockEntity blockEntity, final Set<GlobalPos> visitedPositions, final Set<GlobalPos> unreachablePositions, final AABB searchArea) {
        final BlockPos blockPos = blockEntity.getBlockPos();
        final boolean flag = searchArea.contains(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        if (!flag) {
            return null;
        }
        final TransportItemTarget transportItemTarget = TransportItemTarget.tryCreatePossibleTarget(blockEntity, level);
        if (transportItemTarget == null) {
            return null;
        }
        final boolean flag2 = this.isWantedBlock(mob, transportItemTarget.state) && !this.isPositionAlreadyVisited(visitedPositions, unreachablePositions, transportItemTarget, level) && !this.isContainerLocked(transportItemTarget) && CraftEventFactory.callTransporterValidateTarget(mob, level, transportItemTarget.pos);
        return flag2 ? transportItemTarget : null;
    }
    
    private boolean isContainerLocked(final TransportItemTarget target) {
        final BlockEntity blockEntity = target.blockEntity;
        if (blockEntity instanceof final BaseContainerBlockEntity baseContainerBlockEntity) {
            if (baseContainerBlockEntity.isLocked()) {
                return true;
            }
        }
        return false;
    }
    
    private boolean hasValidTarget(final Level level, final PathfinderMob mob) {
        final boolean flag = this.target != null && this.isWantedBlock(mob, this.target.state) && this.targetHasNotChanged(level, this.target);
        if (flag && !this.isTargetBlocked(level, this.target)) {
            if (!this.state.equals(TransportItemState.TRAVELLING)) {
                return true;
            }
            if (this.hasValidTravellingPath(level, this.target, mob)) {
                return true;
            }
            this.markVisitedBlockPosAsUnreachable(mob, level, this.target.pos);
        }
        return false;
    }
    
    private boolean hasValidTravellingPath(final Level level, final TransportItemTarget target, final PathfinderMob mob) {
        final Path path = (mob.getNavigation().getPath() == null) ? mob.getNavigation().createPath(target.pos, 0) : mob.getNavigation().getPath();
        final Vec3 positionToReachTargetFrom = this.getPositionToReachTargetFrom(path, mob);
        final boolean isWithinTargetDistance = this.isWithinTargetDistance(getInteractionRange(mob), target, level, mob, positionToReachTargetFrom);
        final boolean flag = path == null && !isWithinTargetDistance;
        return flag || this.targetIsReachableFromPosition(level, isWithinTargetDistance, positionToReachTargetFrom, target, mob);
    }
    
    private Vec3 getPositionToReachTargetFrom(final Path path, final PathfinderMob mob) {
        final boolean flag = path == null || path.getEndNode() == null;
        final Vec3 vec3 = flag ? mob.position() : path.getEndNode().asBlockPos().getBottomCenter();
        return this.setMiddleYPosition(mob, vec3);
    }
    
    private Vec3 setMiddleYPosition(final PathfinderMob mob, final Vec3 pos) {
        return pos.add(0.0, mob.getBoundingBox().getYsize() / 2.0, 0.0);
    }
    
    private boolean isTargetBlocked(final Level level, final TransportItemTarget target) {
        return ChestBlock.isChestBlockedAt(level, target.pos);
    }
    
    private boolean targetHasNotChanged(final Level level, final TransportItemTarget target) {
        return target.blockEntity.equals(level.getBlockEntity(target.pos));
    }
    
    private Stream<TransportItemTarget> getConnectedTargets(final TransportItemTarget target, final Level level) {
        if (target.state.getValueOrElse(ChestBlock.TYPE, ChestType.SINGLE) != ChestType.SINGLE) {
            final TransportItemTarget transportItemTarget = TransportItemTarget.tryCreatePossibleTarget(ChestBlock.getConnectedBlockPos(target.pos, target.state), level);
            return (transportItemTarget != null) ? Stream.of(new TransportItemTarget[] { target, transportItemTarget }) : Stream.of(target);
        }
        return Stream.of(target);
    }
    
    private AABB getTargetSearchArea(final PathfinderMob mob) {
        final int horizontalSearchDistance = this.getHorizontalSearchDistance(mob);
        return new AABB(mob.blockPosition()).inflate(horizontalSearchDistance, this.getVerticalSearchDistance(mob), horizontalSearchDistance);
    }
    
    private int getHorizontalSearchDistance(final PathfinderMob mob) {
        return mob.isPassenger() ? 1 : this.horizontalSearchDistance;
    }
    
    private int getVerticalSearchDistance(final PathfinderMob mob) {
        return mob.isPassenger() ? 1 : this.verticalSearchDistance;
    }
    
    private static Set<GlobalPos> getVisitedPositions(final PathfinderMob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of());
    }
    
    private static Set<GlobalPos> getUnreachablePositions(final PathfinderMob mob) {
        return mob.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
    }
    
    private boolean isPositionAlreadyVisited(final Set<GlobalPos> visitedPositions, final Set<GlobalPos> unreachablePositions, final TransportItemTarget target, final Level level) {
        return this.getConnectedTargets(target, level).map(transportItemTarget -> new GlobalPos(level.dimension(), transportItemTarget.pos)).anyMatch(globalPos -> visitedPositions.contains(globalPos) || unreachablePositions.contains(globalPos));
    }
    
    private static boolean hasFinishedPath(final PathfinderMob mob) {
        return mob.getNavigation().getPath() != null && mob.getNavigation().getPath().isDone();
    }
    
    protected void setVisitedBlockPos(final PathfinderMob mob, final Level level, final BlockPos pos) {
        final Set<GlobalPos> set = new HashSet<GlobalPos>(getVisitedPositions(mob));
        set.add(new GlobalPos(level.dimension(), pos));
        if (set.size() > 10) {
            this.enterCooldownAfterNoMatchingTargetFound(mob);
        }
        else {
            mob.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, set, 6000L);
        }
    }
    
    protected void markVisitedBlockPosAsUnreachable(final PathfinderMob mob, final Level level, final BlockPos pos) {
        final Set<GlobalPos> set = new HashSet<GlobalPos>(getVisitedPositions(mob));
        set.remove(new GlobalPos(level.dimension(), pos));
        final Set<GlobalPos> set2 = new HashSet<GlobalPos>(getUnreachablePositions(mob));
        set2.add(new GlobalPos(level.dimension(), pos));
        if (set2.size() > 50) {
            this.enterCooldownAfterNoMatchingTargetFound(mob);
        }
        else {
            mob.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, set, 6000L);
            mob.getBrain().setMemoryWithExpiry(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS, set2, 6000L);
        }
    }
    
    private boolean isWantedBlock(final PathfinderMob mob, final BlockState state) {
        return isPickingUpItems(mob) ? this.sourceBlockType.test(state) : this.destinationBlockType.test(state);
    }
    
    private static double getInteractionRange(final PathfinderMob mob) {
        return hasFinishedPath(mob) ? 1.0 : 0.5;
    }
    
    private boolean isWithinTargetDistance(final double distance, final TransportItemTarget target, final Level level, final PathfinderMob mob, final Vec3 pos) {
        final AABB boundingBox = mob.getBoundingBox();
        final AABB aabb = AABB.ofSize(pos, boundingBox.getXsize(), boundingBox.getYsize(), boundingBox.getZsize());
        return target.state.getCollisionShape(level, target.pos).bounds().inflate(distance, 0.5, distance).move(target.pos).intersects(aabb);
    }
    
    private boolean targetIsReachableFromPosition(final Level level, final boolean withinDistance, final Vec3 pos, final TransportItemTarget target, final PathfinderMob mob) {
        return withinDistance && this.canSeeAnyTargetSide(target, level, mob, pos);
    }
    
    private boolean canSeeAnyTargetSide(final TransportItemTarget target, final Level level, final PathfinderMob mob, final Vec3 pos) {
        final Vec3 center = target.pos.getCenter();
        return Direction.stream().map(direction -> center.add(0.5 * direction.getStepX(), 0.5 * direction.getStepY(), 0.5 * direction.getStepZ())).map(vec3 -> level.clip(new ClipContext(pos, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob))).anyMatch(blockHitResult -> blockHitResult.getType() == HitResult.Type.BLOCK && blockHitResult.getBlockPos().equals(target.pos));
    }
    
    private boolean isAnotherMobInteractingWithTarget(final TransportItemTarget target, final Level level) {
        return this.getConnectedTargets(target, level).anyMatch(this.shouldQueueForTarget);
    }
    
    private static boolean isPickingUpItems(final PathfinderMob mob) {
        return mob.getMainHandItem().isEmpty();
    }
    
    private static boolean matchesGettingItemsRequirement(final Container container) {
        return !container.isEmpty();
    }
    
    private static boolean matchesLeavingItemsRequirement(final PathfinderMob mob, final Container container) {
        return container.isEmpty() || hasItemMatchingHandItem(mob, container);
    }
    
    private static boolean hasItemMatchingHandItem(final PathfinderMob mob, final Container container) {
        final ItemStack mainHandItem = mob.getMainHandItem();
        for (final ItemStack itemStack : container) {
            if (ItemStack.isSameItem(itemStack, mainHandItem)) {
                return true;
            }
        }
        return false;
    }
    
    private void pickUpItems(final PathfinderMob mob, final Container container) {
        mob.setItemSlot(EquipmentSlot.MAINHAND, pickupItemFromContainer(container));
        mob.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        container.setChanged();
        this.clearMemoriesAfterMatchingTargetFound(mob);
    }
    
    private void putDownItem(final PathfinderMob mob, final Container container) {
        final ItemStack itemStack = addItemsToContainer(mob, container);
        container.setChanged();
        mob.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
        if (itemStack.isEmpty()) {
            this.clearMemoriesAfterMatchingTargetFound(mob);
        }
        else {
            this.stopTargetingCurrentTarget(mob);
        }
    }
    
    private static ItemStack pickupItemFromContainer(final Container container) {
        int i = 0;
        for (final ItemStack itemStack : container) {
            if (!itemStack.isEmpty()) {
                final int min = Math.min(itemStack.getCount(), 16);
                return container.removeItem(i, min);
            }
            ++i;
        }
        return ItemStack.EMPTY;
    }
    
    private static ItemStack addItemsToContainer(final PathfinderMob mob, final Container container) {
        int i = 0;
        final ItemStack mainHandItem = mob.getMainHandItem();
        for (final ItemStack itemStack : container) {
            if (itemStack.isEmpty()) {
                container.setItem(i, mainHandItem);
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(itemStack, mainHandItem) && itemStack.getCount() < itemStack.getMaxStackSize()) {
                final int i2 = itemStack.getMaxStackSize() - itemStack.getCount();
                final int min = Math.min(i2, mainHandItem.getCount());
                itemStack.setCount(itemStack.getCount() + min);
                mainHandItem.setCount(mainHandItem.getCount() - i2);
                container.setItem(i, itemStack);
                if (mainHandItem.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
            ++i;
        }
        return mainHandItem;
    }
    
    protected void stopTargetingCurrentTarget(final PathfinderMob mob) {
        this.ticksSinceReachingTarget = 0;
        this.target = null;
        mob.getNavigation().stop();
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }
    
    protected void clearMemoriesAfterMatchingTargetFound(final PathfinderMob mob) {
        this.stopTargetingCurrentTarget(mob);
        mob.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        mob.getBrain().eraseMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS);
    }
    
    private void enterCooldownAfterNoMatchingTargetFound(final PathfinderMob mob) {
        this.stopTargetingCurrentTarget(mob);
        mob.getBrain().setMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, 140);
        mob.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        mob.getBrain().eraseMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS);
    }
    
    @Override
    protected void stop(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        this.onStartTravelling(entity);
        final PathNavigation navigation = entity.getNavigation();
        if (navigation instanceof final GroundPathNavigation groundPathNavigation) {
            groundPathNavigation.setCanPathToTargetsBelowSurface(false);
        }
    }
    
    private void stopInPlace(final PathfinderMob entity) {
        entity.getNavigation().stop();
        entity.setXxa(0.0f);
        entity.setYya(0.0f);
        entity.setSpeed(0.0f);
        entity.setDeltaMovement(0.0, entity.getDeltaMovement().y, 0.0);
    }
    
    public enum ContainerInteractionState
    {
        PICKUP_ITEM, 
        PICKUP_NO_ITEM, 
        PLACE_ITEM, 
        PLACE_NO_ITEM;
    }
    
    public enum TransportItemState
    {
        TRAVELLING, 
        QUEUING, 
        INTERACTING;
    }
    
    record TransportItemTarget(BlockPos pos, Container container, BlockEntity blockEntity, BlockState state) {
        public static TransportItemTarget tryCreatePossibleTarget(final BlockEntity blockEntity, final Level level) {
            final BlockPos blockPos = blockEntity.getBlockPos();
            final BlockState blockState = blockEntity.getBlockState();
            final Container blockEntityContainer = getBlockEntityContainer(blockEntity, blockState, level, blockPos);
            return (blockEntityContainer != null) ? new TransportItemTarget(blockPos, blockEntityContainer, blockEntity, blockState) : null;
        }
        
        public static TransportItemTarget tryCreatePossibleTarget(final BlockPos pos, final Level level) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            return (blockEntity == null) ? null : tryCreatePossibleTarget(blockEntity, level);
        }
        
        private static Container getBlockEntityContainer(final BlockEntity blockEntity, final BlockState state, final Level level, final BlockPos pos) {
            final Block block = state.getBlock();
            if (block instanceof final ChestBlock chestBlock) {
                return ChestBlock.getContainer(chestBlock, state, level, pos, false);
            }
            Container container2;
            if (blockEntity instanceof final Container container3) {
                final Container container = container2 = container3;
            }
            else {
                container2 = null;
            }
            return container2;
        }
    }
    
    @FunctionalInterface
    public interface OnTargetReachedInteraction extends TriConsumer<PathfinderMob, TransportItemTarget, Integer>
    {
    }
}
