/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.effect;

import java.util.function.Function;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

final class MobEffect$$Lambda
implements Function {
    private final ParticleOptions arg$1;
    private static transient /* synthetic */ String uDYjNFvPcu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobEffect$$Lambda(ParticleOptions particleOptions) {
        this.arg$1 = particleOptions;
    }

    public Object apply(Object object) {
        return MobEffect.lambda$new$1(this.arg$1, (MobEffectInstance)object);
    }
}

