// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface ILogger
{
    void log(@NotNull final SentryLevel p0, @NotNull final String p1, @Nullable final Object... p2);
    
    void log(@NotNull final SentryLevel p0, @NotNull final String p1, @Nullable final Throwable p2);
    
    void log(@NotNull final SentryLevel p0, @Nullable final Throwable p1, @NotNull final String p2, @Nullable final Object... p3);
    
    boolean isEnabled(@Nullable final SentryLevel p0);
}
