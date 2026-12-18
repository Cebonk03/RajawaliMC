/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function6;

final class Function6$$Lambda
implements Function3 {
    private final Function6 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private final Object arg$4;
    private static transient /* synthetic */ String haPJvSMqAs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function6$$Lambda(Function6 function6, Object object, Object object2, Object object3) {
        this.arg$1 = function6;
        this.arg$2 = object;
        this.arg$3 = object2;
        this.arg$4 = object3;
    }

    public Object apply(Object object, Object object2, Object object3) {
        return this.arg$1.lambda$curry3$4(this.arg$2, this.arg$3, this.arg$4, object, object2, object3);
    }
}

