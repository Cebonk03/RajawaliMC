// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.Mob;

public class RangedAttackGoal extends Goal
{
    private final Mob mob;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int attackTime;
    private final double speedModifier;
    private int seeTime;
    private final int attackIntervalMin;
    private final int attackIntervalMax;
    private final float attackRadius;
    private final float attackRadiusSqr;
    
    public RangedAttackGoal(final RangedAttackMob rangedAttackMob, final double speedModifier, final int attackInterval, final float attackRadius) {
        this(rangedAttackMob, speedModifier, attackInterval, attackInterval, attackRadius);
    }
    
    public RangedAttackGoal(final RangedAttackMob rangedAttackMob, final double speedModifier, final int attackIntervalMin, final int attackIntervalMax, final float attackRadius) {
        this.attackTime = -1;
        if (!(rangedAttackMob instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }
        this.rangedAttackMob = rangedAttackMob;
        this.mob = (Mob)rangedAttackMob;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackIntervalMax = attackIntervalMax;
        this.attackRadius = attackRadius;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        final LivingEntity target = this.mob.getTarget();
        if (target != null && target.isAlive()) {
            this.target = target;
            return true;
        }
        return false;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.canUse() || (this.target.isAlive() && !this.mob.getNavigation().isDone());
    }
    
    @Override
    public void stop() {
        this.target = null;
        this.seeTime = 0;
        this.attackTime = -1;
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        final double d = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        final boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.target);
        if (hasLineOfSight) {
            ++this.seeTime;
        }
        else {
            this.seeTime = 0;
        }
        if (d <= this.attackRadiusSqr && this.seeTime >= 5) {
            this.mob.getNavigation().stop();
        }
        else {
            this.mob.getNavigation().moveTo(this.target, this.speedModifier);
        }
        this.mob.getLookControl().setLookAt(this.target, 30.0f, 30.0f);
        final int attackTime = this.attackTime - 1;
        this.attackTime = attackTime;
        if (attackTime == 0) {
            if (!hasLineOfSight) {
                return;
            }
            final float f = (float)Math.sqrt(d) / this.attackRadius;
            final float f2 = Mth.clamp(f, 0.1f, 1.0f);
            this.rangedAttackMob.performRangedAttack(this.target, f2);
            this.attackTime = Mth.floor(f * (this.attackIntervalMax - this.attackIntervalMin) + this.attackIntervalMin);
        }
        else if (this.attackTime < 0) {
            this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d) / this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
        }
    }
}
