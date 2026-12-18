// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.LivingEntity;

public class NearestAttackableWitchTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
{
    private boolean canAttack;
    
    public NearestAttackableWitchTargetGoal(final Raider raider, final Class<T> targetType, final int interval, final boolean mustSee, final boolean mustReach, final TargetingConditions.Selector selector) {
        super(raider, targetType, interval, mustSee, mustReach, selector);
        this.canAttack = true;
    }
    
    public void setCanAttack(final boolean canAttack) {
        this.canAttack = canAttack;
    }
    
    @Override
    public boolean canUse() {
        return this.canAttack && super.canUse();
    }
}
