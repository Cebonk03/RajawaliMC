/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.ListBuilder;
import java.util.function.Function;

final class ListBuilder$Builder$$Lambda
implements Function {
    private final ListBuilder.Builder arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String NBrmRawxyR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListBuilder$Builder$$Lambda(ListBuilder.Builder builder, Object object) {
        this.arg$1 = builder;
        this.arg$2 = object;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$build$3(this.arg$2, (ImmutableList.Builder)object);
    }
}

