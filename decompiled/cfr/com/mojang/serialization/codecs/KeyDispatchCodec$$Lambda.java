/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.codecs.KeyDispatchCodec;
import java.util.function.Function;

final class KeyDispatchCodec$$Lambda
implements Function {
    private static transient /* synthetic */ String JVXfqlHpOJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KeyDispatchCodec$$Lambda() {
    }

    public Object apply(Object object) {
        return KeyDispatchCodec.lambda$getCodec$5((MapEncoder)object);
    }
}

