/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function5;

final class Function5$$Lambda
implements Function3 {
    private final Function5 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private static transient /* synthetic */ String INqSSIIgSW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function5$$Lambda(Function5 function5, Object object, Object object2) {
        this.arg$1 = function5;
        this.arg$2 = object;
        this.arg$3 = object2;
    }

    public Object apply(Object object, Object object2, Object object3) {
        return this.arg$1.lambda$curry2$2(this.arg$2, this.arg$3, object, object2, object3);
    }
}

