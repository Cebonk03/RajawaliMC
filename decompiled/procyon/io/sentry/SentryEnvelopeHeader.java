// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SdkVersion;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class SentryEnvelopeHeader
{
    @Nullable
    private final SentryId eventId;
    @Nullable
    private final SdkVersion sdkVersion;
    @Nullable
    private final TraceState trace;
    
    public SentryEnvelopeHeader(@Nullable final SentryId eventId, @Nullable final SdkVersion sdkVersion) {
        this(eventId, sdkVersion, null);
    }
    
    public SentryEnvelopeHeader(@Nullable final SentryId eventId, @Nullable final SdkVersion sdkVersion, @Nullable final TraceState trace) {
        this.eventId = eventId;
        this.sdkVersion = sdkVersion;
        this.trace = trace;
    }
    
    public SentryEnvelopeHeader(@Nullable final SentryId eventId) {
        this(eventId, null);
    }
    
    public SentryEnvelopeHeader() {
        this(new SentryId());
    }
    
    @Nullable
    public SentryId getEventId() {
        return this.eventId;
    }
    
    @Nullable
    public SdkVersion getSdkVersion() {
        return this.sdkVersion;
    }
    
    @Nullable
    public TraceState getTrace() {
        return this.trace;
    }
}
