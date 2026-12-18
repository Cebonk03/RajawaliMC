/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.equine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

final class AbstractHorse$$Lambda
implements TargetingConditions.Selector {
    private static transient /* synthetic */ String QPQexliTUQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractHorse$$Lambda() {
    }

    @Override
    public boolean test(LivingEntity livingEntity, ServerLevel serverLevel) {
        return AbstractHorse.lambda$static$6(livingEntity, serverLevel);
    }
}

