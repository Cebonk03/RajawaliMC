/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import java.util.function.Supplier;

final class MapCodec$11$$Lambda
implements Function {
    private final Supplier arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String dxdAvtlDAI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapCodec$11$$Lambda(Supplier supplier, Object object) {
        this.arg$1 = supplier;
        this.arg$2 = object;
    }

    public Object apply(Object object) {
        return MapCodec.11.lambda$decode$0(this.arg$1, this.arg$2, object);
    }
}

