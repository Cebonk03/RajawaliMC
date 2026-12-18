/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.DispatchedMapCodec;
import java.util.function.UnaryOperator;

final class DispatchedMapCodec$$Lambda
implements UnaryOperator {
    private final Object arg$1;
    private static transient /* synthetic */ String YSwwkQypIF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DispatchedMapCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    @Override
    public Object apply(Object object) {
        return DispatchedMapCodec.lambda$decode$4(this.arg$1, (String)object);
    }
}

