/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.graph;

import com.google.common.base.Supplier;
import com.google.common.graph.AbstractBaseGraph;

final class AbstractBaseGraph$$Lambda
implements Supplier {
    private final Object arg$1;
    private static transient /* synthetic */ String IvRvpGCOWf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractBaseGraph$$Lambda(Object object) {
        this.arg$1 = object;
    }

    @Override
    public Object get() {
        return AbstractBaseGraph.lambda$nodeInvalidatableSet$1(this.arg$1);
    }
}

