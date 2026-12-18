/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;

final class RandomState$1$$Lambda
implements Function {
    private final RandomState.1 arg$1;
    private static transient /* synthetic */ String OSSGeTWtbB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomState$1$$Lambda(RandomState.1 var1_1) {
        this.arg$1 = var1_1;
    }

    public Object apply(Object object) {
        return this.arg$1.wrapNew((DensityFunction)object);
    }
}

