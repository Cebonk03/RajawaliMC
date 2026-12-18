/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.base.Function;
import com.google.common.collect.StandardTable;

final class StandardTable$RowMap$EntrySet$$Lambda
implements Function {
    private final StandardTable arg$1;
    private static transient /* synthetic */ String nXDIQbusqR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StandardTable$RowMap$EntrySet$$Lambda(StandardTable standardTable) {
        this.arg$1 = standardTable;
    }

    @Override
    public Object apply(Object object) {
        return this.arg$1.row(object);
    }
}

