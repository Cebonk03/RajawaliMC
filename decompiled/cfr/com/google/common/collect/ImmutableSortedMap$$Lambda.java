/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.ImmutableSortedMap;
import java.util.Comparator;
import java.util.Map;

final class ImmutableSortedMap$$Lambda
implements Comparator {
    private final Comparator arg$1;
    private static transient /* synthetic */ String BkgNnrLuru = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ImmutableSortedMap$$Lambda(Comparator comparator) {
        this.arg$1 = comparator;
    }

    public int compare(Object object, Object object2) {
        return ImmutableSortedMap.lambda$fromEntries$0(this.arg$1, (Map.Entry)object, (Map.Entry)object2);
    }
}

