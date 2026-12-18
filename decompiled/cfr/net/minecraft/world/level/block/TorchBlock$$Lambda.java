/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class TorchBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String BsIDUHuRXU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TorchBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TorchBlock((SimpleParticleType)object, (BlockBehaviour.Properties)object2);
    }
}

