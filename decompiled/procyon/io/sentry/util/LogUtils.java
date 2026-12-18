// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.util;

import io.sentry.SentryLevel;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.ILogger;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class LogUtils
{
    public static void logIfNotFlushable(@NotNull final ILogger logger, @Nullable final Object hint) {
        logger.log(SentryLevel.DEBUG, "%s is not Flushable", (hint != null) ? hint.getClass().getCanonicalName() : "Hint");
    }
    
    public static void logIfNotRetryable(@NotNull final ILogger logger, @Nullable final Object hint) {
        logger.log(SentryLevel.DEBUG, "%s is not Retryable", (hint != null) ? hint.getClass().getCanonicalName() : "Hint");
    }
}
