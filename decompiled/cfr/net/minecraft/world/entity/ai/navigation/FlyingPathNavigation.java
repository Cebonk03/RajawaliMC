/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.navigation;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class FlyingPathNavigation
extends PathNavigation {
    private static final NodeEvaluatorGenerator nodeEvaluatorGenerator = nodeEvaluatorFeatures -> {
        FlyNodeEvaluator nodeEvaluator = new FlyNodeEvaluator();
        nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
        nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
        nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
        nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
        return nodeEvaluator;
    };
    private static transient /* synthetic */ String KctaPEtpwg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FlyingPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new FlyNodeEvaluator();
        return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(this.nodeEvaluator, maxVisitedNodes, nodeEvaluatorGenerator) : new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected boolean canMoveDirectly(Vec3 currentPos, Vec3 nextPos) {
        return FlyingPathNavigation.isClearForMovementBetween(this.mob, currentPos, nextPos, true);
    }

    @Override
    protected boolean canUpdatePath() {
        return this.canFloat() && this.mob.isInLiquid() || !this.mob.isPassenger();
    }

    @Override
    protected Vec3 getTempMobPos() {
        return this.mob.position();
    }

    @Override
    public Path createPath(Entity entity, int reachRange) {
        return this.createPath(entity.blockPosition(), entity, reachRange);
    }

    @Override
    public void tick() {
        ++this.tick;
        if (this.hasDelayedRecomputation) {
            this.recomputePath();
        }
        if (this.path != null && !this.path.isProcessed()) {
            return;
        }
        if (!this.isDone()) {
            Vec3 nextEntityPos;
            if (this.canUpdatePath()) {
                this.followThePath();
            } else if (this.path != null && !this.path.isDone()) {
                nextEntityPos = this.path.getNextEntityPos(this.mob);
                if (this.mob.getBlockX() == Mth.floor(nextEntityPos.x) && this.mob.getBlockY() == Mth.floor(nextEntityPos.y) && this.mob.getBlockZ() == Mth.floor(nextEntityPos.z)) {
                    this.path.advance();
                }
            }
            if (!this.isDone()) {
                nextEntityPos = this.path.getNextEntityPos(this.mob);
                this.mob.getMoveControl().setWantedPosition(nextEntityPos.x, nextEntityPos.y, nextEntityPos.z, this.speedModifier);
            }
        }
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return this.level.getBlockState(pos).entityCanStandOn(this.level, pos, this.mob);
    }

    @Override
    public boolean canNavigateGround() {
        return false;
    }
}

