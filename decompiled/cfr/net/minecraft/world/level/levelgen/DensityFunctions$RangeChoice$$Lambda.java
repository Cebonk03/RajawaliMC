/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$RangeChoice$$Lambda
implements Function5 {
    private static transient /* synthetic */ String JCpiPOBKtw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$RangeChoice$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new DensityFunctions.RangeChoice((DensityFunction)object, (Double)object2, (Double)object3, (DensityFunction)object4, (DensityFunction)object5);
    }
}

