/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function4;
import java.util.function.BiFunction;

final class Function4$$Lambda
implements BiFunction {
    private final Function4 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String YFkCEPGcuB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function4$$Lambda(Function4 function4, Object object, Object object2) {
        this.arg$1 = function4;
        this.arg$2 = object;
        this.arg$3 = object2;
    }

    public Object apply(Object object, Object object2) {
        return this.arg$1.lambda$curry2$2(this.arg$2, this.arg$3, object, object2);
    }
}

