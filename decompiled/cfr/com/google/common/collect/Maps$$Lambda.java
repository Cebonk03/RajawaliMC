/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.base.Function;
import com.google.common.collect.Maps;
import java.util.Map;

final class Maps$$Lambda
implements Function {
    private final Maps.EntryTransformer arg$1;
    private static transient /* synthetic */ String toKQwhALYV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Maps$$Lambda(Maps.EntryTransformer entryTransformer) {
        this.arg$1 = entryTransformer;
    }

    @Override
    public Object apply(Object object) {
        return Maps.lambda$asEntryToEntryFunction$0(this.arg$1, (Map.Entry)object);
    }
}

