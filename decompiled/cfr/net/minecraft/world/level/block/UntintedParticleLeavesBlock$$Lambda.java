/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class UntintedParticleLeavesBlock$$Lambda
implements Function3 {
    private static transient /* synthetic */ String IHbiLKlCBr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UntintedParticleLeavesBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new UntintedParticleLeavesBlock(((Float)object).floatValue(), (ParticleOptions)object2, (BlockBehaviour.Properties)object3);
    }
}

