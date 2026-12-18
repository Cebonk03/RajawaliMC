/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.item.enchantment.effects.SpawnParticlesEffect;

final class SpawnParticlesEffect$$Lambda
implements Function6 {
    private static transient /* synthetic */ String blNoCBNQUX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpawnParticlesEffect$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new SpawnParticlesEffect((ParticleOptions)object, (SpawnParticlesEffect.PositionSource)object2, (SpawnParticlesEffect.PositionSource)object3, (SpawnParticlesEffect.VelocitySource)object4, (SpawnParticlesEffect.VelocitySource)object5, (FloatProvider)object6);
    }
}

