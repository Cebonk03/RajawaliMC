// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.navigation;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.core.Position;
import net.minecraft.server.MinecraftServer;
import java.util.Iterator;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.PathNavigationRegion;
import java.util.Collection;
import java.util.HashSet;
import com.destroystokyo.paper.event.entity.EntityPathfindEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import com.universeprojects.util.thread.pathfinder.util.AsyncPath;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.Entity;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.debug.ServerDebugSubscribers;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;

public abstract class PathNavigation
{
    private static final int MAX_TIME_RECOMPUTE = 20;
    private static final int STUCK_CHECK_INTERVAL = 100;
    private static final float STUCK_THRESHOLD_DISTANCE_FACTOR = 0.25f;
    protected final Mob mob;
    protected final Level level;
    protected Path path;
    protected double speedModifier;
    protected int tick;
    protected int lastStuckCheck;
    protected Vec3 lastStuckCheckPos;
    protected Vec3i timeoutCachedNode;
    protected long timeoutTimer;
    protected long lastTimeoutCheck;
    protected double timeoutLimit;
    protected float maxDistanceToWaypoint;
    protected boolean hasDelayedRecomputation;
    protected long timeLastRecompute;
    protected NodeEvaluator nodeEvaluator;
    private BlockPos targetPos;
    private int reachRange;
    private float maxVisitedNodesMultiplier;
    public final PathFinder pathFinder;
    private boolean isStuck;
    private float requiredPathLength;
    private int lastFailure;
    private int pathfindFailures;
    
    public PathNavigation(final Mob mob, final Level level) {
        this.lastStuckCheckPos = Vec3.ZERO;
        this.timeoutCachedNode = Vec3i.ZERO;
        this.maxDistanceToWaypoint = 0.5f;
        this.maxVisitedNodesMultiplier = 1.0f;
        this.requiredPathLength = 16.0f;
        this.lastFailure = 0;
        this.pathfindFailures = 0;
        this.mob = mob;
        this.level = level;
        this.pathFinder = this.createPathFinder(Mth.floor(mob.getAttributeBaseValue(Attributes.FOLLOW_RANGE) * 16.0));
        if (level instanceof final ServerLevel serverLevel) {
            final ServerDebugSubscribers serverDebugSubscribers = serverLevel.getServer().debugSubscribers();
            this.pathFinder.setCaptureDebug(() -> serverDebugSubscribers.hasAnySubscriberFor(DebugSubscriptions.ENTITY_PATHS));
        }
    }
    
    public void updatePathfinderMaxVisitedNodes() {
        final int floor = Mth.floor(this.getMaxPathLength() * 16.0f);
        this.pathFinder.setMaxVisitedNodes(floor);
    }
    
    public void setRequiredPathLength(final float requiredPathLength) {
        this.requiredPathLength = requiredPathLength;
        this.updatePathfinderMaxVisitedNodes();
    }
    
    private float getMaxPathLength() {
        return Math.max((float)this.mob.getAttributeValue(Attributes.FOLLOW_RANGE), this.requiredPathLength);
    }
    
    public void resetMaxVisitedNodesMultiplier() {
        this.maxVisitedNodesMultiplier = 1.0f;
    }
    
    public void setMaxVisitedNodesMultiplier(final float multiplier) {
        this.maxVisitedNodesMultiplier = multiplier;
    }
    
    public BlockPos getTargetPos() {
        return this.targetPos;
    }
    
    protected abstract PathFinder createPathFinder(final int p0);
    
    public void setSpeedModifier(final double speedModifier) {
        this.speedModifier = speedModifier;
    }
    
    public void recomputePath() {
        if (this.level.getGameTime() - this.timeLastRecompute > 20L) {
            if (this.targetPos != null) {
                this.path = null;
                this.path = this.createPath(this.targetPos, this.reachRange);
                this.timeLastRecompute = this.level.getGameTime();
                this.hasDelayedRecomputation = false;
            }
        }
        else {
            this.hasDelayedRecomputation = true;
        }
    }
    
    public final Path createPath(final double x, final double y, final double z, final int reachRange) {
        return this.createPath(BlockPos.containing(x, y, z), reachRange);
    }
    
    public Path createPath(final Stream<BlockPos> targets, final int reachRange) {
        return this.createPath((Set<BlockPos>)targets.collect((Collector<? super BlockPos, ?, Set<? super BlockPos>>)Collectors.toSet()), 8, false, reachRange);
    }
    
    public Path createPath(final Set<BlockPos> targets, final int reachRange) {
        return this.createPath(targets, 8, false, reachRange);
    }
    
    public Path createPath(final BlockPos pos, final int reachRange) {
        return this.createPath(pos, null, reachRange);
    }
    
