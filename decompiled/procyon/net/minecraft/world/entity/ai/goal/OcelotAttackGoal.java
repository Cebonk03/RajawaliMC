// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class OcelotAttackGoal extends Goal
{
    private final Mob mob;
    private LivingEntity target;
    private int attackTime;
    
    public OcelotAttackGoal(final Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        final LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return false;
        }
        this.target = target;
        return true;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.target.isAlive() && this.mob.distanceToSqr(this.target) <= 225.0 && (!this.mob.getNavigation().isDone() || this.canUse());
    }
    
    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.target, 30.0f, 30.0f);
        final double d = this.mob.getBbWidth() * 2.0f * (this.mob.getBbWidth() * 2.0f);
        final double d2 = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        double d3 = 0.8;
        if (d2 > d && d2 < 16.0) {
            d3 = 1.33;
        }
        else if (d2 < 225.0) {
            d3 = 0.6;
        }
        this.mob.getNavigation().moveTo(this.target, d3);
        this.attackTime = Math.max(this.attackTime - 1, 0);
        if (d2 <= d && this.attackTime <= 0) {
            this.attackTime = 20;
            this.mob.doHurtTarget(Goal.getServerLevel(this.mob), this.target);
        }
    }
}
