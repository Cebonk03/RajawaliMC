// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryId;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class NoOpSpan implements ISpan
{
    private static final NoOpSpan instance;
    
    private NoOpSpan() {
    }
    
    public static NoOpSpan getInstance() {
        return NoOpSpan.instance;
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation) {
        return getInstance();
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        return getInstance();
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description) {
        return getInstance();
    }
    
    @NotNull
    @Override
    public SentryTraceHeader toSentryTrace() {
        return new SentryTraceHeader(SentryId.EMPTY_ID, SpanId.EMPTY_ID, false);
    }
    
    @NotNull
    @Override
    public TraceState traceState() {
        return new TraceState(SentryId.EMPTY_ID, "");
    }
    
    @NotNull
    @Override
    public TraceStateHeader toTraceStateHeader() {
        return new TraceStateHeader("");
    }
    
    @Override
    public void finish() {
    }
    
    @Override
    public void finish(@Nullable final SpanStatus status) {
    }
    
    @Override
    public void setOperation(@NotNull final String operation) {
    }
    
    @NotNull
    @Override
    public String getOperation() {
        return "";
    }
    
    @Override
    public void setDescription(@Nullable final String description) {
    }
    
    @Nullable
    @Override
    public String getDescription() {
        return null;
    }
    
    @Override
    public void setStatus(@Nullable final SpanStatus status) {
    }
    
    @Nullable
    @Override
    public SpanStatus getStatus() {
        return null;
    }
    
    @Override
    public void setThrowable(@Nullable final Throwable throwable) {
    }
    
    @Nullable
    @Override
    public Throwable getThrowable() {
        return null;
    }
    
    @NotNull
    @Override
    public SpanContext getSpanContext() {
        return new SpanContext(SentryId.EMPTY_ID, SpanId.EMPTY_ID, "op", null, null);
    }
    
    @Override
    public void setTag(@NotNull final String key, @NotNull final String value) {
    }
    
    @Nullable
    @Override
    public String getTag(@NotNull final String key) {
        return null;
    }
    
    @Override
    public boolean isFinished() {
        return false;
    }
    
    @Override
    public void setData(@NotNull final String key, @NotNull final Object value) {
    }
    
    @Nullable
    @Override
    public Object getData(@NotNull final String key) {
        return null;
    }
    
    static {
        instance = new NoOpSpan();
    }
}
