/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.wolf;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.wolf.Wolf;

final class Wolf$$Lambda
implements TargetingConditions.Selector {
    private static transient /* synthetic */ String fMdcPTDTfR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Wolf$$Lambda() {
    }

    @Override
    public boolean test(LivingEntity livingEntity, ServerLevel serverLevel) {
        return Wolf.lambda$static$0(livingEntity, serverLevel);
    }
}

