/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import java.util.Optional;
import java.util.function.Function;

final class OptionalFieldCodec$$Lambda
implements Function {
    private static transient /* synthetic */ String ZgYHYlNCQi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OptionalFieldCodec$$Lambda() {
    }

    public Object apply(Object object) {
        return Optional.of(object);
    }
}

