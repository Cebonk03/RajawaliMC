/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$ShiftA$$Lambda
implements Function {
    private static transient /* synthetic */ String rQTXKxhzMV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$ShiftA$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DensityFunctions.ShiftA)object).offsetNoise();
    }
}

