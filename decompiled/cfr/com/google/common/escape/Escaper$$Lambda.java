/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.escape;

import com.google.common.base.Function;
import com.google.common.escape.Escaper;

final class Escaper$$Lambda
implements Function {
    private final Escaper arg$1;
    private static transient /* synthetic */ String nqwxMBrohI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Escaper$$Lambda(Escaper escaper) {
        this.arg$1 = escaper;
    }

    @Override
    public Object apply(Object object) {
        return this.arg$1.escape((String)object);
    }
}

