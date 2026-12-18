/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.Dynamic;
import java.util.function.Function;

final class Dynamic$$Lambda
implements Function {
    private final Dynamic arg$1;
    private static transient /* synthetic */ String eWiFaspvkU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Dynamic$$Lambda(Dynamic dynamic) {
        this.arg$1 = dynamic;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$asStreamOpt$6(object);
    }
}

