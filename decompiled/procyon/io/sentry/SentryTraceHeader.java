// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.exception.InvalidSentryTraceHeaderException;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.SentryId;

public final class SentryTraceHeader
{
    public static final String SENTRY_TRACE_HEADER = "sentry-trace";
    @NotNull
    private final SentryId traceId;
    @NotNull
    private final SpanId spanId;
    @Nullable
    private final Boolean sampled;
    
    public SentryTraceHeader(@NotNull final SentryId traceId, @NotNull final SpanId spanId, @Nullable final Boolean sampled) {
        this.traceId = traceId;
        this.spanId = spanId;
        this.sampled = sampled;
    }
    
    public SentryTraceHeader(@NotNull final String value) throws InvalidSentryTraceHeaderException {
        final String[] parts = value.split("-", -1);
        if (parts.length < 2) {
            throw new InvalidSentryTraceHeaderException(value);
        }
        if (parts.length == 3) {
            this.sampled = "1".equals(parts[2]);
        }
        else {
            this.sampled = null;
        }
        try {
            this.traceId = new SentryId(parts[0]);
            this.spanId = new SpanId(parts[1]);
        }
        catch (final Exception e) {
            throw new InvalidSentryTraceHeaderException(value, e);
        }
    }
    
    @NotNull
    public String getName() {
        return "sentry-trace";
    }
    
    @NotNull
    public String getValue() {
        if (this.sampled != null) {
            return String.format("%s-%s-%s", this.traceId, this.spanId, this.sampled ? "1" : "0");
        }
        return String.format("%s-%s", this.traceId, this.spanId);
    }
    
    @NotNull
    public SentryId getTraceId() {
        return this.traceId;
    }
    
    @NotNull
    public SpanId getSpanId() {
        return this.spanId;
    }
    
    @Nullable
    public Boolean isSampled() {
        return this.sampled;
    }
}
