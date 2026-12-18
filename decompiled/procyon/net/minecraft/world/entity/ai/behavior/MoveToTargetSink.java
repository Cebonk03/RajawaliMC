// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.ai.Brain;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Mob;

public class MoveToTargetSink extends Behavior<Mob>
{
    private static final int MAX_COOLDOWN_BEFORE_RETRYING = 40;
    private int remainingCooldown;
    private Path path;
    private BlockPos lastTargetPos;
    private float speedModifier;
    private boolean finishedProcessing;
    
    public MoveToTargetSink() {
        this(150, 250);
    }
    
    public MoveToTargetSink(final int minDuration, final int maxDuration) {
        super(ImmutableMap.of(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED, (MemoryModuleType<Long>)MemoryModuleType.PATH, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<Long>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT), minDuration, maxDuration);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Mob owner) {
        if (this.remainingCooldown > 0) {
            --this.remainingCooldown;
            return false;
        }
        final Brain<?> brain = owner.getBrain();
        final WalkTarget walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
        final boolean flag = this.reachedTarget(owner, walkTarget);
        if (!UniverseConfig.enableAsynchronousPathfinding && !flag && this.tryComputePath(owner, walkTarget, level.getGameTime())) {
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            return true;
        }
        if (UniverseConfig.enableAsynchronousPathfinding && !flag) {
            return true;
        }
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        if (flag) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
        return false;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Mob entity, final long gameTime) {
        if (UniverseConfig.enableAsynchronousPathfinding && !this.finishedProcessing) {
            return true;
        }
        if (this.path != null && this.lastTargetPos != null) {
            final Optional<WalkTarget> memory = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
            final boolean flag = memory.map((Function<? super WalkTarget, ? extends Boolean>)MoveToTargetSink::isWalkTargetSpectator).orElse(false);
            final PathNavigation navigation = entity.getNavigation();
            return !navigation.isDone() && memory.isPresent() && !this.reachedTarget(entity, memory.get()) && !flag;
        }
        return false;
    }
    
    @Override
    protected void stop(final ServerLevel level, final Mob entity, final long gameTime) {
        if (entity.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) && !this.reachedTarget(entity, entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get()) && entity.getNavigation().isStuck()) {
            this.remainingCooldown = level.getRandom().nextInt(40);
        }
        entity.getNavigation().stop();
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.PATH);
        this.path = null;
    }
    
    @Override
    protected void start(final ServerLevel level, final Mob entity, final long gameTime) {
        if (UniverseConfig.enableAsynchronousPathfinding) {
            final WalkTarget walkTarget = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get();
            this.finishedProcessing = false;
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            this.path = this.computePath(entity, walkTarget);
            return;
        }
        entity.getBrain().setMemory(MemoryModuleType.PATH, this.path);
        entity.getNavigation().moveTo(this.path, this.speedModifier);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Mob owner, final long gameTime) {
        if (!UniverseConfig.enableAsynchronousPathfinding) {
            final Path path = owner.getNavigation().getPath();
            final Brain<?> brain = owner.getBrain();
            if (this.path != path) {
                this.path = path;
                brain.setMemory(MemoryModuleType.PATH, path);
            }
            if (path != null && this.lastTargetPos != null) {
                final WalkTarget walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
                if (walkTarget.getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0 && this.tryComputePath(owner, walkTarget, level.getGameTime())) {
                    this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
                    this.start(level, owner, gameTime);
                }
            }
            return;
        }
        if (this.path != null && !this.path.isProcessed()) {
            return;
        }
        if (!this.finishedProcessing) {
            this.finishedProcessing = true;
            final Brain<?> brain2 = owner.getBrain();
            final boolean canReach = this.path != null && this.path.canReach();
            if (canReach) {
                brain2.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            }
            else if (!brain2.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
                brain2.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, gameTime);
            }
            if (!canReach) {
                final Optional<WalkTarget> walkTarget2 = brain2.getMemory(MemoryModuleType.WALK_TARGET);
                if (walkTarget2.isEmpty()) {
                    return;
                }
                final BlockPos blockPos = walkTarget2.get().getTarget().currentBlockPosition();
                final Vec3 vec3 = DefaultRandomPos.getPosTowards((PathfinderMob)owner, 10, 7, Vec3.atBottomCenterOf(blockPos), 1.5707963705062866);
                if (vec3 != null) {
                    this.path = owner.getNavigation().createPath(vec3.x, vec3.y, vec3.z, 0);
                    this.finishedProcessing = false;
                    return;
                }
            }
            owner.getBrain().setMemory(MemoryModuleType.PATH, this.path);
            owner.getNavigation().moveTo(this.path, this.speedModifier);
        }
        final Path path = owner.getNavigation().getPath();
        final Brain<?> brain = owner.getBrain();
        if (path != null && this.lastTargetPos != null && brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            final WalkTarget walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
            if (walkTarget.getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0) {
                this.start(level, owner, gameTime);
            }
        }
    }
    
    private Path computePath(final Mob entity, final WalkTarget walkTarget) {
        final BlockPos blockPos = walkTarget.getTarget().currentBlockPosition();
        this.speedModifier = walkTarget.getSpeedModifier();
        if (this.reachedTarget(entity, walkTarget)) {
            entity.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
        return entity.getNavigation().createPath(blockPos, 0);
    }
    
    private boolean tryComputePath(final Mob mob, final WalkTarget target, final long time) {
        final BlockPos blockPos = target.getTarget().currentBlockPosition();
        this.path = mob.getNavigation().createPath(blockPos, 0);
        this.speedModifier = target.getSpeedModifier();
        final Brain<?> brain = mob.getBrain();
        if (this.reachedTarget(mob, target)) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
        else {
            final boolean flag = this.path != null && this.path.canReach();
            if (flag) {
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            }
            else if (!brain.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
                brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, time);
            }
            if (this.path != null) {
                return true;
            }
            final Vec3 posTowards = DefaultRandomPos.getPosTowards((PathfinderMob)mob, 10, 7, Vec3.atBottomCenterOf(blockPos), 1.5707963705062866);
            if (posTowards != null) {
                this.path = mob.getNavigation().createPath(posTowards.x, posTowards.y, posTowards.z, 0);
                return this.path != null;
            }
        }
        return false;
    }
    
    private boolean reachedTarget(final Mob mob, final WalkTarget target) {
        return target.getTarget().currentBlockPosition().distManhattan(mob.blockPosition()) <= target.getCloseEnoughDist();
    }
    
    private static boolean isWalkTargetSpectator(final WalkTarget walkTarget) {
        final PositionTracker target = walkTarget.getTarget();
        if (target instanceof final EntityTracker entityTracker) {
            if (entityTracker.getEntity().isSpectator()) {
                return true;
            }
        }
        return false;
    }
}
