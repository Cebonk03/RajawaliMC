/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$Shift$$Lambda
implements Function {
    private static transient /* synthetic */ String TuImwbThAV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$Shift$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DensityFunctions.Shift)object).offsetNoise();
    }
}

