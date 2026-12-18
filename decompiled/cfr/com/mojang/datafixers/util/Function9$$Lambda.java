/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.util;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function9;

final class Function9$$Lambda
implements Function5 {
    private final Function9 arg$1;
    private final Object arg$2;
    private final Object arg$3;
    private final Object arg$4;
    private final Object arg$5;
    private static transient /* synthetic */ String NNbxJAmMEv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Function9$$Lambda(Function9 function9, Object object, Object object2, Object object3, Object object4) {
        this.arg$1 = function9;
        this.arg$2 = object;
        this.arg$3 = object2;
        this.arg$4 = object3;
        this.arg$5 = object4;
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return this.arg$1.lambda$curry4$6(this.arg$2, this.arg$3, this.arg$4, this.arg$5, object, object2, object3, object4, object5);
    }
}

