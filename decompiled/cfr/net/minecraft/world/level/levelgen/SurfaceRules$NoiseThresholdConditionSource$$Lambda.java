/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.SurfaceRules;

final class SurfaceRules$NoiseThresholdConditionSource$$Lambda
implements Function3 {
    private static transient /* synthetic */ String mdaetjSJaz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SurfaceRules$NoiseThresholdConditionSource$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new SurfaceRules.NoiseThresholdConditionSource((ResourceKey)object, (Double)object2, (Double)object3);
    }
}

