/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.BaseMapCodec;
import java.util.function.UnaryOperator;

final class BaseMapCodec$$Lambda
implements UnaryOperator {
    private final Object arg$1;
    private static transient /* synthetic */ String UVKkDMQKas = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BaseMapCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    @Override
    public Object apply(Object object) {
        return BaseMapCodec.lambda$decode$7(this.arg$1, (String)object);
    }
}

