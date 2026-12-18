// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.LivingEntity;

public class NearestHealableRaiderTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
{
    private static final int DEFAULT_COOLDOWN = 200;
    private int cooldown;
    
    public NearestHealableRaiderTargetGoal(final Raider raider, final Class<T> targetType, final boolean mustSee, final TargetingConditions.Selector selector) {
        super(raider, targetType, 500, mustSee, false, selector);
        this.cooldown = 0;
    }
    
    public int getCooldown() {
        return this.cooldown;
    }
    
    public void decrementCooldown() {
        --this.cooldown;
    }
    
    @Override
    public boolean canUse() {
        if (this.cooldown > 0 || !super.mob.getRandom().nextBoolean()) {
            return false;
        }
        if (!((Raider)super.mob).hasActiveRaid()) {
            return false;
        }
        this.findTarget();
        return super.target != null;
    }
    
    @Override
    public void start() {
        this.cooldown = Goal.reducedTickDelay(200);
        super.start();
    }
}
