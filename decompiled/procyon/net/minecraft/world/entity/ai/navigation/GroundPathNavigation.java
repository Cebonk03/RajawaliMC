// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.navigation;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.pathfinder.Path;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;

public class GroundPathNavigation extends PathNavigation
{
    public static final NodeEvaluatorGenerator nodeEvaluatorGenerator;
    private boolean avoidSun;
    private boolean canPathToTargetsBelowSurface;
    
    public GroundPathNavigation(final Mob mob, final Level level) {
        super(mob, level);
    }
    
    @Override
    protected PathFinder createPathFinder(final int maxVisitedNodes) {
        super.nodeEvaluator = new WalkNodeEvaluator();
        return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, GroundPathNavigation.nodeEvaluatorGenerator) : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
    }
    
    @Override
    protected boolean canUpdatePath() {
        return super.mob.onGround() || super.mob.isInLiquid() || super.mob.isPassenger();
    }
    
    @Override
    protected Vec3 getTempMobPos() {
        return new Vec3(super.mob.getX(), this.getSurfaceY(), super.mob.getZ());
    }
    
    @Override
    public Path createPath(BlockPos pos, @Nullable final Entity entity, final int reachRange) {
        final LevelChunk chunkNow = super.level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunkNow == null) {
            return null;
        }
        if (!this.canPathToTargetsBelowSurface) {
            pos = this.findSurfacePosition(chunkNow, pos, reachRange);
        }
        return super.createPath(pos, entity, reachRange);
    }
    
    final BlockPos findSurfacePosition(final LevelChunk chunk, BlockPos pos, final int reachRange) {
        if (chunk.getBlockState(pos).isAir()) {
            final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.DOWN);
            while (mutableBlockPos.getY() >= super.level.getMinY() && chunk.getBlockState(mutableBlockPos).isAir()) {
                mutableBlockPos.move(Direction.DOWN);
            }
            if (mutableBlockPos.getY() >= super.level.getMinY()) {
                return mutableBlockPos.above();
            }
            mutableBlockPos.setY(pos.getY() + 1);
            while (mutableBlockPos.getY() <= super.level.getMaxY() && chunk.getBlockState(mutableBlockPos).isAir()) {
                mutableBlockPos.move(Direction.UP);
            }
            pos = mutableBlockPos;
        }
        if (!chunk.getBlockState(pos).isSolid()) {
            return pos;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.UP);
        while (mutableBlockPos.getY() <= super.level.getMaxY() && chunk.getBlockState(mutableBlockPos).isSolid()) {
            mutableBlockPos.move(Direction.UP);
        }
        return mutableBlockPos.immutable();
    }
    
    @Override
    public Path createPath(final Entity entity, final int reachRange) {
        return this.createPath(entity.blockPosition(), entity, reachRange);
    }
    
    private int getSurfaceY() {
        if (super.mob.isInWater() && this.canFloat()) {
            int blockY = super.mob.getBlockY();
            BlockState blockState = super.level.getBlockState(BlockPos.containing(super.mob.getX(), blockY, super.mob.getZ()));
            int i = 0;
            while (blockState.is(Blocks.WATER)) {
                blockState = super.level.getBlockState(BlockPos.containing(super.mob.getX(), ++blockY, super.mob.getZ()));
                if (++i > 16) {
                    return super.mob.getBlockY();
                }
            }
            return blockY;
        }
        return Mth.floor(super.mob.getY() + 0.5);
    }
    
    @Override
    protected void trimPath() {
        super.trimPath();
        if (this.avoidSun) {
            if (super.level.canSeeSky(BlockPos.containing(super.mob.getX(), super.mob.getY() + 0.5, super.mob.getZ()))) {
                return;
            }
            for (int i = 0; i < super.path.getNodeCount(); ++i) {
                final Node node = super.path.getNode(i);
                if (super.level.canSeeSky(new BlockPos(node.x, node.y, node.z))) {
                    super.path.truncateNodes(i);
                    return;
                }
            }
        }
    }
    
    @Override
    public boolean canNavigateGround() {
        return true;
    }
    
    protected boolean hasValidPathType(final PathType pathType) {
        return pathType != PathType.WATER && pathType != PathType.LAVA && pathType != PathType.OPEN;
    }
    
    public void setAvoidSun(final boolean avoidSun) {
        this.avoidSun = avoidSun;
    }
    
    public void setCanWalkOverFences(final boolean canWalkOverFences) {
        super.nodeEvaluator.setCanWalkOverFences(canWalkOverFences);
    }
    
    public void setCanPathToTargetsBelowSurface(final boolean canPathToTargetsBelowSurface) {
        this.canPathToTargetsBelowSurface = canPathToTargetsBelowSurface;
    }
    
    static {
        nodeEvaluatorGenerator = (nodeEvaluatorFeatures -> {
            final WalkNodeEvaluator nodeEvaluator = new WalkNodeEvaluator();
            nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
            nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
            nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
            nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
            return nodeEvaluator;
        });
    }
}
