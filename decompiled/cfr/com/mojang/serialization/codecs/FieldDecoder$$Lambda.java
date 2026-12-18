/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.MapLike;
import com.mojang.serialization.codecs.FieldDecoder;
import java.util.function.Supplier;

final class FieldDecoder$$Lambda
implements Supplier {
    private final FieldDecoder arg$1;
    private final MapLike arg$2;
    private static transient /* synthetic */ String zaffGTwDEc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FieldDecoder$$Lambda(FieldDecoder fieldDecoder, MapLike mapLike) {
        this.arg$1 = fieldDecoder;
        this.arg$2 = mapLike;
    }

    public Object get() {
        return this.arg$1.lambda$decode$0(this.arg$2);
    }
}

