// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import java.util.stream.Stream;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import java.util.Iterator;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.Comparator;
import java.util.Objects;
import net.minecraft.core.Direction;
import com.google.common.collect.Lists;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.Brain;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Function;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import java.util.function.ToIntFunction;
import net.minecraft.world.entity.PathfinderMob;

public class PrepareRamNearestTarget<E extends PathfinderMob> extends Behavior<E>
{
    public static final int TIME_OUT_DURATION = 160;
    private final ToIntFunction<E> getCooldownOnFail;
    private final int minRamDistance;
    private final int maxRamDistance;
    private final float walkSpeed;
    private final TargetingConditions ramTargeting;
    private final int ramPrepareTime;
    private final Function<E, SoundEvent> getPrepareRamSound;
    private Optional<Long> reachedRamPositionTimestamp;
    private Optional<RamCandidate> ramCandidate;
    
    public PrepareRamNearestTarget(final ToIntFunction<E> getCooldownOnFail, final int minRamDistance, final int maxRamDistance, final float walkSpeed, final TargetingConditions ramTargeting, final int ramPrepareTime, final Function<E, SoundEvent> getPrepareRamSound) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.RAM_TARGET, MemoryStatus.VALUE_ABSENT), 160);
        this.reachedRamPositionTimestamp = Optional.empty();
        this.ramCandidate = Optional.empty();
        this.getCooldownOnFail = getCooldownOnFail;
        this.minRamDistance = minRamDistance;
        this.maxRamDistance = maxRamDistance;
        this.walkSpeed = walkSpeed;
        this.ramTargeting = ramTargeting;
        this.ramPrepareTime = ramPrepareTime;
        this.getPrepareRamSound = getPrepareRamSound;
    }
    
    @Override
    protected void start(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).flatMap(nearestVisibleLivingEntities -> nearestVisibleLivingEntities.findClosest(livingEntity -> this.ramTargeting.test(level, entity, livingEntity))).map(livingEntity -> {
            final EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, livingEntity, (livingEntity instanceof ServerPlayer) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
            if (event.isCancelled() || event.getTarget() == null) {
                return null;
            }
            else {
                livingEntity = ((CraftLivingEntity)event.getTarget()).getHandle();
                return livingEntity;
            }
        }).ifPresent(entity1 -> this.chooseRamPosition(entity, entity1));
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        if (!brain.hasMemoryValue(MemoryModuleType.RAM_TARGET)) {
            level.broadcastEntityEvent(entity, (byte)59);
            brain.setMemory(MemoryModuleType.RAM_COOLDOWN_TICKS, this.getCooldownOnFail.applyAsInt(entity));
        }
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final PathfinderMob entity, final long gameTime) {
        return this.ramCandidate.isPresent() && this.ramCandidate.get().getTarget().isAlive();
    }
    
    @Override
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
        if (!this.ramCandidate.isEmpty()) {
            owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.ramCandidate.get().getStartPosition(), this.walkSpeed, 0));
            owner.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(this.ramCandidate.get().getTarget(), true));
            final boolean flag = !this.ramCandidate.get().getTarget().blockPosition().equals(this.ramCandidate.get().getTargetPosition());
            if (flag) {
                level.broadcastEntityEvent(owner, (byte)59);
                owner.getNavigation().stop();
                this.chooseRamPosition(owner, this.ramCandidate.get().target);
            }
            else {
                final BlockPos blockPos = owner.blockPosition();
                if (blockPos.equals(this.ramCandidate.get().getStartPosition())) {
                    level.broadcastEntityEvent(owner, (byte)58);
                    if (this.reachedRamPositionTimestamp.isEmpty()) {
                        this.reachedRamPositionTimestamp = Optional.of(gameTime);
                    }
                    if (gameTime - this.reachedRamPositionTimestamp.get() >= this.ramPrepareTime) {
                        owner.getBrain().setMemory(MemoryModuleType.RAM_TARGET, this.getEdgeOfBlock(blockPos, this.ramCandidate.get().getTargetPosition()));
                        level.playSound(null, owner, this.getPrepareRamSound.apply(owner), SoundSource.NEUTRAL, 1.0f, owner.getVoicePitch());
                        this.ramCandidate = Optional.empty();
                    }
                }
            }
        }
    }
    
    private Vec3 getEdgeOfBlock(final BlockPos pos, final BlockPos other) {
        final double d = 0.5;
        final double d2 = 0.5 * Mth.sign(other.getX() - pos.getX());
        final double d3 = 0.5 * Mth.sign(other.getZ() - pos.getZ());
        return Vec3.atBottomCenterOf(other).add(d2, 0.0, d3);
    }
    
    private Optional<BlockPos> calculateRammingStartPosition(final PathfinderMob pathfinder, final LivingEntity entity) {
        final BlockPos blockPos = entity.blockPosition();
        if (!this.isWalkableBlock(pathfinder, blockPos)) {
            return Optional.empty();
        }
        final List<BlockPos> list = (List<BlockPos>)Lists.newArrayList();
        final BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            mutableBlockPos.set(blockPos);
            for (int i = 0; i < this.maxRamDistance; ++i) {
                if (!this.isWalkableBlock(pathfinder, mutableBlockPos.move(direction))) {
                    mutableBlockPos.move(direction.getOpposite());
                    break;
                }
            }
            if (mutableBlockPos.distManhattan(blockPos) >= this.minRamDistance) {
                list.add(mutableBlockPos.immutable());
            }
        }
        final PathNavigation navigation = pathfinder.getNavigation();
        final Stream<Object> stream = list.stream();
        final BlockPos blockPosition = pathfinder.blockPosition();
        Objects.requireNonNull(blockPosition);
        return stream.sorted((Comparator<? super BlockPos>)Comparator.comparingDouble((ToDoubleFunction<? super Object>)blockPosition::distSqr)).filter(pos -> {
            final Path path = navigation.createPath(pos, 0);
            return path != null && path.canReach();
        }).findFirst();
    }
    
    private boolean isWalkableBlock(final PathfinderMob pathfinder, final BlockPos pos) {
        return pathfinder.getNavigation().isStableDestination(pos) && pathfinder.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(pathfinder, pos)) == 0.0f;
    }
    
    private void chooseRamPosition(final PathfinderMob pathfinder, final LivingEntity entity) {
        this.reachedRamPositionTimestamp = Optional.empty();
        this.ramCandidate = this.calculateRammingStartPosition(pathfinder, entity).map(blockPos -> new RamCandidate(blockPos, entity.blockPosition(), entity));
    }
    
    public static class RamCandidate
    {
        private final BlockPos startPosition;
        private final BlockPos targetPosition;
        final LivingEntity target;
        
        public RamCandidate(final BlockPos startPosition, final BlockPos targetPosition, final LivingEntity target) {
            this.startPosition = startPosition;
            this.targetPosition = targetPosition;
            this.target = target;
        }
        
        public BlockPos getStartPosition() {
            return this.startPosition;
        }
        
        public BlockPos getTargetPosition() {
            return this.targetPosition;
        }
        
        public LivingEntity getTarget() {
            return this.target;
        }
    }
}
