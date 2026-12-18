// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class SamplingContext
{
    @NotNull
    private final TransactionContext transactionContext;
    @Nullable
    private final CustomSamplingContext customSamplingContext;
    
    public SamplingContext(@NotNull final TransactionContext transactionContext, @Nullable final CustomSamplingContext customSamplingContext) {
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
