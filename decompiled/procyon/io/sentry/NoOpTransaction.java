// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryId;
import java.util.Collections;
import java.util.List;
import io.sentry.protocol.Contexts;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.Request;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class NoOpTransaction implements ITransaction
{
    private static final NoOpTransaction instance;
    
    private NoOpTransaction() {
    }
    
    public static NoOpTransaction getInstance() {
        return NoOpTransaction.instance;
    }
    
    @Override
    public void setName(@NotNull final String name) {
    }
    
    @NotNull
    @Override
    public String getName() {
        return "";
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation) {
        return NoOpSpan.getInstance();
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        return NoOpSpan.getInstance();
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description) {
        return NoOpSpan.getInstance();
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @Override
    public void setRequest(@Nullable final Request request) {
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @Nullable
    @Override
    public Request getRequest() {
        return null;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @NotNull
    @Override
    public Contexts getContexts() {
        return new Contexts();
    }
    
    @Nullable
    @Override
    public String getDescription() {
        return null;
    }
    
    @NotNull
    @Override
    public List<Span> getSpans() {
        return Collections.emptyList();
    }
    
    @Nullable
    @Override
    public Span getLatestActiveSpan() {
        return null;
    }
    
    @NotNull
    @Override
    public SentryId getEventId() {
        return SentryId.EMPTY_ID;
    }
    
    @Override
    public boolean isFinished() {
        return true;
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
    
    @Nullable
    @Override
    public Boolean isSampled() {
        return null;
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
        instance = new NoOpTransaction();
    }
}
