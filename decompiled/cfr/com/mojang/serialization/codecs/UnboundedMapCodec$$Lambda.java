/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Map;
import java.util.function.Function;

final class UnboundedMapCodec$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String VOlGUvjfBl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UnboundedMapCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return UnboundedMapCodec.lambda$decode$1(this.arg$1, (Map)object);
    }
}

