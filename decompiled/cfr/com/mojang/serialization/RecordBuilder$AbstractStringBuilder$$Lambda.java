/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;

final class RecordBuilder$AbstractStringBuilder$$Lambda
implements Function {
    private final RecordBuilder.AbstractStringBuilder arg$1;
    private final DataResult arg$2;
    private static transient /* synthetic */ String rFcGzgdnOd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordBuilder$AbstractStringBuilder$$Lambda(RecordBuilder.AbstractStringBuilder abstractStringBuilder, DataResult dataResult) {
        this.arg$1 = abstractStringBuilder;
        this.arg$2 = dataResult;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$add$4(this.arg$2, (String)object);
    }
}

