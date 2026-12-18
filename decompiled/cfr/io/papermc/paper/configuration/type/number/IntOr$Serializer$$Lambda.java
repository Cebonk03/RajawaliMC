/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.number;

import java.util.OptionalInt;
import java.util.function.Predicate;

final class IntOr$Serializer$$Lambda
implements Predicate {
    private static transient /* synthetic */ String TmxAFqCGmK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntOr$Serializer$$Lambda() {
    }

    public boolean test(Object object) {
        return ((OptionalInt)object).isEmpty();
    }
}

