/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.google.common.base.Supplier;
import com.mojang.serialization.Codec;
import java.util.function.Function;

final class Codec$RecursiveCodec$$Lambda
implements Supplier {
    private final Codec.RecursiveCodec arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String xBbgMYmVpV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Codec$RecursiveCodec$$Lambda(Codec.RecursiveCodec recursiveCodec, Function function) {
        this.arg$1 = recursiveCodec;
        this.arg$2 = function;
    }

    @Override
    public Object get() {
        return this.arg$1.lambda$new$0(this.arg$2);
    }
}

