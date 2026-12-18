// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryId;
import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class TransactionContext extends SpanContext
{
    @NotNull
    private final String name;
    @Nullable
    private Boolean parentSampled;
    
    @NotNull
    public static TransactionContext fromSentryTrace(@NotNull final String name, @NotNull final String operation, @NotNull final SentryTraceHeader sentryTrace) {
        return new TransactionContext(name, operation, sentryTrace.getTraceId(), new SpanId(), sentryTrace.getSpanId(), sentryTrace.isSampled());
    }
    
    public TransactionContext(@NotNull final String name, @NotNull final String operation) {
        super(operation);
        this.name = Objects.requireNonNull(name, "name is required");
        this.parentSampled = null;
    }
    
    public TransactionContext(@NotNull final String name, @NotNull final String operation, @Nullable final Boolean sampled) {
        super(operation);
        this.name = Objects.requireNonNull(name, "name is required");
        this.setSampled(sampled);
    }
    
    private TransactionContext(@NotNull final String name, @NotNull final String operation, @NotNull final SentryId traceId, @NotNull final SpanId spanId, @Nullable final SpanId parentSpanId, @Nullable final Boolean parentSampled) {
        super(traceId, spanId, operation, parentSpanId, null);
        this.name = Objects.requireNonNull(name, "name is required");
        this.parentSampled = parentSampled;
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    @Nullable
    public Boolean getParentSampled() {
        return this.parentSampled;
    }
    
    public void setParentSampled(@Nullable final Boolean parentSampled) {
        this.parentSampled = parentSampled;
    }
}
