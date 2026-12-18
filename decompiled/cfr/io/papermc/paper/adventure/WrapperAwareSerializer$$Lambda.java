/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure;

import io.papermc.paper.adventure.WrapperAwareSerializer;
import java.util.function.Function;

final class WrapperAwareSerializer$$Lambda
implements Function {
    private final Object arg$1;
    private static transient /* synthetic */ String ArljKJYNQu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WrapperAwareSerializer$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object) {
        return WrapperAwareSerializer.lambda$deserialize$1(this.arg$1, (String)object);
    }
}

