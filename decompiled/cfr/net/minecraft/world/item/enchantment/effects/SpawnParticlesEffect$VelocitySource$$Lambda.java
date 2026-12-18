/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.item.enchantment.effects.SpawnParticlesEffect;

final class SpawnParticlesEffect$VelocitySource$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String cYfgzLdMtg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpawnParticlesEffect$VelocitySource$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SpawnParticlesEffect.VelocitySource(((Float)object).floatValue(), (FloatProvider)object2);
    }
}

