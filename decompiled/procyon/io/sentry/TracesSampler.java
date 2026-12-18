// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.TestOnly;
import io.sentry.util.Objects;
import java.util.Random;
import org.jetbrains.annotations.NotNull;

final class TracesSampler
{
    @NotNull
    private final SentryOptions options;
    @NotNull
    private final Random random;
    
    public TracesSampler(@NotNull final SentryOptions options) {
        this(Objects.requireNonNull(options, "options are required"), new Random());
    }
    
    @TestOnly
    TracesSampler(@NotNull final SentryOptions options, @NotNull final Random random) {
        this.options = options;
        this.random = random;
    }
    
    boolean sample(@NotNull final SamplingContext samplingContext) {
        if (samplingContext.getTransactionContext().getSampled() != null) {
            return samplingContext.getTransactionContext().getSampled();
        }
        if (this.options.getTracesSampler() != null) {
            final Double samplerResult = this.options.getTracesSampler().sample(samplingContext);
            if (samplerResult != null) {
                return this.sample(samplerResult);
            }
        }
        if (samplingContext.getTransactionContext().getParentSampled() != null) {
            return samplingContext.getTransactionContext().getParentSampled();
        }
        return this.options.getTracesSampleRate() != null && this.sample(this.options.getTracesSampleRate());
    }
    
    private boolean sample(@NotNull final Double aDouble) {
        return aDouble >= this.random.nextDouble();
    }
}
