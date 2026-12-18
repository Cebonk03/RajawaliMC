/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.EitherCodec;
import java.util.function.Function;

final class EitherCodec$$Lambda
implements Function {
    private final EitherCodec arg$1;
    private final DynamicOps arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String BGPdLKyfNZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EitherCodec$$Lambda(EitherCodec eitherCodec, DynamicOps dynamicOps, Object object) {
        this.arg$1 = eitherCodec;
        this.arg$2 = dynamicOps;
        this.arg$3 = object;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$encode$4(this.arg$2, this.arg$3, object);
    }
}

