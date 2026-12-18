/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.base;

import com.google.common.annotations.GwtCompatible;
import com.google.common.base.ParametricNullness;
import org.jspecify.annotations.Nullable;

@GwtCompatible
final class NullnessCasts {
    private static transient /* synthetic */ String udodhKgkil = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ParametricNullness
    static <T> T uncheckedCastNullableTToT(@Nullable T t) {
        return t;
    }

    private NullnessCasts() {
    }
}

