/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.function.Function;

final class PrimitiveCodec$$Lambda
implements Function {
    private final DynamicOps arg$1;
    private static transient /* synthetic */ String GAxxMDZYhW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PrimitiveCodec$$Lambda(DynamicOps dynamicOps) {
        this.arg$1 = dynamicOps;
    }

    public Object apply(Object object) {
        return PrimitiveCodec.lambda$decode$0(this.arg$1, object);
    }
}

