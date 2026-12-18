/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;

final class MapCodec$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String tgybiDcYZg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapCodec$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return MapCodec.lambda$dispatchStable$4(this.arg$1, object);
    }
}

