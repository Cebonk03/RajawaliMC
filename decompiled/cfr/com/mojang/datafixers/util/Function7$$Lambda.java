/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function7;

final class Function7$$Lambda
implements Function4 {
    private final Function7 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private final Object arg$4;
    private static transient /* synthetic */ String DamIGTORIn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function7$$Lambda(Function7 function7, Object object, Object object2, Object object3) {
        this.arg$1 = function7;
        this.arg$2 = object;
        this.arg$3 = object2;
        this.arg$4 = object3;
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return this.arg$1.lambda$curry3$4(this.arg$2, this.arg$3, this.arg$4, object, object2, object3, object4);
    }
}

