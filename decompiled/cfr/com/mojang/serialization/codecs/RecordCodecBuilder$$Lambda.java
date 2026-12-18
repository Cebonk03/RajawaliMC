/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;

final class RecordCodecBuilder$$Lambda
implements Function {
    private final Lifecycle arg$1;
    private static transient /* synthetic */ String LutAnORrRc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordCodecBuilder$$Lambda(Lifecycle lifecycle) {
        this.arg$1 = lifecycle;
    }

    public Object apply(Object object) {
        return RecordCodecBuilder.lambda$point$4(this.arg$1, object);
    }
}

