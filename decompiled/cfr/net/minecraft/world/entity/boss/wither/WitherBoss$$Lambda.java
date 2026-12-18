/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.boss.wither;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.wither.WitherBoss;

final class WitherBoss$$Lambda
implements TargetingConditions.Selector {
    private static transient /* synthetic */ String pcfpFAlVMn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WitherBoss$$Lambda() {
    }

    @Override
    public boolean test(LivingEntity livingEntity, ServerLevel serverLevel) {
        return WitherBoss.lambda$static$0(livingEntity, serverLevel);
    }
}

