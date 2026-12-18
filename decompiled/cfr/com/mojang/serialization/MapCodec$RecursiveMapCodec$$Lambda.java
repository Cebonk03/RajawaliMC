/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.google.common.base.Supplier;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;

final class MapCodec$RecursiveMapCodec$$Lambda
implements Supplier {
    private final MapCodec.RecursiveMapCodec arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String KkhOanJBXJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapCodec$RecursiveMapCodec$$Lambda(MapCodec.RecursiveMapCodec recursiveMapCodec, Function function) {
        this.arg$1 = recursiveMapCodec;
        this.arg$2 = function;
    }

    @Override
    public Object get() {
        return this.arg$1.lambda$new$0(this.arg$2);
    }
}

