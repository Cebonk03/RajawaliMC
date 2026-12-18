/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.DensityFunction;

final class DensityFunction$NoiseHolder$$Lambda
implements Function {
    private static transient /* synthetic */ String GrlWqGvnGm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunction$NoiseHolder$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DensityFunction.NoiseHolder)object).noiseData();
    }
}

