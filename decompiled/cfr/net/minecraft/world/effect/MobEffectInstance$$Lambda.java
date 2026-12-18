/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.effect;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

final class MobEffectInstance$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String pQmQeZmNeq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobEffectInstance$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MobEffectInstance((Holder<MobEffect>)((Holder)object), (MobEffectInstance.Details)object2);
    }
}

