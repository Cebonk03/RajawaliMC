/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class SentryValues<T> {
    private final List<T> values;
    private static transient /* synthetic */ String kGGEqrQgZb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    SentryValues(@Nullable List<T> values) {
        if (values == null) {
            values = new ArrayList<T>(0);
        }
        this.values = new ArrayList<T>(values);
    }

    @NotNull
    public List<T> getValues() {
        return this.values;
    }
}

