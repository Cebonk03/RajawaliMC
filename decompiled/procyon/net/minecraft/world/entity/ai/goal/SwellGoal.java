// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;

public class SwellGoal extends Goal
{
    private final Creeper creeper;
    private LivingEntity target;
    
    public SwellGoal(final Creeper creeper) {
        this.creeper = creeper;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        final LivingEntity target = this.creeper.getTarget();
        return this.creeper.getSwellDir() > 0 || (target != null && this.creeper.distanceToSqr(target) < 9.0);
    }
    
    @Override
    public void start() {
        this.creeper.getNavigation().stop();
        this.target = this.creeper.getTarget();
    }
    
    @Override
    public void stop() {
        this.target = null;
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        if (this.target == null) {
            this.creeper.setSwellDir(-1);
        }
        else if (this.creeper.distanceToSqr(this.target) > 49.0 || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(this.target)) {
            this.creeper.setSwellDir(-1);
        }
        else if (!this.creeper.getSensing().hasLineOfSight(this.target)) {
            this.creeper.setSwellDir(-1);
        }
        else {
            this.creeper.setSwellDir(1);
        }
    }
}
