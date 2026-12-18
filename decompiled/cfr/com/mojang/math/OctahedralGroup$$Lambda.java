/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.math;

import com.mojang.math.OctahedralGroup;
import java.util.function.Function;
import net.minecraft.core.Direction;

final class OctahedralGroup$$Lambda
implements Function {
    private final OctahedralGroup arg$1;
    private static transient /* synthetic */ String xpmhpTzKbc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OctahedralGroup$$Lambda(OctahedralGroup octahedralGroup) {
        this.arg$1 = octahedralGroup;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$initializeRotationDirections$5((Direction)object);
    }
}

