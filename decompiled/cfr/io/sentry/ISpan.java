/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.SentryTraceHeader;
import io.sentry.SpanContext;
import io.sentry.SpanStatus;
import io.sentry.TraceState;
import io.sentry.TraceStateHeader;
import java.util.Date;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ISpan {
    @NotNull
    public ISpan startChild(@NotNull String var1);

    @ApiStatus.Internal
    @NotNull
    public ISpan startChild(@NotNull String var1, @Nullable String var2, @Nullable Date var3);

    @NotNull
    public ISpan startChild(@NotNull String var1, @Nullable String var2);

    @NotNull
    public SentryTraceHeader toSentryTrace();

    @Nullable
    @ApiStatus.Experimental
    public TraceState traceState();

    @Nullable
    @ApiStatus.Experimental
    public TraceStateHeader toTraceStateHeader();

    public void finish();

    public void finish(@Nullable SpanStatus var1);

    public void setOperation(@NotNull String var1);

    @NotNull
    public String getOperation();

    public void setDescription(@Nullable String var1);

    @Nullable
    public String getDescription();

    public void setStatus(@Nullable SpanStatus var1);

    @Nullable
    public SpanStatus getStatus();

    public void setThrowable(@Nullable Throwable var1);

    @Nullable
    public Throwable getThrowable();

    @NotNull
    public SpanContext getSpanContext();

    public void setTag(@NotNull String var1, @NotNull String var2);

    @Nullable
    public String getTag(@NotNull String var1);

    public boolean isFinished();

    public void setData(@NotNull String var1, @NotNull Object var2);

    @Nullable
    public Object getData(@NotNull String var1);
}

