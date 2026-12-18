/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.protocol;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.TestOnly;

@ApiStatus.Internal
public final class MeasurementValue {
    private final float value;
    private static transient /* synthetic */ String lCmquxoWfb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MeasurementValue(float value) {
        this.value = value;
    }

    @TestOnly
    public float getValue() {
        return this.value;
    }
}

