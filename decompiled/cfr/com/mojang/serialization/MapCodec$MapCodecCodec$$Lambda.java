/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;

final class MapCodec$MapCodecCodec$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String HnsPCGhqVg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapCodec$MapCodecCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return MapCodec.MapCodecCodec.lambda$decode$0(this.arg$1, object);
    }
}

