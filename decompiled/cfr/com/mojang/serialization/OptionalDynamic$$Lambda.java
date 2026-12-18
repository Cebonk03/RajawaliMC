/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.function.Function;

final class OptionalDynamic$$Lambda
implements Function {
    private final Decoder arg$1;
    private static transient /* synthetic */ String cSGhyEBbel = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OptionalDynamic$$Lambda(Decoder decoder) {
        this.arg$1 = decoder;
    }

    public Object apply(Object object) {
        return OptionalDynamic.lambda$decode$4(this.arg$1, (Dynamic)object);
    }
}

