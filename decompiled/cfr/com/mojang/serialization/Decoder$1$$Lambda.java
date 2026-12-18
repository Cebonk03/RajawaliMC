/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Decoder;
import java.util.function.Function;

final class Decoder$1$$Lambda
implements Function {
    private final Pair arg$1;
    private static transient /* synthetic */ String RpyoBpCiUp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Decoder$1$$Lambda(Pair pair) {
        this.arg$1 = pair;
    }

    public Object apply(Object object) {
        return Decoder.1.lambda$decode$0(this.arg$1, object);
    }
}

