/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.universeprojects.config.UniverseConfig;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class MoveToTargetSink
extends Behavior<Mob> {
    private static final int MAX_COOLDOWN_BEFORE_RETRYING = 40;
    private int remainingCooldown;
    private @Nullable Path path;
    private @Nullable BlockPos lastTargetPos;
    private float speedModifier;
    private boolean finishedProcessing;
    private static transient /* synthetic */ String iohmGlsDoI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MoveToTargetSink() {
        this(150, 250);
    }

    public MoveToTargetSink(int minDuration, int maxDuration) {
        super(ImmutableMap.of(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED, MemoryModuleType.PATH, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_PRESENT), minDuration, maxDuration);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Mob owner) {
        if (this.remainingCooldown > 0) {
            --this.remainingCooldown;
            return false;
        }
        Brain<?> brain = owner.getBrain();
        WalkTarget walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).get();
        boolean flag = this.reachedTarget(owner, walkTarget);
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
    protected boolean canStillUse(ServerLevel level, Mob entity, long gameTime) {
        if (UniverseConfig.enableAsynchronousPathfinding && !this.finishedProcessing) {
            return true;
        }
        if (this.path != null && this.lastTargetPos != null) {
            Optional<WalkTarget> memory = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
            boolean flag = memory.map(MoveToTargetSink::isWalkTargetSpectator).orElse(false);
            PathNavigation navigation = entity.getNavigation();
            return !navigation.isDone() && memory.isPresent() && !this.reachedTarget(entity, memory.get()) && !flag;
        }
        return false;
    }

    @Override
    protected void stop(ServerLevel level, Mob entity, long gameTime) {
        if (entity.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) && !this.reachedTarget(entity, entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get()) && entity.getNavigation().isStuck()) {
            this.remainingCooldown = level.getRandom().nextInt(40);
        }
        entity.getNavigation().stop();
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.PATH);
        this.path = null;
    }

    @Override
    protected void start(ServerLevel level, Mob entity, long gameTime) {
        if (UniverseConfig.enableAsynchronousPathfinding) {
            WalkTarget walkTarget = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get();
            this.finishedProcessing = false;
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            this.path = this.computePath(entity, walkTarget);
            return;
        }
        entity.getBrain().setMemory(MemoryModuleType.PATH, this.path);
        entity.getNavigation().moveTo(this.path, (double)this.speedModifier);
    }

    @Override
    protected void tick(ServerLevel level, Mob owner, long gameTime) {
        WalkTarget walkTarget;
        if (UniverseConfig.enableAsynchronousPathfinding) {
            Optional<WalkTarget> walkTarget2;
            if (this.path != null && !this.path.isProcessed()) {
                return;
            }
            if (!this.finishedProcessing) {
                boolean canReach;
                this.finishedProcessing = true;
                Brain<Long> brain = owner.getBrain();
                boolean bl = canReach = this.path != null && this.path.canReach();
                if (canReach) {
                    brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
                } else if (!brain.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
                    brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, gameTime);
                }
                if (!canReach) {
                    walkTarget2 = brain.getMemory(MemoryModuleType.WALK_TARGET);
                    if (walkTarget2.isEmpty()) {
                        return;
                    }
                    BlockPos blockPos = ((WalkTarget)walkTarget2.get()).getTarget().currentBlockPosition();
                    Vec3 vec3 = DefaultRandomPos.getPosTowards((PathfinderMob)owner, 10, 7, Vec3.atBottomCenterOf(blockPos), 1.5707963705062866);
                    if (vec3 != null) {
                        this.path = owner.getNavigation().createPath(vec3.x, vec3.y, vec3.z, 0);
                        this.finishedProcessing = false;
                        return;
                    }
                }
                owner.getBrain().setMemory(MemoryModuleType.PATH, this.path);
                owner.getNavigation().moveTo(this.path, (double)this.speedModifier);
            }
            Path path = owner.getNavigation().getPath();
            Brain<WalkTarget> brain = owner.getBrain();
            if (path != null && this.lastTargetPos != null && brain.hasMemoryValue(MemoryModuleType.WALK_TARGET) && ((WalkTarget)((Object)(walkTarget2 = brain.getMemory(MemoryModuleType.WALK_TARGET).get()))).getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0) {
                this.start(level, owner, gameTime);
            }
            return;
        }
        Path path = owner.getNavigation().getPath();
        Brain<?> brain = owner.getBrain();
        if (this.path != path) {
            this.path = path;
            brain.setMemory(MemoryModuleType.PATH, path);
        }
        if (path != null && this.lastTargetPos != null && (walkTarget = brain.getMemory(MemoryModuleType.WALK_TARGET).get()).getTarget().currentBlockPosition().distSqr(this.lastTargetPos) > 4.0 && this.tryComputePath(owner, walkTarget, level.getGameTime())) {
            this.lastTargetPos = walkTarget.getTarget().currentBlockPosition();
            this.start(level, owner, gameTime);
        }
    }

    private @Nullable Path computePath(Mob entity, WalkTarget walkTarget) {
        BlockPos blockPos = walkTarget.getTarget().currentBlockPosition();
        this.speedModifier = walkTarget.getSpeedModifier();
        if (this.reachedTarget(entity, walkTarget)) {
            entity.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
        return entity.getNavigation().createPath(blockPos, 0);
    }

    private boolean tryComputePath(Mob mob, WalkTarget target, long time) {
        BlockPos blockPos = target.getTarget().currentBlockPosition();
        this.path = mob.getNavigation().createPath(blockPos, 0);
        this.speedModifier = target.getSpeedModifier();
        Brain<Long> brain = mob.getBrain();
        if (this.reachedTarget(mob, target)) {
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        } else {
            boolean flag;
            boolean bl = flag = this.path != null && this.path.canReach();
            if (flag) {
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            } else if (!brain.hasMemoryValue(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)) {
                brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, time);
            }
            if (this.path != null) {
                return true;
            }
            Vec3 posTowards = DefaultRandomPos.getPosTowards((PathfinderMob)mob, 10, 7, Vec3.atBottomCenterOf(blockPos), 1.5707963705062866);
            if (posTowards != null) {
                this.path = mob.getNavigation().createPath(posTowards.x, posTowards.y, posTowards.z, 0);
                return this.path != null;
            }
        }
        return false;
    }

    private boolean reachedTarget(Mob mob, WalkTarget target) {
        return target.getTarget().currentBlockPosition().distManhattan(mob.blockPosition()) <= target.getCloseEnoughDist();
    }

    private static boolean isWalkTargetSpectator(WalkTarget walkTarget) {
        EntityTracker entityTracker;
        PositionTracker positionTracker = walkTarget.getTarget();
        return positionTracker instanceof EntityTracker && (entityTracker = (EntityTracker)positionTracker).getEntity().isSpectator();
    }
}

