/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.ListCodec;
import java.util.function.Consumer;

final class ListCodec$$Lambda
implements Consumer {
    private final ListCodec.DecoderState arg$1;
    private static transient /* synthetic */ String WBLjsrjYVz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListCodec$$Lambda(ListCodec.DecoderState decoderState) {
        this.arg$1 = decoderState;
    }

    public void accept(Object object) {
        this.arg$1.accept(object);
    }
}

