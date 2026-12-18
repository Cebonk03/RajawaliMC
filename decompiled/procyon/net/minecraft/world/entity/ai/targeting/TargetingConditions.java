// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.targeting;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;

public class TargetingConditions
{
    public static final TargetingConditions DEFAULT;
    private static final double MIN_VISIBILITY_DISTANCE_FOR_INVISIBLE_TARGET = 2.0;
    private final boolean isCombat;
    private double range;
    private boolean checkLineOfSight;
    private boolean testInvisible;
    private Selector selector;
    
    private TargetingConditions(final boolean isCombat) {
        this.range = -1.0;
        this.checkLineOfSight = true;
        this.testInvisible = true;
        this.isCombat = isCombat;
    }
    
    public static TargetingConditions forCombat() {
        return new TargetingConditions(true);
    }
    
    public static TargetingConditions forNonCombat() {
        return new TargetingConditions(false);
    }
    
    public TargetingConditions copy() {
        final TargetingConditions targetingConditions = this.isCombat ? forCombat() : forNonCombat();
        targetingConditions.range = this.range;
        targetingConditions.checkLineOfSight = this.checkLineOfSight;
        targetingConditions.testInvisible = this.testInvisible;
        targetingConditions.selector = this.selector;
        return targetingConditions;
    }
    
    public TargetingConditions range(final double range) {
        this.range = range;
        return this;
    }
    
    public TargetingConditions ignoreLineOfSight() {
        this.checkLineOfSight = false;
        return this;
    }
    
    public TargetingConditions ignoreInvisibilityTesting() {
        this.testInvisible = false;
        return this;
    }
    
    public TargetingConditions selector(final Selector selector) {
        this.selector = selector;
        return this;
    }
    
    public boolean test(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        if (entity == target) {
            return false;
        }
        if (!target.canBeSeenByAnyone()) {
            return false;
        }
        if (this.selector != null && !this.selector.test(target, level)) {
            return false;
        }
        if (entity == null) {
            if (this.isCombat && (!target.canBeSeenAsEnemy() || level.getDifficulty() == Difficulty.PEACEFUL)) {
                return false;
            }
        }
        else {
            if (this.isCombat && (!entity.canAttack(target) || !entity.canAttackType(target.getType()) || entity.isAlliedTo(target))) {
                return false;
            }
            if (this.range > 0.0) {
                final double d1 = entity.distanceToSqr(target.getX(), target.getY(), target.getZ());
                final double followRangeRaw = this.range;
                if (d1 > followRangeRaw * followRangeRaw) {
                    return false;
                }
                final double d2 = this.testInvisible ? target.getVisibilityPercent(entity) : 1.0;
                final double max = Math.max(followRangeRaw * d2, 2.0);
                if (d1 > max * max) {
                    return false;
                }
            }
            if (this.checkLineOfSight && entity instanceof Mob) {
                final Mob mob = (Mob)entity;
                if (!mob.getSensing().hasLineOfSight(target)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    static {
        DEFAULT = forCombat();
    }
    
    @FunctionalInterface
    public interface Selector
    {
        boolean test(final LivingEntity p0, final ServerLevel p1);
    }
}
