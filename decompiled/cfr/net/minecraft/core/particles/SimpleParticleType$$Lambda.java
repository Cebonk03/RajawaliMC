/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.particles;

import java.util.function.Supplier;
import net.minecraft.core.particles.SimpleParticleType;

final class SimpleParticleType$$Lambda
implements Supplier {
    private final SimpleParticleType arg$1;
    private static transient /* synthetic */ String isNLOLcOov = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleParticleType$$Lambda(SimpleParticleType simpleParticleType) {
        this.arg$1 = simpleParticleType;
    }

    public Object get() {
        return this.arg$1.getType();
    }
}

