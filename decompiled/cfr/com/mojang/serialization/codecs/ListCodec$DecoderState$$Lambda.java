/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.codecs.ListCodec;
import java.util.function.Function;

final class ListCodec$DecoderState$$Lambda
implements Function {
    private final Pair arg$1;
    private static transient /* synthetic */ String hyYFwvHOgJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListCodec$DecoderState$$Lambda(Pair pair) {
        this.arg$1 = pair;
    }

    public Object apply(Object object) {
        return ListCodec.DecoderState.lambda$build$3(this.arg$1, (Unit)((Object)object));
    }
}

