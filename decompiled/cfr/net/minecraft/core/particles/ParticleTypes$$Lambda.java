/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.particles;

import java.util.function.Function;
import net.minecraft.core.particles.ParticleType;

final class ParticleTypes$$Lambda
implements Function {
    private static transient /* synthetic */ String tPnmZELhyg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ParticleTypes$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ParticleType)object).streamCodec();
    }
}

