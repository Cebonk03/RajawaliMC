/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.CustomSamplingContext;
import io.sentry.TransactionContext;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SamplingContext {
    @NotNull
    private final TransactionContext transactionContext;
    @Nullable
    private final CustomSamplingContext customSamplingContext;
    private static transient /* synthetic */ String NUjvlKSjBj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SamplingContext(@NotNull TransactionContext transactionContext, @Nullable CustomSamplingContext customSamplingContext) {
        this.transactionContext = Objects.requireNonNull(transactionContext, "transactionContexts is required");
        this.customSamplingContext = customSamplingContext;
    }

    @Nullable
    public CustomSamplingContext getCustomSamplingContext() {
        return this.customSamplingContext;
    }

    @NotNull
    public TransactionContext getTransactionContext() {
        return this.transactionContext;
    }
}

