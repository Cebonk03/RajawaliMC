/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.SentryTraceHeader;
import io.sentry.SpanContext;
import io.sentry.SpanId;
import io.sentry.protocol.SentryId;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TransactionContext
extends SpanContext {
    @NotNull
    private final String name;
    @Nullable
    private Boolean parentSampled;
    private static transient /* synthetic */ String ucaKLtAeTi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotNull
    public static TransactionContext fromSentryTrace(@NotNull String name, @NotNull String operation, @NotNull SentryTraceHeader sentryTrace) {
        return new TransactionContext(name, operation, sentryTrace.getTraceId(), new SpanId(), sentryTrace.getSpanId(), sentryTrace.isSampled());
    }

    public TransactionContext(@NotNull String name, @NotNull String operation) {
        super(operation);
        this.name = Objects.requireNonNull(name, "name is required");
        this.parentSampled = null;
    }

    public TransactionContext(@NotNull String name, @NotNull String operation, @Nullable Boolean sampled) {
        super(operation);
        this.name = Objects.requireNonNull(name, "name is required");
        this.setSampled(sampled);
    }

    private TransactionContext(@NotNull String name, @NotNull String operation, @NotNull SentryId traceId, @NotNull SpanId spanId, @Nullable SpanId parentSpanId, @Nullable Boolean parentSampled) {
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

    public void setParentSampled(@Nullable Boolean parentSampled) {
        this.parentSampled = parentSampled;
    }
}

