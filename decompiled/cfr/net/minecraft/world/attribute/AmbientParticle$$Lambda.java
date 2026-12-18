/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import java.util.function.BiFunction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.attribute.AmbientParticle;

final class AmbientParticle$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String kRKHRiFMYe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AmbientParticle$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new AmbientParticle((ParticleOptions)object, ((Float)object2).floatValue());
    }
}

