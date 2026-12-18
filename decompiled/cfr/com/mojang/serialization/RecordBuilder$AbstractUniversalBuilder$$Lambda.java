/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.RecordBuilder;
import java.util.function.BiFunction;

final class RecordBuilder$AbstractUniversalBuilder$$Lambda
implements BiFunction {
    private final RecordBuilder.AbstractUniversalBuilder arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String ezKMmSYseV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordBuilder$AbstractUniversalBuilder$$Lambda(RecordBuilder.AbstractUniversalBuilder abstractUniversalBuilder, Object object) {
        this.arg$1 = abstractUniversalBuilder;
        this.arg$2 = object;
    }

    public Object apply(Object object, Object object2) {
        return this.arg$1.lambda$add$1(this.arg$2, object, object2);
    }
}

