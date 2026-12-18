/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.IndexedImmutableSet;
import java.util.function.IntFunction;

final class IndexedImmutableSet$$Lambda
implements IntFunction {
    private final IndexedImmutableSet arg$1;
    private static transient /* synthetic */ String OKlZuutRlA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IndexedImmutableSet$$Lambda(IndexedImmutableSet indexedImmutableSet) {
        this.arg$1 = indexedImmutableSet;
    }

    public Object apply(int n) {
        return this.arg$1.get(n);
    }
}

