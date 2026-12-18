/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function8;

final class Function8$$Lambda
implements Function4 {
    private final Function8 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private final Object arg$4;
    private final Object arg$5;
    private static transient /* synthetic */ String XSeGFKKQML = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function8$$Lambda(Function8 function8, Object object, Object object2, Object object3, Object object4) {
        this.arg$1 = function8;
        this.arg$2 = object;
        this.arg$3 = object2;
        this.arg$4 = object3;
        this.arg$5 = object4;
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return this.arg$1.lambda$curry4$6(this.arg$2, this.arg$3, this.arg$4, this.arg$5, object, object2, object3, object4);
    }
}

