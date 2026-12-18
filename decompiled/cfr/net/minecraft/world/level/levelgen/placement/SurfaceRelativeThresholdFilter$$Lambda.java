/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter;

final class SurfaceRelativeThresholdFilter$$Lambda
implements Function3 {
    private static transient /* synthetic */ String tQLiaMSVSB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SurfaceRelativeThresholdFilter$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SurfaceRelativeThresholdFilter((Heightmap.Types)object, (Integer)object2, (Integer)object3);
    }
}

