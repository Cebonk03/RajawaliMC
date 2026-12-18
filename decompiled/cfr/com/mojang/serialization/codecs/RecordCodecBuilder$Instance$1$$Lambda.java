/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;

final class RecordCodecBuilder$Instance$1$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String nrbuvcOOnM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordCodecBuilder$Instance$1$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return RecordCodecBuilder.Instance.1.lambda$decode$0(this.arg$1, (Function)object);
    }
}