    public Path createPath(final BlockPos target, final Entity entity, final int reachRange) {
        return this.createPath(ImmutableSet.of(target), entity, 8, false, reachRange);
    }
    
    public Path createPath(final BlockPos pos, final int reachRange, final int followRange) {
        return this.createPath(ImmutableSet.of(pos), 8, false, reachRange, (float)followRange);
    }
    
    public Path createPath(final Entity entity, final int reachRange) {
        return this.createPath(ImmutableSet.of(entity.blockPosition()), entity, 16, true, reachRange);
    }
    
    protected Path createPath(final Set<BlockPos> targets, final int regionOffset, final boolean offsetUpward, final int reachRange) {
        return this.createPath(targets, regionOffset, offsetUpward, reachRange, this.getMaxPathLength());
    }
    
    protected Path createPath(final Set<BlockPos> targets, final int regionOffset, final boolean offsetUpward, final int reachRange, final float followRange) {
        return this.createPath(targets, null, regionOffset, offsetUpward, reachRange, followRange);
    }
    
    protected Path createPath(final Set<BlockPos> targets, final Entity target, final int regionOffset, final boolean offsetUpward, final int reachRange) {
        return this.createPath(targets, target, regionOffset, offsetUpward, reachRange, this.getMaxPathLength());
    }
    
    protected Path createPath(Set<BlockPos> targets, final Entity target, final int regionOffset, final boolean offsetUpward, final int reachRange, final float followRange) {
        if (targets.isEmpty()) {
            return null;
        }
        if (this.mob.getY() < this.level.getMinY()) {
            return null;
        }
        if (!this.canUpdatePath()) {
            return null;
        }
        final Path path2 = this.path;
        if (path2 instanceof final AsyncPath asyncPath) {
            if (!asyncPath.isProcessed() && asyncPath.hasSameProcessingPositions(targets)) {
                return this.path;
            }
        }
        if (this.path != null && !this.path.isDone() && targets.contains(this.targetPos)) {
            return this.path;
        }
        boolean copiedSet = false;
        for (final BlockPos possibleTarget : targets) {
            if (!this.mob.level().getWorldBorder().isWithinBounds(possibleTarget) || !new EntityPathfindEvent(this.mob.getBukkitEntity(), CraftLocation.toBukkit(possibleTarget, this.mob.level()), (target == null) ? null : target.getBukkitEntity()).callEvent()) {
                if (!copiedSet) {
                    copiedSet = true;
                    targets = new HashSet<BlockPos>(targets);
                }
                targets.remove(possibleTarget);
                if (targets.isEmpty()) {
                    return null;
                }
                continue;
            }
        }
        final BlockPos blockPos = offsetUpward ? this.mob.blockPosition().above() : this.mob.blockPosition();
        final int i = (int)(followRange + regionOffset);
        final PathNavigationRegion pathNavigationRegion = new PathNavigationRegion(this.level, blockPos.offset(-i, -i, -i), blockPos.offset(i, i, i));
        final Path path = this.pathFinder.findPath(pathNavigationRegion, this.mob, targets, followRange, reachRange, this.maxVisitedNodesMultiplier);
        if (UniverseConfig.enableAsynchronousPathfinding) {
            if (!targets.isEmpty()) {
                this.targetPos = targets.iterator().next();
            }
            AsyncPathProcessor.awaitProcessing(path, processedPath -> {
                if (processedPath != this.path) {
                    return;
                }
                else {
                    if (processedPath != null && processedPath.getTarget() != null) {
                        this.targetPos = path.getTarget();
                        this.reachRange = reachRange;
                        this.resetStuckTimeout();
                    }
                    return;
                }
            });
        }
        else if (path != null && path.getTarget() != null) {
            this.targetPos = path.getTarget();
            this.reachRange = reachRange;
            this.resetStuckTimeout();
        }
        return path;
    }
    
    public boolean moveTo(final double x, final double y, final double z, final double speedModifier) {
        return this.moveTo(this.createPath(x, y, z, 1), speedModifier);
    }
    
    public boolean moveTo(final double x, final double y, final double z, final int reachRange, final double speedModifier) {
        return this.moveTo(this.createPath(x, y, z, reachRange), speedModifier);
    }
    
    public boolean moveTo(final Entity entity, final double speedModifier) {
        if (this.pathfindFailures > 10 && this.path == null && MinecraftServer.currentTick < this.lastFailure + 40) {
            return false;
        }
        final Path path = this.createPath(entity, 1);
        if (path != null && this.moveTo(path, speedModifier)) {
            this.lastFailure = 0;
            this.pathfindFailures = 0;
            return true;
        }
        ++this.pathfindFailures;
        this.lastFailure = MinecraftServer.currentTick;
        return false;
    }
    
