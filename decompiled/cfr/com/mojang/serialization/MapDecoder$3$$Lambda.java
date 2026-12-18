/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.MapDecoder;
import java.util.function.Function;

final class MapDecoder$3$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String zceRGGSsVv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapDecoder$3$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return MapDecoder.3.lambda$decode$0(this.arg$1, object);
    }
}

