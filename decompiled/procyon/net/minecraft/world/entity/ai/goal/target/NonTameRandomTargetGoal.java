// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.LivingEntity;

public class NonTameRandomTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
{
    private final TamableAnimal tamableMob;
    
    public NonTameRandomTargetGoal(final TamableAnimal tamableMob, final Class<T> targetType, final boolean mustSee, final TargetingConditions.Selector selector) {
        super(tamableMob, targetType, 10, mustSee, false, selector);
        this.tamableMob = tamableMob;
    }
    
    @Override
    public boolean canUse() {
        return !this.tamableMob.isTame() && super.canUse();
    }
    
    @Override
    public boolean canContinueToUse() {
        return (super.targetConditions != null) ? super.targetConditions.test(Goal.getServerLevel(super.mob), super.mob, super.target) : super.canContinueToUse();
    }
}
