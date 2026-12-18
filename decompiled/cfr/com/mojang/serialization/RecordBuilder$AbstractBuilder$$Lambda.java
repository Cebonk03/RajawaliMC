/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;

final class RecordBuilder$AbstractBuilder$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String YnDSlsJQrh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordBuilder$AbstractBuilder$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return RecordBuilder.AbstractBuilder.lambda$withErrorsFrom$1(this.arg$1, object);
    }
}

