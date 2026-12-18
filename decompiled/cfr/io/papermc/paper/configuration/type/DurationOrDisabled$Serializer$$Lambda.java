/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type;

import io.papermc.paper.configuration.type.Duration;
import java.util.function.Function;

final class DurationOrDisabled$Serializer$$Lambda
implements Function {
    private static transient /* synthetic */ String Fngcjfrxkd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DurationOrDisabled$Serializer$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Duration)object).value();
    }
}

