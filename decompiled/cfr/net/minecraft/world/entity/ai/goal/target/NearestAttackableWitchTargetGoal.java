/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.raid.Raider;
import org.jspecify.annotations.Nullable;

public class NearestAttackableWitchTargetGoal<T extends LivingEntity>
extends NearestAttackableTargetGoal<T> {
    private boolean canAttack = true;
    private static transient /* synthetic */ String UkNhKXMHQa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NearestAttackableWitchTargetGoal(Raider raider, Class<T> targetType, int interval, boolean mustSee, boolean mustReach,  @Nullable TargetingConditions.Selector selector) {
        super(raider, targetType, interval, mustSee, mustReach, selector);
    }

    public void setCanAttack(boolean canAttack) {
        this.canAttack = canAttack;
    }

    @Override
    public boolean canUse() {
        return this.canAttack && super.canUse();
    }
}

