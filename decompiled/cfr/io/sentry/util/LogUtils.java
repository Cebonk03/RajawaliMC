/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.util;

import io.sentry.ILogger;
import io.sentry.SentryLevel;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class LogUtils {
    private static transient /* synthetic */ String kzIeIFirvq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void logIfNotFlushable(@NotNull ILogger logger, @Nullable Object hint) {
        logger.log(SentryLevel.DEBUG, "%s is not Flushable", hint != null ? hint.getClass().getCanonicalName() : "Hint");
    }

    public static void logIfNotRetryable(@NotNull ILogger logger, @Nullable Object hint) {
        logger.log(SentryLevel.DEBUG, "%s is not Retryable", hint != null ? hint.getClass().getCanonicalName() : "Hint");
    }
}

