// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.scores.Team;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class TargetGoal extends Goal
{
    private static final int EMPTY_REACH_CACHE = 0;
    private static final int CAN_REACH_CACHE = 1;
    private static final int CANT_REACH_CACHE = 2;
    protected final Mob mob;
    protected final boolean mustSee;
    private final boolean mustReach;
    private int reachCache;
    private int reachCacheTime;
    private int unseenTicks;
    protected LivingEntity targetMob;
    protected int unseenMemoryTicks;
    
    public TargetGoal(final Mob mob, final boolean mustSee) {
        this(mob, mustSee, false);
    }
    
    public TargetGoal(final Mob mob, final boolean mustSee, final boolean mustReach) {
        this.unseenMemoryTicks = 60;
        this.mob = mob;
        this.mustSee = mustSee;
        this.mustReach = mustReach;
    }
    
    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            target = this.targetMob;
        }
        if (target == null) {
            return false;
        }
        if (!this.mob.canAttack(target)) {
            return false;
        }
        final Team team = this.mob.getTeam();
        final Team team2 = target.getTeam();
        if (team != null && team2 == team) {
            return false;
        }
        final double followDistance = this.getFollowDistance();
        if (this.mob.distanceToSqr(target) > followDistance * followDistance) {
            return false;
        }
        if (this.mustSee) {
            if (this.mob.getSensing().hasLineOfSight(target)) {
                this.unseenTicks = 0;
            }
            else if (++this.unseenTicks > Goal.reducedTickDelay(this.unseenMemoryTicks)) {
                return false;
            }
        }
        this.mob.setTarget(target, EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
        return true;
    }
    
    protected double getFollowDistance() {
        return this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
    }
    
    @Override
    public void start() {
        this.reachCache = 0;
        this.reachCacheTime = 0;
        this.unseenTicks = 0;
    }
    
    @Override
    public void stop() {
        this.mob.setTarget(null, EntityTargetEvent.TargetReason.FORGOT_TARGET);
        this.targetMob = null;
    }
    
    protected boolean canAttack(final LivingEntity potentialTarget, final TargetingConditions targetPredicate) {
        if (potentialTarget == null) {
            return false;
        }
        if (!targetPredicate.test(Goal.getServerLevel(this.mob), this.mob, potentialTarget)) {
            return false;
        }
        if (!this.mob.isWithinHome(potentialTarget.blockPosition())) {
            return false;
        }
        if (this.mustReach) {
            if (--this.reachCacheTime <= 0) {
                this.reachCache = 0;
            }
            if (this.reachCache == 0) {
                this.reachCache = (this.canReach(potentialTarget) ? 1 : 2);
            }
            if (this.reachCache == 2) {
                return false;
            }
        }
        return true;
    }
    
    private boolean canReach(final LivingEntity target) {
        this.reachCacheTime = Goal.reducedTickDelay(10 + this.mob.getRandom().nextInt(5));
        final Path path = this.mob.getNavigation().createPath(target, 0);
        if (path == null) {
            return false;
        }
        final Node endNode = path.getEndNode();
        if (endNode == null) {
            return false;
        }
        final int i = endNode.x - target.getBlockX();
        final int i2 = endNode.z - target.getBlockZ();
        return i * i + i2 * i2 <= 2.25;
    }
    
    public TargetGoal setUnseenMemoryTicks(final int unseenMemoryTicks) {
        this.unseenMemoryTicks = unseenMemoryTicks;
        return this;
    }
}
