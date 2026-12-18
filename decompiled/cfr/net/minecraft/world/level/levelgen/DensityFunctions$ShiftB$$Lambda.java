/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$ShiftB$$Lambda
implements Function {
    private static transient /* synthetic */ String jiWDwIHGJu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$ShiftB$$Lambda() {
    }

    public Object apply(Object object) {
        return ((DensityFunctions.ShiftB)object).offsetNoise();
    }
}

