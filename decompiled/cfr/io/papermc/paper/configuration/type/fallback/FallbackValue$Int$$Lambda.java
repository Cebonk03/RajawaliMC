/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import io.papermc.paper.configuration.type.fallback.FallbackValue;
import java.util.function.IntSupplier;

final class FallbackValue$Int$$Lambda
implements IntSupplier {
    private final FallbackValue.Int arg$1;
    private static transient /* synthetic */ String aUYRLrojrE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FallbackValue$Int$$Lambda(FallbackValue.Int intVal) {
        this.arg$1 = intVal;
    }

    @Override
    public int getAsInt() {
        return this.arg$1.fallback();
    }
}

