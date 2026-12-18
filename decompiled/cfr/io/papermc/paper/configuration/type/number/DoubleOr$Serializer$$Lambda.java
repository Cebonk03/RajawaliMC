/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.number;

import java.util.OptionalDouble;
import java.util.function.Predicate;

final class DoubleOr$Serializer$$Lambda
implements Predicate {
    private static transient /* synthetic */ String CXwWigEXOD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DoubleOr$Serializer$$Lambda() {
    }

    public boolean test(Object object) {
        return ((OptionalDouble)object).isEmpty();
    }
}

