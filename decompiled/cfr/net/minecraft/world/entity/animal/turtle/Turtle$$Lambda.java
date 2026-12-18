/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.turtle;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.turtle.Turtle;

final class Turtle$$Lambda
implements TargetingConditions.Selector {
    private static transient /* synthetic */ String lnSGlRHRXN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Turtle$$Lambda() {
    }

    @Override
    public boolean test(LivingEntity livingEntity, ServerLevel serverLevel) {
        return Turtle.lambda$static$0(livingEntity, serverLevel);
    }
}

