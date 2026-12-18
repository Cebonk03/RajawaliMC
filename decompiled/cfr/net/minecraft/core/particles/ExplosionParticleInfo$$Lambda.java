/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.particles;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;

final class ExplosionParticleInfo$$Lambda
implements Function3 {
    private static transient /* synthetic */ String GuiThvqCja = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExplosionParticleInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ExplosionParticleInfo((ParticleOptions)object, ((Float)object2).floatValue(), ((Float)object3).floatValue());
    }
}

