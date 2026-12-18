/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;

final class ExtraCodecs$StrictUnboundedMapCodec$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String UlJljdQjwx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExtraCodecs$StrictUnboundedMapCodec$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return ExtraCodecs.StrictUnboundedMapCodec.lambda$decode$3(this.arg$1, (Map)object);
    }
}

