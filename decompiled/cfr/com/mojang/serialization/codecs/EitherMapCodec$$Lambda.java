/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.EitherMapCodec;
import java.util.function.Function;

final class EitherMapCodec$$Lambda
implements Function {
    private final EitherMapCodec arg$1;
    private final DynamicOps arg$2;
    private final RecordBuilder arg$3;
    private static transient /* synthetic */ String IeuaZIxnvY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EitherMapCodec$$Lambda(EitherMapCodec eitherMapCodec, DynamicOps dynamicOps, RecordBuilder recordBuilder) {
        this.arg$1 = eitherMapCodec;
        this.arg$2 = dynamicOps;
        this.arg$3 = recordBuilder;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$encode$2(this.arg$2, this.arg$3, object);
    }
}

