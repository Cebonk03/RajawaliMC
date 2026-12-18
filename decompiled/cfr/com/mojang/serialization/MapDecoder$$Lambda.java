/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapLike;
import java.util.function.Function;

final class MapDecoder$$Lambda
implements Function {
    private final MapDecoder arg$1;
    private final DynamicOps arg$2;
    private static transient /* synthetic */ String aNZJmDDPvV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapDecoder$$Lambda(MapDecoder mapDecoder, DynamicOps dynamicOps) {
        this.arg$1 = mapDecoder;
        this.arg$2 = dynamicOps;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$compressedDecode$1(this.arg$2, (MapLike)object);
    }
}