    public boolean moveTo(final Path path, final double speedModifier) {
        if (path == null) {
            this.path = null;
            return false;
        }
        if (!path.sameAs(this.path)) {
            this.path = path;
        }
        if (this.isDone()) {
            return false;
        }
        if (this.path.isProcessed()) {
            this.trimPath();
        }
        if (this.path.isProcessed() && this.path.getNodeCount() <= 0) {
            return false;
        }
        this.speedModifier = speedModifier;
        final Vec3 tempMobPos = this.getTempMobPos();
        this.lastStuckCheck = this.tick;
        this.lastStuckCheckPos = tempMobPos;
        return true;
    }
    
    public Path getPath() {
        return this.path;
    }
    
    public void tick() {
        ++this.tick;
        if (this.hasDelayedRecomputation) {
            this.recomputePath();
        }
        if (this.path != null && !this.path.isProcessed()) {
            return;
        }
        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.followThePath();
            }
            else if (this.path != null && !this.path.isDone()) {
                final Vec3 tempMobPos = this.getTempMobPos();
                final Vec3 nextEntityPos = this.path.getNextEntityPos(this.mob);
                if (tempMobPos.y > nextEntityPos.y && !this.mob.onGround() && Mth.floor(tempMobPos.x) == Mth.floor(nextEntityPos.x) && Mth.floor(tempMobPos.z) == Mth.floor(nextEntityPos.z)) {
                    this.path.advance();
                }
            }
            if (!this.isDone()) {
                final Vec3 tempMobPos = this.path.getNextEntityPos(this.mob);
                this.mob.getMoveControl().setWantedPosition(tempMobPos.x, this.getGroundY(tempMobPos), tempMobPos.z, this.speedModifier);
            }
        }
    }
    
    protected double getGroundY(final Vec3 pos) {
        final BlockPos blockPos = BlockPos.containing(pos);
        return this.level.getBlockState(blockPos.below()).isAir() ? pos.y : WalkNodeEvaluator.getFloorLevel(this.level, blockPos);
    }
    
    protected void followThePath() {
        if (this.mob == null || this.path == null || !this.path.isProcessed()) {
            return;
        }
        final Vec3 tempMobPos = this.getTempMobPos();
        this.maxDistanceToWaypoint = ((this.mob.getBbWidth() > 0.75f) ? (this.mob.getBbWidth() / 2.0f) : (0.75f - this.mob.getBbWidth() / 2.0f));
        final Vec3i nextNodePos = this.path.getNextNodePos();
        final double abs = Math.abs(this.mob.getX() - (nextNodePos.getX() + 0.5));
        final double abs2 = Math.abs(this.mob.getY() - nextNodePos.getY());
        final double abs3 = Math.abs(this.mob.getZ() - (nextNodePos.getZ() + 0.5));
        final boolean flag = abs < this.maxDistanceToWaypoint && abs3 < this.maxDistanceToWaypoint && abs2 < 1.0;
        if (flag || (this.canCutCorner(this.path.getNextNode().type) && this.shouldTargetNextNodeInDirection(tempMobPos))) {
            this.path.advance();
        }
        this.doStuckDetection(tempMobPos);
    }
    
    private boolean shouldTargetNextNodeInDirection(final Vec3 pos) {
        if (this.path.getNextNodeIndex() + 1 >= this.path.getNodeCount()) {
            return false;
        }
        final Vec3 vec3 = Vec3.atBottomCenterOf(this.path.getNextNodePos());
        if (!pos.closerThan(vec3, 2.0)) {
            return false;
        }
        if (this.canMoveDirectly(pos, this.path.getNextEntityPos(this.mob))) {
            return true;
        }
        final Vec3 vec4 = Vec3.atBottomCenterOf(this.path.getNodePos(this.path.getNextNodeIndex() + 1));
        final Vec3 vec5 = vec3.subtract(pos);
        final Vec3 vec6 = vec4.subtract(pos);
        final double d = vec5.lengthSqr();
        final double d2 = vec6.lengthSqr();
        final boolean flag = d2 < d;
        final boolean flag2 = d < 0.5;
        if (!flag && !flag2) {
            return false;
        }
        final Vec3 vec7 = vec5.normalize();
        final Vec3 vec8 = vec6.normalize();
        return vec8.dot(vec7) < 0.0;
    }
    
    protected void doStuckDetection(final Vec3 pos) {
        if (this.tick - this.lastStuckCheck > 100) {
            final float f = (this.mob.getSpeed() >= 1.0f) ? this.mob.getSpeed() : (this.mob.getSpeed() * this.mob.getSpeed());
            final float f2 = f * 100.0f * 0.25f;
            if (pos.distanceToSqr(this.lastStuckCheckPos) < f2 * f2) {
                this.isStuck = true;
                this.stop();
            }
            else {
                this.isStuck = false;
            }
            this.lastStuckCheck = this.tick;
            this.lastStuckCheckPos = pos;
        }
        if (this.path != null && !this.path.isDone()) {
            final Vec3i nextNodePos = this.path.getNextNodePos();
            final long gameTime = this.level.getGameTime();
            if (nextNodePos.equals(this.timeoutCachedNode)) {
                this.timeoutTimer += gameTime - this.lastTimeoutCheck;
            }
            else {
                this.timeoutCachedNode = nextNodePos;
                final double d = pos.distanceTo(Vec3.atBottomCenterOf(this.timeoutCachedNode));
                this.timeoutLimit = ((this.mob.getSpeed() > 0.0f) ? (d / this.mob.getSpeed() * 20.0) : 0.0);
            }
            if (this.timeoutLimit > 0.0 && this.timeoutTimer > this.timeoutLimit * 3.0) {
                this.timeoutPath();
            }
            this.lastTimeoutCheck = gameTime;
        }
    }
    
    private void timeoutPath() {
        this.resetStuckTimeout();
        this.stop();
    }
    
    private void resetStuckTimeout() {
        this.timeoutCachedNode = Vec3i.ZERO;
        this.timeoutTimer = 0L;
        this.timeoutLimit = 0.0;
        this.isStuck = false;
    }
    
    public boolean isDone() {
        return this.path == null || this.path.isDone();
    }
    
    public boolean isInProgress() {
        return !this.isDone();
    }
    
    public void stop() {
        this.path = null;
    }
    
    protected abstract Vec3 getTempMobPos();
    
    protected abstract boolean canUpdatePath();
    
    protected void trimPath() {
        if (this.path != null) {
            for (int i = 0; i < this.path.getNodeCount(); ++i) {
                final Node node = this.path.getNode(i);
                final Node node2 = (i + 1 < this.path.getNodeCount()) ? this.path.getNode(i + 1) : null;
                final BlockState blockState = this.level.getBlockState(new BlockPos(node.x, node.y, node.z));
                if (blockState.is(BlockTags.CAULDRONS)) {
                    this.path.replaceNode(i, node.cloneAndMove(node.x, node.y + 1, node.z));
                    if (node2 != null && node.y >= node2.y) {
                        this.path.replaceNode(i + 1, node.cloneAndMove(node2.x, node.y + 1, node2.z));
                    }
                }
            }
        }
    }
    
    protected boolean canMoveDirectly(final Vec3 currentPos, final Vec3 nextPos) {
        return false;
    }
    
    public boolean canCutCorner(final PathType pathType) {
        return pathType != PathType.DANGER_FIRE && pathType != PathType.DANGER_OTHER && pathType != PathType.WALKABLE_DOOR;
    }
    
    protected static boolean isClearForMovementBetween(final Mob mob, final Vec3 pos1, final Vec3 pos2, final boolean avoidFluid) {
        final Vec3 vec3 = new Vec3(pos2.x, pos2.y + mob.getBbHeight() * 0.5, pos2.z);
        return mob.level().clip(new ClipContext(pos1, vec3, ClipContext.Block.COLLIDER, avoidFluid ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
    }
    
    public boolean isStableDestination(final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return this.level.getBlockState(blockPos).isSolidRender();
    }
    
    public NodeEvaluator getNodeEvaluator() {
        return this.nodeEvaluator;
    }
    
    public void setCanFloat(final boolean canFloat) {
        this.nodeEvaluator.setCanFloat(canFloat);
    }
    
    public boolean canFloat() {
        return this.nodeEvaluator.canFloat();
    }
    
    public boolean shouldRecomputePath(final BlockPos pos) {
        if (this.hasDelayedRecomputation) {
            return false;
        }
        if (this.path != null && this.path.isProcessed() && !this.path.isDone() && this.path.getNodeCount() != 0) {
            final Node endNode = this.path.getEndNode();
            final Vec3 vec3 = new Vec3((endNode.x + this.mob.getX()) / 2.0, (endNode.y + this.mob.getY()) / 2.0, (endNode.z + this.mob.getZ()) / 2.0);
            return pos.closerToCenterThan(vec3, this.path.getNodeCount() - this.path.getNextNodeIndex());
        }
        return false;
    }
    
    public float getMaxDistanceToWaypoint() {
        return this.maxDistanceToWaypoint;
    }
    
    public boolean isStuck() {
        return this.isStuck;
    }
    
    public abstract boolean canNavigateGround();
    
    public void setCanOpenDoors(final boolean canOpenDoors) {
        this.nodeEvaluator.setCanOpenDoors(canOpenDoors);
    }
}
