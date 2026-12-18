/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function4;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

final class DensityFunctions$FindTopSurface$$Lambda
implements Function4 {
    private static transient /* synthetic */ String tkRYvJzAVm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DensityFunctions$FindTopSurface$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new DensityFunctions.FindTopSurface((DensityFunction)object, (DensityFunction)object2, (Integer)object3, (Integer)object4);
    }
}

