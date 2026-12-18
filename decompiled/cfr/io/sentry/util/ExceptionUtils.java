/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.util;

import io.sentry.util.Objects;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public final class ExceptionUtils {
    private static transient /* synthetic */ String xcaikWYdkC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotNull
    public static Throwable findRootCause(@NotNull Throwable throwable) {
        Throwable rootCause;
        Objects.requireNonNull(throwable, "throwable cannot be null");
        for (rootCause = throwable; rootCause.getCause() != null && rootCause.getCause() != rootCause; rootCause = rootCause.getCause()) {
        }
        return rootCause;
    }
}

