// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.ApiStatus;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface ISpan
{
    @NotNull
    ISpan startChild(@NotNull final String p0);
    
    @ApiStatus.Internal
    @NotNull
    ISpan startChild(@NotNull final String p0, @Nullable final String p1, @Nullable final Date p2);
    
    @NotNull
    ISpan startChild(@NotNull final String p0, @Nullable final String p1);
    
    @NotNull
    SentryTraceHeader toSentryTrace();
    
    @Nullable
    @ApiStatus.Experimental
    TraceState traceState();
    
    @Nullable
    @ApiStatus.Experimental
    TraceStateHeader toTraceStateHeader();
    
    void finish();
    
    void finish(@Nullable final SpanStatus p0);
    
    void setOperation(@NotNull final String p0);
    
    @NotNull
    String getOperation();
    
    void setDescription(@Nullable final String p0);
    
    @Nullable
    String getDescription();
    
    void setStatus(@Nullable final SpanStatus p0);
    
    @Nullable
    SpanStatus getStatus();
    
    void setThrowable(@Nullable final Throwable p0);
    
    @Nullable
    Throwable getThrowable();
    
    @NotNull
    SpanContext getSpanContext();
    
    void setTag(@NotNull final String p0, @NotNull final String p1);
    
    @Nullable
    String getTag(@NotNull final String p0);
    
    boolean isFinished();
    
    void setData(@NotNull final String p0, @NotNull final Object p1);
    
    @Nullable
    Object getData(@NotNull final String p0);
}
