/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;

final class CollectCollectors$$Lambda
implements Function {
    private static transient /* synthetic */ String ztlLoSjasS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CollectCollectors$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ImmutableMap.Builder)object).buildOrThrow();
    }
}

