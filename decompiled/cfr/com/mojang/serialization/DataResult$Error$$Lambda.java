/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.DataResult;
import java.util.function.Function;

final class DataResult$Error$$Lambda
implements Function {
    private final DataResult.Error arg$1;
    private static transient /* synthetic */ String vJldMqnZLd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataResult$Error$$Lambda(DataResult.Error error) {
        this.arg$1 = error;
    }

    public Object apply(Object object) {
        return DataResult.Error.lambda$ap$4(this.arg$1, object);
    }
}

