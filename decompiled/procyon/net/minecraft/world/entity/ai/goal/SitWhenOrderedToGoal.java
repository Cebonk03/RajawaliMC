// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.TamableAnimal;

public class SitWhenOrderedToGoal extends Goal
{
    private final TamableAnimal mob;
    
    public SitWhenOrderedToGoal(final TamableAnimal mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.mob.isOrderedToSit();
    }
    
    @Override
    public boolean canUse() {
        final boolean isOrderedToSit = this.mob.isOrderedToSit();
        if (!isOrderedToSit && !this.mob.isTame()) {
            return false;
        }
        if (this.mob.isInWater()) {
            return false;
        }
        if (!this.mob.onGround()) {
            return false;
        }
        final LivingEntity owner = this.mob.getOwner();
        return owner == null || owner.level() != this.mob.level() || ((this.mob.distanceToSqr(owner) >= 144.0 || owner.getLastHurtByMob() == null) && isOrderedToSit);
    }
    
    @Override
    public void start() {
        this.mob.getNavigation().stop();
        this.mob.setInSittingPose(true);
    }
    
    @Override
    public void stop() {
        this.mob.setInSittingPose(false);
    }
}
