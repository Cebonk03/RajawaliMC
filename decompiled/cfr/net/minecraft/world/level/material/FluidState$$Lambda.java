/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.material;

import java.util.function.Function;
import net.minecraft.world.level.material.Fluid;

final class FluidState$$Lambda
implements Function {
    private static transient /* synthetic */ String hSJLWUnqjJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FluidState$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Fluid)object).defaultFluidState();
    }
}

