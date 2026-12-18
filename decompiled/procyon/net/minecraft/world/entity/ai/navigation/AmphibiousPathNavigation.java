// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.navigation;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;

public class AmphibiousPathNavigation extends PathNavigation
{
    private static final NodeEvaluatorGenerator nodeEvaluatorGenerator;
    
    public AmphibiousPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }
    
    @Override
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        super.nodeEvaluator = new AmphibiousNodeEvaluator(false);
        return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, AmphibiousPathNavigation.nodeEvaluatorGenerator) : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
    }
    
    @Override
    protected boolean canUpdatePath() {
        return true;
    }
    
    @Override
    protected Vec3 getTempMobPos() {
        return new Vec3(super.mob.getX(), super.mob.getY(0.5), super.mob.getZ());
    }
    
    @Override
    protected double getGroundY(final Vec3 pos) {
        return pos.y;
    }
    
    @Override
    protected boolean canMoveDirectly(final Vec3 currentPos, final Vec3 nextPos) {
        return super.mob.isInLiquid() && PathNavigation.isClearForMovementBetween(super.mob, currentPos, nextPos, false);
    }
    
    @Override
    public boolean isStableDestination(final BlockPos pos) {
        return !super.level.getBlockState(pos.below()).isAir();
    }
    
    @Override
    public void setCanFloat(final boolean canFloat) {
    }
    
    @Override
    public boolean canNavigateGround() {
        return true;
    }
    
    static {
        nodeEvaluatorGenerator = (nodeEvaluatorFeatures -> {
            final AmphibiousNodeEvaluator nodeEvaluator = new AmphibiousNodeEvaluator(false);
            nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
            nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
            nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
            nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
            return nodeEvaluator;
        });
    }
}
