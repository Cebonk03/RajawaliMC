/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Decoder;
import java.util.function.Function;

final class Decoder$2$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String xJYYpldsKn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Decoder$2$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return Decoder.2.lambda$decode$0(this.arg$1, (Pair)object);
    }
}

