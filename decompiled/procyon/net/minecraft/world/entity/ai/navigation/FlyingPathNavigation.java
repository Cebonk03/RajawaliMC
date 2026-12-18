// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.navigation;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;

public class FlyingPathNavigation extends PathNavigation
{
    private static final NodeEvaluatorGenerator nodeEvaluatorGenerator;
    
    public FlyingPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }
    
    @Override
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        super.nodeEvaluator = new FlyNodeEvaluator();
        return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, FlyingPathNavigation.nodeEvaluatorGenerator) : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
    }
    
    @Override
    protected boolean canMoveDirectly(final Vec3 currentPos, final Vec3 nextPos) {
        return PathNavigation.isClearForMovementBetween(super.mob, currentPos, nextPos, true);
    }
    
    @Override
    protected boolean canUpdatePath() {
        return (this.canFloat() && super.mob.isInLiquid()) || !super.mob.isPassenger();
    }
    
    @Override
    protected Vec3 getTempMobPos() {
        return super.mob.position();
    }
    
    @Override
    public Path createPath(final Entity entity, final int reachRange) {
        return this.createPath(entity.blockPosition(), entity, reachRange);
    }
    
    @Override
    public void tick() {
        ++super.tick;
        if (super.hasDelayedRecomputation) {
            this.recomputePath();
        }
        if (super.path != null && !super.path.isProcessed()) {
            return;
        }
        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.followThePath();
            }
            else if (super.path != null && !super.path.isDone()) {
                final Vec3 nextEntityPos = super.path.getNextEntityPos(super.mob);
                if (super.mob.getBlockX() == Mth.floor(nextEntityPos.x) && super.mob.getBlockY() == Mth.floor(nextEntityPos.y) && super.mob.getBlockZ() == Mth.floor(nextEntityPos.z)) {
                    super.path.advance();
                }
            }
            if (!this.isDone()) {
                final Vec3 nextEntityPos = super.path.getNextEntityPos(super.mob);
                super.mob.getMoveControl().setWantedPosition(nextEntityPos.x, nextEntityPos.y, nextEntityPos.z, super.speedModifier);
            }
        }
    }
    
    @Override
    public boolean isStableDestination(final BlockPos pos) {
        return super.level.getBlockState(pos).entityCanStandOn(super.level, pos, super.mob);
    }
    
    @Override
    public boolean canNavigateGround() {
        return false;
    }
    
    static {
        nodeEvaluatorGenerator = (nodeEvaluatorFeatures -> {
            final FlyNodeEvaluator nodeEvaluator = new FlyNodeEvaluator();
            nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
            nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
            nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
            nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
            return nodeEvaluator;
        });
    }
}
