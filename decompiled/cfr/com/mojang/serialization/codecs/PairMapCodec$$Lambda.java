/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.PairMapCodec;
import java.util.function.Function;

final class PairMapCodec$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String fMXiyvtmuG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PairMapCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return PairMapCodec.lambda$decode$0(this.arg$1, object);
    }
}

