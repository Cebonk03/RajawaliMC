/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import java.util.function.Function;

final class Encoder$2$$Lambda
implements Function {
    private final Encoder.2 arg$1;
    private final DynamicOps arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String DySpvXFpbo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Encoder$2$$Lambda(Encoder.2 var1_1, DynamicOps dynamicOps, Object object) {
        this.arg$1 = var1_1;
        this.arg$2 = dynamicOps;
        this.arg$3 = object;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$encode$0(this.arg$2, this.arg$3, object);
    }
}

