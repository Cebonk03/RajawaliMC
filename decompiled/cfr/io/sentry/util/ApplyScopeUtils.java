/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.util;

import io.sentry.hints.ApplyScopeData;
import io.sentry.hints.Cached;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class ApplyScopeUtils {
    private static transient /* synthetic */ String drVRBjiQbC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ApplyScopeUtils() {
    }

    public static boolean shouldApplyScopeData(@Nullable Object hint) {
        return !(hint instanceof Cached) || hint instanceof ApplyScopeData;
    }
}

