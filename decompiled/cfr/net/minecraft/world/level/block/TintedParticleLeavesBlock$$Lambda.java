/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class TintedParticleLeavesBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String mSOeqYiGrA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TintedParticleLeavesBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TintedParticleLeavesBlock(((Float)object).floatValue(), (BlockBehaviour.Properties)object2);
    }
}

