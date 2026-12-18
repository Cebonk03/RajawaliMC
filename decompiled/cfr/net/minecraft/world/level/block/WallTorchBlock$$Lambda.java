/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WallTorchBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String YLPNUSkHQJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WallTorchBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WallTorchBlock((SimpleParticleType)object, (BlockBehaviour.Properties)object2);
    }
}

