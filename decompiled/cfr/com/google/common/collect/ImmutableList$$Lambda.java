/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.ImmutableList;
import java.util.function.IntFunction;

final class ImmutableList$$Lambda
implements IntFunction {
    private final ImmutableList arg$1;
    private static transient /* synthetic */ String MqMKwkomsw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ImmutableList$$Lambda(ImmutableList immutableList) {
        this.arg$1 = immutableList;
    }

    public Object apply(int n) {
        return this.arg$1.get(n);
    }
}

