/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function6;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$ShiftedNoise$$Lambda
implements Function6 {
    private static transient /* synthetic */ String aIXpDlCqLl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$ShiftedNoise$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new DensityFunctions.ShiftedNoise((DensityFunction)object, (DensityFunction)object2, (DensityFunction)object3, (Double)object4, (Double)object5, (DensityFunction.NoiseHolder)object6);
    }
}

