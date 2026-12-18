/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$WeirdScaledSampler$$Lambda
implements Function3 {
    private static transient /* synthetic */ String AEcXQkpIqK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$WeirdScaledSampler$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new DensityFunctions.WeirdScaledSampler((DensityFunction)object, (DensityFunction.NoiseHolder)object2, (DensityFunctions.WeirdScaledSampler.RarityValueMapper)object3);
    }
}

